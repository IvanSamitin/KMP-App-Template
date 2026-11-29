import SwiftUI
import ComposeApp
//import GoogleMaps

@main
struct iOSApp: App {
    init() {
        KoinKt.doInitKoin()
            //   GMSServices.provideAPIKey("AIzaSyBwGnbRD9lszoqhWcyD7jnqWKBLjqtzj0Y")
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
