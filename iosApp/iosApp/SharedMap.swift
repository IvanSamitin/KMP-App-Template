//
//  SharedMap.swift
//  iosApp
//
//  Created by Иван Самитин on 03.11.2025.
//  Copyright © 2025 orgName. All rights reserved.
//

import SwiftUI
import MapKit
import ComposeApp


class NativeMapViewFactory : NativeViewFactory{
    static var shared = NativeMapViewFactory()
    
    func createMapView(name: String, latitude: Double, longitude: Double) -> UIViewController {
        let view = SharedMap(name: name, latitude: latitude, longitude: longitude)
        return UIHostingController(rootView: view)
    }
    
}

struct Location: Identifiable {
    let id = UUID()
    let name: String
    let coordinate: CLLocationCoordinate2D
}

struct SharedMap: View {
    var name: String
    var latitude: Double
    var longitude: Double
    
    @State private var region: MKCoordinateRegion

    init(name: String, latitude: Double, longitude: Double) {
        self.name = name
        self.latitude = latitude
        self.longitude = longitude
        
        self._region = State(initialValue: MKCoordinateRegion(
            center: CLLocationCoordinate2D(latitude: latitude, longitude: longitude),
            span: MKCoordinateSpan(latitudeDelta: 0.01, longitudeDelta: 0.01)
        ))
    }

    var body: some View {
        Map(coordinateRegion: $region, annotationItems: [Location(name: name, coordinate: CLLocationCoordinate2D(latitude: latitude, longitude: longitude))]) { location in
            MapAnnotation(coordinate: location.coordinate) {
                VStack(spacing: 4) {
                    Text(location.name)
                        .font(.caption)
                        .fontWeight(.medium)
                        .foregroundColor(.white)
                        .padding(.horizontal, 6)
                        .padding(.vertical, 2)
                        .background(Color.blue)
                        .cornerRadius(4)
                    Image(systemName: "mappin.and.ellipse")
                        .foregroundColor(.red)
                        .font(.title2)
                }
            }
        }
        .ignoresSafeArea()
    }
}
