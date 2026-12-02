import SwiftUI
#if canImport(FirebaseCore)
import FirebaseCore
#endif

@main
struct KudozApp: App {
    init() {
        #if canImport(FirebaseCore)
        if Bundle.main.path(forResource: "GoogleService-Info", ofType: "plist") != nil {
            FirebaseApp.configure()
        }
        #endif
    }

    var body: some Scene {
        WindowGroup {
            KudozAppRootView()
        }
    }
}
