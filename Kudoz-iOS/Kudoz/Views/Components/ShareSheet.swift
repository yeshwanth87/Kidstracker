import SwiftUI
import UIKit

struct ActivityShareItem: Identifiable {
    let id = UUID()
    let items: [Any]
    let subject: String?
}

struct ShareSheet: UIViewControllerRepresentable {
    let items: [Any]
    var subject: String?

    func makeUIViewController(context: Context) -> UIActivityViewController {
        let controller = UIActivityViewController(activityItems: items, applicationActivities: nil)
        if let subject {
            controller.setValue(subject, forKey: "subject")
        }
        return controller
    }

    func updateUIViewController(_ uiViewController: UIActivityViewController, context: Context) {}
}
