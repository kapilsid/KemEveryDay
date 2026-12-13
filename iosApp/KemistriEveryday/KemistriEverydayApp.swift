import FirebaseCore
import FirebaseCrashlytics
import Shared
import SwiftUI

@main
struct KemistriEverydayApp: App {
    @UIApplicationDelegateAdaptor(AppDelegate.self) private var delegate
    @Environment(\.scenePhase) private var scenePhase

    var body: some Scene {
        WindowGroup {
            GameView(app: delegate.app)
                .ignoresSafeArea()
                // Friend challenge links: kemdaily:// and https://www.edbetter.uk/everyday/challenge/
                .onOpenURL { delegate.app.openLink(url: $0.absoluteString) }
        }
        .onChange(of: scenePhase) { phase in
            if phase != .inactive { delegate.app.refreshReminder() }
        }
    }
}

final class AppDelegate: NSObject, UIApplicationDelegate {
    /// Created on first use, after Firebase has been configured below.
    private(set) lazy var app = IosApp(bridge: Bridge())

    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil
    ) -> Bool {
        // GoogleService-Info.plist is not in Git. Without it the game works with local scores only.
        if Bundle.main.path(forResource: "GoogleService-Info", ofType: "plist") != nil {
            AppCheckSetup.install()
            FirebaseApp.configure()
        }
        return true
    }
}

private struct GameView: UIViewControllerRepresentable {
    let app: IosApp
    func makeUIViewController(context: Context) -> UIViewController { app.controller() }
    func updateUIViewController(_ controller: UIViewController, context: Context) {}
}
