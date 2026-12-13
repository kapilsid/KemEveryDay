package uk.edbetter.kemdaily

import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine
import uk.edbetter.kemdaily.data.Fields
import uk.edbetter.kemdaily.data.FirestoreClient
import uk.edbetter.kemdaily.data.ScoreWrite

/**
 * What the Swift app provides because its SDKs (Firebase, Google Mobile Ads) are Swift packages.
 * Callbacks must arrive on the main thread. An error is its description, or null on success.
 */
interface IosBridge {
    fun logEvent(name: String, params: Map<String, Any>)

    val adPrivacyOptionsRequired: Boolean
    /** Asks for consent and tracking permission, then loads the first ad. */
    fun startAds()
    fun showAdThen(next: () -> Unit)
    fun showAdPrivacyOptions(onUnavailable: () -> Unit)

    val userId: String?
    fun signIn(done: (uid: String?, error: String?) -> Unit)
    fun read(path: String, done: (fields: Map<String, Any>?, error: String?) -> Unit)
    fun write(path: String, fields: Map<String, Any>, timestampField: String, done: (error: String?) -> Unit)
    fun topScores(collection: String, limit: Int, done: (documents: List<FirestoreDocument>?, error: String?) -> Unit)
    /** [change] may be called more than once, off the main thread, when the transaction is retried. */
    fun updateScores(
        dailyPath: String,
        weeklyPath: String,
        change: (daily: Map<String, Any>?, weekly: Map<String, Any>?) -> ScoreDocuments?,
        done: (updated: Boolean, error: String?) -> Unit,
    )
}

class FirestoreDocument(val id: String, val fields: Map<String, Any>)
class ScoreDocuments(val daily: Map<String, Any>, val weekly: Map<String, Any>)

internal class IosFirestoreClient(private val bridge: IosBridge) : FirestoreClient {
    override val userId: String? get() = bridge.userId

    override suspend fun signIn(): String = suspendCancellableCoroutine { continuation ->
        bridge.signIn { uid, error ->
            if (uid != null) continuation.resume(uid) else continuation.resumeWithException(IllegalStateException(error ?: "Sign-in failed"))
        }
    }

    override suspend fun read(path: String): Fields? = suspendCancellableCoroutine { continuation ->
        bridge.read(path) { fields, error ->
            if (error == null) continuation.resume(fields) else continuation.resumeWithException(IllegalStateException(error))
        }
    }

    override suspend fun write(path: String, fields: Fields, timestampField: String) = suspendCancellableCoroutine { continuation ->
        bridge.write(path, fields.present(), timestampField) { error ->
            if (error == null) continuation.resume(Unit) else continuation.resumeWithException(IllegalStateException(error))
        }
    }

    override suspend fun topScores(collection: String, limit: Int): List<Pair<String, Fields>> = suspendCancellableCoroutine { continuation ->
        bridge.topScores(collection, limit) { documents, error ->
            if (documents != null) continuation.resume(documents.map { it.id to it.fields })
            else continuation.resumeWithException(IllegalStateException(error ?: "No ranking"))
        }
    }

    override suspend fun updateScores(
        dailyPath: String,
        weeklyPath: String,
        change: (daily: Fields?, weekly: Fields?) -> ScoreWrite?,
    ): Boolean = suspendCancellableCoroutine { continuation ->
        // An exception must not cross into Swift, so it is kept and rethrown here.
        var failure: Throwable? = null
        bridge.updateScores(
            dailyPath, weeklyPath,
            change = { daily, weekly ->
                runCatching { change(daily, weekly) }.onFailure { failure = it }.getOrNull()
                    ?.let { ScoreDocuments(it.daily.present(), it.weekly.present()) }
            },
            done = { updated, error ->
                val problem = failure ?: error?.let(::IllegalStateException)
                if (problem == null) continuation.resume(updated) else continuation.resumeWithException(problem)
            },
        )
    }

    @Suppress("UNCHECKED_CAST")
    private fun Fields.present(): Map<String, Any> = filterValues { it != null } as Map<String, Any>
}
