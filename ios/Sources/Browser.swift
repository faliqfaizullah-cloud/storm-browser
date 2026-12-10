import SwiftUI
import WebKit

/// One browser tab: owns its WKWebView and publishes the bits the UI needs.
final class TabState: NSObject, ObservableObject, Identifiable, WKNavigationDelegate, WKUIDelegate {
    let id = UUID()
    let priv: Bool
    @Published var url = ""
    @Published var title = "New tab"
    @Published var canBack = false
    @Published var canFwd = false
    @Published var loading = false
    @Published var progress: Double = 0
    @Published var showHome = true

    var web: WKWebView?
    var mp: String?
    var mpAt = Date.distantPast
    weak var browser: Browser?
    private var obs: [NSKeyValueObservation] = []

    init(priv: Bool) {
        self.priv = priv
        super.init()
    }

    func ensureWeb(popup: WKWebViewConfiguration? = nil) -> WKWebView {
        if let w = web { return w }
        // a sign-in pop-up must use the configuration WebKit hands us, so it stays connected to the page that opened it
        let cfg = popup ?? WKWebViewConfiguration()
        if popup == nil {
            cfg.websiteDataStore = priv ? WKWebsiteDataStore.nonPersistent() : WKWebsiteDataStore.default()
            cfg.allowsInlineMediaPlayback = true
            cfg.mediaTypesRequiringUserActionForPlayback = []
            AdBlock.attach(to: cfg.userContentController)
            cfg.userContentController.add(MeetStore.shared, name: "StormMeet")
            cfg.userContentController.add(WeakMsg(self), name: "StormWeb")
            if let mw = MusicStore.webScript() { cfg.userContentController.addUserScript(mw) }
            if let ms = MeetStore.script() { cfg.userContentController.addUserScript(ms) }
        }
        let w = WKWebView(frame: .zero, configuration: cfg)
        w.navigationDelegate = self
        w.uiDelegate = self
        w.allowsBackForwardNavigationGestures = true
        w.isFindInteractionEnabled = true
        w.customUserAgent = "Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.0 Mobile/15E148 Safari/604.1"
        obs = [
            w.observe(\.url, options: [.new]) { [weak self] wv, _ in
                DispatchQueue.main.async { self?.url = wv.url?.absoluteString ?? "" }
            },
            w.observe(\.title, options: [.new]) { [weak self] wv, _ in
                DispatchQueue.main.async { if let t = wv.title, !t.isEmpty { self?.title = t } }
            },
            w.observe(\.canGoBack, options: [.new]) { [weak self] wv, _ in
                DispatchQueue.main.async { self?.canBack = wv.canGoBack }
            },
            w.observe(\.canGoForward, options: [.new]) { [weak self] wv, _ in
                DispatchQueue.main.async { self?.canFwd = wv.canGoForward }
            },
            w.observe(\.estimatedProgress, options: [.new]) { [weak self] wv, _ in
                DispatchQueue.main.async { self?.progress = wv.estimatedProgress }
            },
            w.observe(\.isLoading, options: [.new]) { [weak self] wv, _ in
                DispatchQueue.main.async { self?.loading = wv.isLoading }
            }
        ]
        web = w
        return w
    }

    static func fix(_ s: String) -> URL? {
        if s.contains("://") { return URL(string: s) }
        if s.contains(".") && !s.contains(" ") { return URL(string: "https://" + s) }
        let q = s.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? s
        return URL(string: Store.engines[Store.shared.engine % Store.engines.count].1 + q)
    }

    func load(_ text: String) {
        let t = text.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !t.isEmpty, let u = TabState.fix(t) else { return }
        showHome = false
        ensureWeb().load(URLRequest(url: u))
    }

    func goBack() {
        if let w = web, w.canGoBack { w.goBack() } else { showHome = true }
    }

    // MARK: WKNavigationDelegate / WKUIDelegate
    func webView(_ webView: WKWebView, didFinish navigation: WKNavigation!) {
        let u = webView.url?.absoluteString ?? ""
        let t = webView.title ?? u
        if !priv && !u.isEmpty { Store.shared.addHistory(title: t, url: u) }
    }

    // camera and microphone are only ever offered to Google Meet
    func webView(_ webView: WKWebView, requestMediaCapturePermissionFor origin: WKSecurityOrigin, initiatedByFrame frame: WKFrameInfo,
                 type: WKMediaCaptureType, decisionHandler: @escaping (WKPermissionDecision) -> Void) {
        decisionHandler(origin.host == "meet.google.com" ? .grant : .deny)
    }

    // Meet only works in the desktop version of the site
    func webView(_ webView: WKWebView, decidePolicyFor navigationAction: WKNavigationAction, preferences: WKWebpagePreferences,
                 decisionHandler: @escaping (WKNavigationActionPolicy, WKWebpagePreferences) -> Void) {
        if let u = navigationAction.request.url, let sc = u.scheme?.lowercased(),
           !["http", "https", "about", "file", "data", "blob"].contains(sc) {
            UIApplication.shared.open(u)
            decisionHandler(.cancel, preferences)
            return
        }
        if navigationAction.request.url?.host == "meet.google.com" {
            preferences.preferredContentMode = .desktop
            webView.customUserAgent = "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.0 Safari/605.1.15"
        } else if navigationAction.targetFrame?.isMainFrame == true {
            webView.customUserAgent = "Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.0 Mobile/15E148 Safari/604.1"
        }
        decisionHandler(.allow, preferences)
    }

    func webView(_ webView: WKWebView, createWebViewWith configuration: WKWebViewConfiguration,
                 for navigationAction: WKNavigationAction, windowFeatures: WKWindowFeatures) -> WKWebView? {
        // opened by a tap: give the page a real window so it can talk back to the page that opened it (Sign in with Google)
        guard let b = browser else { return nil }
        return b.newPopupTab(configuration: configuration, priv: priv).ensureWeb(popup: configuration)
    }

    func webViewDidClose(_ webView: WKWebView) {
        DispatchQueue.main.async {
            guard let b = self.browser, let i = b.tabs.firstIndex(where: { $0.web === webView }) else { return }
            b.close(i)
        }
    }
}

final class Browser: ObservableObject {
    @Published var tabs: [TabState] = []
    @Published var cur = 0
    @Published var closed: [String] = []

    var tab: TabState { tabs[min(max(cur, 0), tabs.count - 1)] }

    init() {
        newTab()
        AdBlock.onReady = { [weak self] in self?.applyAds() }
    }

    func newPopupTab(configuration: WKWebViewConfiguration, priv: Bool) -> TabState {
        let t = TabState(priv: priv)
        t.browser = self
        t.showHome = false
        tabs.append(t)
        cur = tabs.count - 1
        return t
    }

    func newTab(url: String? = nil, priv: Bool = false) {
        let t = TabState(priv: priv)
        t.browser = self
        tabs.append(t)
        cur = tabs.count - 1
        if let u = url { t.load(u) }
    }

    func close(_ i: Int) {
        guard tabs.indices.contains(i) else { return }
        tabs[i].web?.stopLoading()
        if !tabs[i].priv, tabs[i].url.hasPrefix("http") { closed.removeAll { $0 == tabs[i].url }; closed.append(tabs[i].url); if closed.count > 10 { closed.removeFirst() } }
        tabs.remove(at: i)
        if tabs.isEmpty { newTab() } else { cur = min(cur, tabs.count - 1) }
    }

    func reopen() {
        guard let u = closed.popLast() else { return }
        newTab(url: u)
    }

    func applyAds() {
        for t in tabs { if let w = t.web { AdBlock.attach(to: w.configuration.userContentController) } }
    }
}

/// Hosts a tab's WKWebView inside SwiftUI (the web view lives as long as the tab).
struct WebContainer: UIViewRepresentable {
    @ObservedObject var tab: TabState

    func makeUIView(context: Context) -> UIView { UIView() }

    func updateUIView(_ ui: UIView, context: Context) {
        let w = tab.ensureWeb()
        if w.superview !== ui {
            ui.subviews.forEach { $0.removeFromSuperview() }
            w.frame = ui.bounds
            w.autoresizingMask = [.flexibleWidth, .flexibleHeight]
            ui.addSubview(w)
        }
    }
}
