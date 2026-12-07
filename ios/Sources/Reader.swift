import SwiftUI
import WebKit

/// Reader mode: pulls the article text out of the current page and shows it in a clean, readable sheet.
enum ReaderStore {
    static var pending: String?

    static var script: String? {
        guard let u = Bundle.main.url(forResource: "extract", withExtension: "js", subdirectory: "Reader") else { return nil }
        return try? String(contentsOf: u, encoding: .utf8)
    }

    static func extract(_ w: WKWebView?, done: @escaping () -> Void) {
        pending = nil
        guard let w = w, let u = w.url, u.scheme?.hasPrefix("http") == true, let js = script else { done(); return }
        w.evaluateJavaScript(js) { r, _ in
            if let s = r as? String, !s.isEmpty { pending = s }
            done()
        }
    }
}

struct ReaderWeb: UIViewRepresentable {
    let onClose: () -> Void
    let onOpen: (String) -> Void
    let theme: Int
    let accent: String

    func makeCoordinator() -> ReaderCoordinator { ReaderCoordinator(onClose, onOpen) }

    func makeUIView(context: Context) -> WKWebView {
        let cfg = WKWebViewConfiguration()
        cfg.userContentController.add(context.coordinator, name: "StormReaderUI")
        let w = WKWebView(frame: .zero, configuration: cfg)
        w.isOpaque = false
        w.backgroundColor = UIColor.clear
        context.coordinator.web = w
        if let u = Bundle.main.url(forResource: "index", withExtension: "html", subdirectory: "Reader"),
           var comps = URLComponents(url: u, resolvingAgainstBaseURL: false) {
            comps.queryItems = [URLQueryItem(name: "oled", value: theme == 1 ? "1" : "0"), URLQueryItem(name: "acc", value: accent)]
            if let full = comps.url { w.loadFileURL(full, allowingReadAccessTo: u.deletingLastPathComponent()) }
        }
        return w
    }

    func updateUIView(_ uiView: WKWebView, context: Context) {}
}

final class ReaderCoordinator: NSObject, WKScriptMessageHandler {
    let onClose: () -> Void
    let onOpen: (String) -> Void
    weak var web: WKWebView?

    init(_ c: @escaping () -> Void, _ o: @escaping (String) -> Void) { onClose = c; onOpen = o; super.init() }

    func userContentController(_ c: WKUserContentController, didReceive m: WKScriptMessage) {
        guard let d = m.body as? [String: Any], let a = d["a"] as? String else { return }
        DispatchQueue.main.async {
            switch a {
            case "ready":
                var js = ReaderStore.pending ?? "null"
                js = js.replacingOccurrences(of: "\u{2028}", with: "\\u2028").replacingOccurrences(of: "\u{2029}", with: "\\u2029")
                self.web?.evaluateJavaScript("window.readerData&&window.readerData(\(js))")
            case "close": self.web?.evaluateJavaScript("window.speechSynthesis&&window.speechSynthesis.cancel()"); self.onClose()
            case "open": if let u = d["url"] as? String, u.hasPrefix("http") { self.onOpen(u) }
            default: break
            }
        }
    }
}
