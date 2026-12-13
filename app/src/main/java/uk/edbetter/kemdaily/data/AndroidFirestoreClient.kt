package uk.edbetter.kemdaily.data

import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

class AndroidFirestoreClient(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
) : FirestoreClient {
    override val userId: String? get() = auth.currentUser?.uid

    override suspend fun signIn(): String =
        auth.signInAnonymously().await().user?.uid ?: error("Firebase did not return a player identity")

    override suspend fun read(path: String): Fields? = firestore.document(path).get().await().data

    override suspend fun write(path: String, fields: Fields, timestampField: String) {
        firestore.document(path).set(fields + (timestampField to FieldValue.serverTimestamp())).await()
    }

    override suspend fun topScores(collection: String, limit: Int): List<Pair<String, Fields>> =
        firestore.collection(collection).orderBy("score", Query.Direction.DESCENDING).limit(limit.toLong())
            .get().await().documents.map { it.id to it.data.orEmpty() }

    override suspend fun updateScores(
        dailyPath: String,
        weeklyPath: String,
        change: (daily: Fields?, weekly: Fields?) -> ScoreWrite?,
    ): Boolean = firestore.runTransaction { transaction ->
        val daily = firestore.document(dailyPath)
        val weekly = firestore.document(weeklyPath)
        val write = change(transaction.get(daily).data, transaction.get(weekly).data) ?: return@runTransaction false
        transaction.set(daily, write.daily + ("submittedAt" to FieldValue.serverTimestamp()))
        transaction.set(weekly, write.weekly + ("updatedAt" to FieldValue.serverTimestamp()))
        true
    }.await()

    private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { continuation ->
        addOnSuccessListener { value -> if (continuation.isActive) continuation.resume(value) }
        addOnFailureListener { error -> if (continuation.isActive) continuation.resumeWithException(error) }
        addOnCanceledListener { continuation.cancel() }
    }
}
