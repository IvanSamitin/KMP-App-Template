import platform.UIKit.UIViewController

interface NativeViewFactory {
    fun createMapView(
        name: String,
        latitude: Double,
        longitude: Double,
    ): UIViewController
}
