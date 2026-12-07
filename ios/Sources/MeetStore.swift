import SwiftUI
import WebKit

/// Saves Google Meet recordings (sent in chunks by the page recorder) to the app's Documents folder.
final class MeetStore: NSObject, WKScriptMessageHandler {
    static let shared = MeetStore()
    let dir: URL
    private var handles: [String: FileHandle] = [:]
    private var liveIds = Set<String>()
    private let q = DispatchQueue(label: "storm.meet.io")
    var onChange: (() -> Void)?

    override init() {
        let d = FileManager.default.urls(for: .documentDirectory, in: .userDomainMask)[0].appendingPathComponent("meet", isDirectory: true)
        try? FileManager.default.createDirectory(at: d, withIntermediateDirectories: true)
        dir = d
        super.init()
    }

    // MARK: settings
    private func flag(_ k: String, _ d: Bool) -> Bool { UserDefaults.standard.object(forKey: k) as? Bool ?? d }
    var auto: Bool { get { flag("met_auto", true) } set { UserDefaults.standard.set(newValue, forKey: "met_auto") } }
    var video: Bool { get { flag("met_video", false) } set { UserDefaults.standard.set(newValue, forKey: "met_video") } }
    var ok: Bool { get { flag("met_ok", false) } set { UserDefaults.standard.set(newValue, forKey: "met_ok") } }

    var cfgJS: String { "window.__stormMeetCfg={auto:\(auto && ok),video:\(video)};" }

    static func script() -> WKUserScript? {
        guard let u = Bundle.main.url(forResource: "rec", withExtension: "js", subdirectory: "Meet"),
              let js = try? String(contentsOf: u, encoding: .utf8) else { return nil }
        return WKUserScript(source: MeetStore.shared.cfgJS + js, injectionTime: .atDocumentStart, forMainFrameOnly: true)
    }

    // MARK: index
    private func index() -> [[String: Any]] {
        guard let s = UserDefaults.standard.string(forKey: "met_idx"), let d = s.data(using: .utf8),
              let a = (try? JSONSerialization.jsonObject(with: d)) as? [[String: Any]] else { return [] }
        return a
    }
    private func save(_ a: [[String: Any]]) {
        if let d = try? JSONSerialization.data(withJSONObject: a), let s = String(data: d, encoding: .utf8) { UserDefaults.standard.set(s, forKey: "met_idx") }
    }

    // MARK: messages from the page
    func userContentController(_ c: WKUserContentController, didReceive m: WKScriptMessage) {
        guard m.frameInfo.securityOrigin.host == "meet.google.com", let s = m.body as? String, let d = s.data(using: .utf8),
              let o = (try? JSONSerialization.jsonObject(with: d)) as? [String: Any] else { return }
        handle(o)
    }

    private func handle(_ o: [String: Any]) {
        let t = o["t"] as? String ?? ""
        let id = (o["id"] as? String ?? "").filter { $0.isLetter || $0.isNumber || $0 == "-" || $0 == "_" }
        switch t {
        case "start":
            guard !id.isEmpty else { return }
            let ext = (o["ext"] as? String ?? "mp4").filter { $0.isLetter || $0.isNumber }
            let file = id + "." + ext
            let url = dir.appendingPathComponent(file)
            FileManager.default.createFile(atPath: url.path, contents: nil)
            q.async { self.handles[id] = try? FileHandle(forWritingTo: url) }
            var a = index()
            a.append(["id": id, "file": file, "t": Date().timeIntervalSince1970 * 1000, "kind": (o["kind"] as? String) == "video" ? "video" : "audio",
                      "title": o["title"] as? String ?? "Meeting", "dur": 0, "live": true])
            save(a); liveIds.insert(id); onChange?()
        case "chunk":
            guard let b = o["d"] as? String else { return }
            q.async { if let h = self.handles[id], let data = Data(base64Encoded: b) { h.seekToEndOfFile(); h.write(data) } }
        case "stop":
            let dur = o["dur"] as? Int ?? 0
            q.async {
                try? self.handles[id]?.close(); self.handles[id] = nil
                DispatchQueue.main.async {
                    var a = self.index()
                    for i in a.indices where (a[i]["id"] as? String) == id { a[i]["dur"] = dur; a[i]["live"] = false }
                    self.save(a); self.liveIds.remove(id); self.onChange?()
                }
            }
        default: break
        }
    }

    // MARK: data for the MET page
    func payload() -> [String: Any] {
        var recs: [[String: Any]] = []
        var live: Any = NSNull()
        for var m in index().reversed() {
            guard let f = m["file"] as? String else { continue }
            let u = dir.appendingPathComponent(f)
            guard let attr = try? FileManager.default.attributesOfItem(atPath: u.path) else { continue }
            m["size"] = (attr[.size] as? NSNumber)?.intValue ?? 0
            m["url"] = u.absoluteString
            if let id = m["id"] as? String, liveIds.contains(id), live is NSNull { live = ["t": m["t"] ?? 0, "title": m["title"] ?? "Meeting"] }
            recs.append(m)
        }
        return ["recs": recs, "cfg": ["auto": auto, "video": video, "ok": ok], "live": live]
    }

    func file(_ id: String) -> URL? {
        guard let m = index().first(where: { ($0["id"] as? String) == id }), let f = m["file"] as? String else { return nil }
        return dir.appendingPathComponent(f)
    }

    func delete(_ id: String) {
        if liveIds.contains(id) { return }
        if let u = file(id) { try? FileManager.default.removeItem(at: u) }
        save(index().filter { ($0["id"] as? String) != id })
    }
}

func presentShare(_ items: [Any]) {
    let vc = UIActivityViewController(activityItems: items, applicationActivities: nil)
    guard var top = UIApplication.shared.connectedScenes.compactMap({ ($0 as? UIWindowScene)?.keyWindow }).first?.rootViewController else { return }
    while let p = top.presentedViewController { top = p }
    vc.popoverPresentationController?.sourceView = top.view
    top.present(vc, animated: true)
}

// MARK: - the MET sheet

struct MetWeb: UIViewRepresentable {
    let onClose: () -> Void
    let onOpen: (String) -> Void
    let stopCall: () -> Void
    let applyCfg: () -> Void
    let theme: Int
    let accent: String

    func makeCoordinator() -> MetCoordinator { MetCoordinator(onClose, onOpen, stopCall, applyCfg) }

    func makeUIView(context: Context) -> WKWebView {
        let cfg = WKWebViewConfiguration()
        cfg.userContentController.add(context.coordinator, name: "StormMeetUI")
        let w = WKWebView(frame: .zero, configuration: cfg)
        w.isOpaque = false
        w.backgroundColor = UIColor.clear
        context.coordinator.web = w
        MeetStore.shared.onChange = { [weak c = context.coordinator] in c?.push() }
        if let u = Bundle.main.url(forResource: "index", withExtension: "html", subdirectory: "Meet"),
           var comps = URLComponents(url: u, resolvingAgainstBaseURL: false) {
            comps.queryItems = [URLQueryItem(name: "oled", value: theme == 1 ? "1" : "0"),
                                URLQueryItem(name: "mini", value: theme == 2 ? "1" : "0"),
                                URLQueryItem(name: "acc", value: accent)]
            if let full = comps.url { w.loadFileURL(full, allowingReadAccessTo: URL(fileURLWithPath: "/")) }
        }
        return w
    }

    func updateUIView(_ uiView: WKWebView, context: Context) {}

    static func dismantleUIView(_ uiView: WKWebView, coordinator: MetCoordinator) { MeetStore.shared.onChange = nil }
}

final class MetCoordinator: NSObject, WKScriptMessageHandler {
    let onClose: () -> Void
    let onOpen: (String) -> Void
    let stopCall: () -> Void
    let applyCfg: () -> Void
    weak var web: WKWebView?

    init(_ c: @escaping () -> Void, _ o: @escaping (String) -> Void, _ s: @escaping () -> Void, _ a: @escaping () -> Void) {
        onClose = c; onOpen = o; stopCall = s; applyCfg = a
        super.init()
    }

    func push() {
        guard let d = try? JSONSerialization.data(withJSONObject: MeetStore.shared.payload()), let s = String(data: d, encoding: .utf8) else { return }
        let safe = s.replacingOccurrences(of: "\u{2028}", with: "\\u2028").replacingOccurrences(of: "\u{2029}", with: "\\u2029")
        web?.evaluateJavaScript("window.metData&&window.metData(\(safe))")
    }

    func userContentController(_ c: WKUserContentController, didReceive m: WKScriptMessage) {
        guard let d = m.body as? [String: Any], let a = d["a"] as? String else { return }
        DispatchQueue.main.async {
            let st = MeetStore.shared
            switch a {
            case "list": self.push()
            case "set":
                if let v = d["auto"] as? Bool { st.auto = v }
                if let v = d["video"] as? Bool { st.video = v }
                if let v = d["ok"] as? Bool { st.ok = v }
                self.applyCfg(); self.push()
            case "del": if let id = d["id"] as? String { st.delete(id); self.push() }
            case "share", "view": if let id = d["id"] as? String, let u = st.file(id) { presentShare([u]) }
            case "stop": self.stopCall()
            case "close": self.onClose()
            case "meet": if let u = d["url"] as? String, u.hasPrefix("https://meet.google.com/") { self.onOpen(u) }
            default: break
            }
        }
    }
}
