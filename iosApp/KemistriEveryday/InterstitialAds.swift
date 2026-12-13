import AppTrackingTransparency
import GoogleMobileAds
import UIKit
import UserMessagingPlatform

/// Loads one interstitial ahead of time and shows it only when a feature is left, never during play.
/// Mirrors AdMobInterstitial.kt on Android.
final class InterstitialAds: NSObject, FullScreenContentDelegate {
    /// Leaving and re-opening a finished board should not show a second ad straight away.
    private static let minimumInterval: TimeInterval = 30

    private var ad: InterstitialAd?
    private var started = false
    private var loading = false
    private var retryAttempt = 0
    private var lastShown = Date.distantPast
    private var next: (() -> Void)?

    private let unitID = Bundle.main.object(forInfoDictionaryKey: "AdMobInterstitialID") as? String ?? ""

    /// Google's consent form first (where the law needs it), then Apple's tracking question, then ads.
    /// Both answers are respected; ads still show without tracking.
    func start() {
        guard !started else { return }
        started = true
        ConsentInformation.shared.requestConsentInfoUpdate(with: RequestParameters()) { [weak self] _ in
            DispatchQueue.main.async {
                guard let screen = Self.topController else { self?.startSDK(); return }
                ConsentForm.loadAndPresentIfRequired(from: screen) { _ in
                    DispatchQueue.main.async { self?.askToTrack() }
                }
            }
        }
    }

    private func askToTrack() {
        guard ConsentInformation.shared.canRequestAds else { return }
        // Someone who has just refused consent should not be asked a second time.
        guard !refusedConsent else { return startSDK() }
        ATTrackingManager.requestTrackingAuthorization { [weak self] _ in
            DispatchQueue.main.async { self?.startSDK() }
        }
    }

    /// The consent form saves its result under these standard IAB names; the first purpose is device storage.
    private var refusedConsent: Bool {
        let saved = UserDefaults.standard
        return saved.integer(forKey: "IABTCF_gdprApplies") == 1
            && saved.string(forKey: "IABTCF_PurposeConsents")?.hasPrefix("1") != true
    }

    private func startSDK() {
        guard ConsentInformation.shared.canRequestAds, !unitID.isEmpty else { return }
        MobileAds.shared.start { [weak self] _ in
            DispatchQueue.main.async { self?.load() }
        }
    }

    private func load() {
        guard ConsentInformation.shared.canRequestAds, !unitID.isEmpty, !loading, ad == nil else { return }
        loading = true
        InterstitialAd.load(with: unitID, request: Request()) { [weak self] ad, _ in
            DispatchQueue.main.async {
                guard let self else { return }
                self.loading = false
                self.ad = ad
                ad?.fullScreenContentDelegate = self
                if ad == nil { self.scheduleRetry() } else { self.retryAttempt = 0 }
            }
        }
    }

    /// A transient no-fill or network error should not leave the app without an ad for the session.
    private func scheduleRetry() {
        retryAttempt = min(retryAttempt + 1, 5)
        let delay = min(5 * pow(2, Double(retryAttempt - 1)), 60)
        DispatchQueue.main.asyncAfter(deadline: .now() + delay) { [weak self] in self?.load() }
    }

    /// Continues immediately when no ad is ready, so the player is never blocked.
    func show(then next: @escaping () -> Void) {
        guard let ad, let screen = Self.topController, Date().timeIntervalSince(lastShown) >= Self.minimumInterval else {
            if started { load() }
            next()
            return
        }
        lastShown = Date()
        self.next = next
        ad.present(from: screen)
    }

    func adDidDismissFullScreenContent(_ ad: FullScreenPresentingAd) { finish() }
    func ad(_ ad: FullScreenPresentingAd, didFailToPresentFullScreenContentWithError error: Error) { finish() }

    private func finish() {
        ad = nil
        let next = self.next
        self.next = nil
        load()
        next?()
    }

    /// True in regions, such as the UK or EEA, where Google requires a way to change the choice.
    var privacyOptionsRequired: Bool { ConsentInformation.shared.privacyOptionsRequirementStatus == .required }

    func showPrivacyOptions(onUnavailable: @escaping () -> Void) {
        guard let screen = Self.topController else { return onUnavailable() }
        ConsentForm.presentPrivacyOptionsForm(from: screen) { error in
            if error != nil { DispatchQueue.main.async(execute: onUnavailable) }
        }
    }

    private static var topController: UIViewController? {
        let window = UIApplication.shared.connectedScenes.compactMap { ($0 as? UIWindowScene)?.keyWindow }.first
        var top = window?.rootViewController
        while let presented = top?.presentedViewController { top = presented }
        return top
    }
}
