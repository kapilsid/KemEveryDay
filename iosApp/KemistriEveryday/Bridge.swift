import FirebaseAnalytics
import FirebaseAuth
import FirebaseCore
import FirebaseFirestore
import Shared

/// Gives the shared Kotlin code the Firebase and Google Mobile Ads SDKs.
final class Bridge: IosBridge {
    private let ads = InterstitialAds()
    private var firebaseReady: Bool { FirebaseApp.app() != nil }
    private let offline = "Firebase is not configured"

    // MARK: Analytics

    func logEvent(name: String, params: [String: Any]) {
        guard firebaseReady else { return }
        Analytics.logEvent(name, parameters: params)
    }

    // MARK: Ads

    var adPrivacyOptionsRequired: Bool { ads.privacyOptionsRequired }
    func startAds() { ads.start() }
    func showAdThen(next: @escaping () -> Void) { ads.show(then: next) }
    func showAdPrivacyOptions(onUnavailable: @escaping () -> Void) { ads.showPrivacyOptions(onUnavailable: onUnavailable) }

    // MARK: Leaderboard

    var userId: String? { firebaseReady ? Auth.auth().currentUser?.uid : nil }

    func signIn(done: @escaping (String?, String?) -> Void) {
        guard firebaseReady else { return done(nil, offline) }
        Auth.auth().signInAnonymously { result, error in done(result?.user.uid, error?.localizedDescription) }
    }

    func read(path: String, done: @escaping ([String: Any]?, String?) -> Void) {
        guard firebaseReady else { return done(nil, offline) }
        Firestore.firestore().document(path).getDocument { snapshot, error in
            done(snapshot?.data().map(Self.plain), error?.localizedDescription)
        }
    }

    func write(path: String, fields: [String: Any], timestampField: String, done: @escaping (String?) -> Void) {
        guard firebaseReady else { return done(offline) }
        Firestore.firestore().document(path).setData(Self.stored(fields, timestampField)) { done($0?.localizedDescription) }
    }

    func topScores(collection: String, limit: Int32, done: @escaping ([FirestoreDocument]?, String?) -> Void) {
        guard firebaseReady else { return done(nil, offline) }
        Firestore.firestore().collection(collection).order(by: "score", descending: true).limit(to: Int(limit))
            .getDocuments { snapshot, error in
                done(
                    snapshot?.documents.map { FirestoreDocument(id: $0.documentID, fields: Self.plain($0.data())) },
                    error?.localizedDescription
                )
            }
    }

    func updateScores(
        dailyPath: String,
        weeklyPath: String,
        change: @escaping ([String: Any]?, [String: Any]?) -> ScoreDocuments?,
        done: @escaping (KotlinBoolean, String?) -> Void
    ) {
        guard firebaseReady else { return done(false, offline) }
        let store = Firestore.firestore()
        let daily = store.document(dailyPath)
        let weekly = store.document(weeklyPath)
        store.runTransaction({ transaction, failure in
            do {
                let day = try transaction.getDocument(daily).data().map(Self.plain)
                let week = try transaction.getDocument(weekly).data().map(Self.plain)
                guard let write = change(day, week) else { return false }
                transaction.setData(Self.stored(write.daily, "submittedAt"), forDocument: daily)
                transaction.setData(Self.stored(write.weekly, "updatedAt"), forDocument: weekly)
                return true
            } catch {
                failure?.pointee = error as NSError
                return nil
            }
        }, completion: { updated, error in
            done(KotlinBoolean(bool: updated as? Bool ?? false), error?.localizedDescription)
        })
    }

    /// Kotlin numbers become plain Int and Bool, because the security rules check the stored types.
    private static func stored(_ fields: [String: Any], _ timestampField: String) -> [String: Any] {
        var result = fields.mapValues { value -> Any in
            switch value {
            case let flag as KotlinBoolean: return flag.boolValue
            case let number as NSNumber: return number.intValue
            default: return value
            }
        }
        result[timestampField] = FieldValue.serverTimestamp()
        return result
    }

    /// Timestamps are not used by the game and have no Kotlin equivalent here.
    private static func plain(_ fields: [String: Any]) -> [String: Any] {
        fields.filter { $0.value is String || $0.value is NSNumber }
    }
}
