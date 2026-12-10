import SwiftUI
import WebKit
import MediaPlayer

/// Finds the songs in the iPhone's Music library and plays them with lock-screen controls.
final class MusicStore {
    static let shared = MusicStore()
    private var items: [UInt64: MPMediaItem] = [:]
    private let player = MPMusicPlayerController.applicationMusicPlayer
    private var rate: Float = 1
    private var repeatV = 0
    private var sleepItem: DispatchWorkItem?

    var authorized: Bool { MPMediaLibrary.authorizationStatus() == .authorized }

    func requestAccess(_ done: @escaping (Bool) -> Void) {
        MPMediaLibrary.requestAuthorization { s in DispatchQueue.main.async { done(s == .authorized) } }
    }

    func library() -> [String: Any] {
        guard authorized else { return ["perm": false, "tracks": []] }
        var map: [UInt64: MPMediaItem] = [:]
        var tracks: [[Any]] = []
        for it in MPMediaQuery.songs().items ?? [] {
            guard it.assetURL != nil, !it.isCloudItem, !it.hasProtectedAsset else { continue }
            map[it.persistentID] = it
            tracks.append([String(it.persistentID), it.title ?? "Unknown", it.artist ?? "", it.albumTitle ?? "", String(it.albumPersistentID),
                           Int(it.playbackDuration * 1000), it.genre ?? "", Int(it.dateAdded.timeIntervalSince1970)])
        }
        items = map
        return ["perm": true, "tracks": tracks]
    }

    func play(_ ids: [String]) {
        let list = ids.compactMap { UInt64($0) }.compactMap { items[$0] }
        guard !list.isEmpty else { return }
        player.setQueue(with: MPMediaItemCollection(items: list))
        player.shuffleMode = .off
        player.repeatMode = repeatV == 1 ? .one : (repeatV == 2 ? MPMusicRepeatMode.none : .all)
        player.play()
        if rate != 1 { player.currentPlaybackRate = rate }
    }

    func setRate(_ v: Double) { rate = Float(v); if player.playbackState == .playing { player.currentPlaybackRate = rate } }
    func setRepeat(_ v: Int) { repeatV = v; player.repeatMode = v == 1 ? .one : (v == 2 ? MPMusicRepeatMode.none : .all) }
    func sleep(_ minutes: Int, _ onFire: @escaping () -> Void) {
        sleepItem?.cancel(); sleepItem = nil
        guard minutes > 0 else { return }
        let w = DispatchWorkItem { [weak self] in self?.player.pause(); onFire() }
        sleepItem = w
        DispatchQueue.main.asyncAfter(deadline: .now() + .seconds(minutes * 60), execute: w)
    }

    func toggle() { if player.playbackState == .playing { player.pause() } else { player.play() } }
    func next() { player.skipToNextItem() }
    func prev() { if player.currentPlaybackTime > 4 { player.skipToBeginning() } else { player.skipToPreviousItem() } }
    func seek(_ ms: Double) { player.currentPlaybackTime = ms / 1000 }

    func state() -> [String: Any] {
        guard let it = player.nowPlayingItem else { return [:] }
        return ["id": String(it.persistentID), "playing": player.playbackState == .playing, "pos": player.currentPlaybackTime * 1000, "dur": it.playbackDuration * 1000]
    }

    func art(_ ids: [String]) -> [String: String] {
        var out: [String: String] = [:]
        for id in ids {
            var s = ""
            if let u = UInt64(id), let it = items[u], let img = it.artwork?.image(at: CGSize(width: 240, height: 240)), let d = img.jpegData(compressionQuality: 0.75) {
                s = "data:image/jpeg;base64," + d.base64EncodedString()
            }
            out[id] = s
        }
        return out
    }

    /// Script that lets the Music screen see and control media playing in a browser tab.
    static func webScript() -> WKUserScript? {
        guard let u = Bundle.main.url(forResource: "web", withExtension: "js", subdirectory: "Music"),
              let js = try? String(contentsOf: u, encoding: .utf8) else { return nil }
        return WKUserScript(source: js, injectionTime: .atDocumentStart, forMainFrameOnly: true)
    }
}

/// Receives media info from a tab without keeping the tab alive.
final class WeakMsg: NSObject, WKScriptMessageHandler {
    weak var tab: TabState?
    init(_ t: TabState) { tab = t }
    func userContentController(_ c: WKUserContentController, didReceive m: WKScriptMessage) {
        guard m.frameInfo.isMainFrame, let s = m.body as? String else { return }
        tab?.mp = s == "null" ? nil : s
        tab?.mpAt = Date()
    }
}

// MARK: - the Music sheet

struct MusicWeb: UIViewRepresentable {
    let onClose: () -> Void
    let onOpen: (String) -> Void
    let tabs: () -> [TabState]
    let theme: Int

    func makeCoordinator() -> MusicCoordinator { MusicCoordinator(onClose, onOpen, tabs) }

    func makeUIView(context: Context) -> WKWebView {
        let cfg = WKWebViewConfiguration()
        cfg.userContentController.add(context.coordinator, name: "StormMusicUI")
        let w = WKWebView(frame: .zero, configuration: cfg)
        w.isOpaque = false
        w.backgroundColor = UIColor.clear
        w.scrollView.isScrollEnabled = false
        w.scrollView.bounces = false
        context.coordinator.web = w
        if let u = Bundle.main.url(forResource: "index", withExtension: "html", subdirectory: "Music"),
           var comps = URLComponents(url: u, resolvingAgainstBaseURL: false) {
            comps.queryItems = [URLQueryItem(name: "oled", value: theme == 1 ? "1" : "0")]
            if let full = comps.url { w.loadFileURL(full, allowingReadAccessTo: u.deletingLastPathComponent()) }
        }
        return w
    }

    func updateUIView(_ uiView: WKWebView, context: Context) {}
}

final class MusicCoordinator: NSObject, WKScriptMessageHandler {
    let onClose: () -> Void
    let onOpen: (String) -> Void
    let tabs: () -> [TabState]
    weak var web: WKWebView?

    init(_ c: @escaping () -> Void, _ o: @escaping (String) -> Void, _ t: @escaping () -> [TabState]) { onClose = c; onOpen = o; tabs = t; super.init() }

    func send(_ type: String, _ obj: Any) {
        guard JSONSerialization.isValidJSONObject(obj), let d = try? JSONSerialization.data(withJSONObject: obj), let s = String(data: d, encoding: .utf8) else { return }
        let safe = s.replacingOccurrences(of: "\u{2028}", with: "\\u2028").replacingOccurrences(of: "\u{2029}", with: "\\u2029")
        web?.evaluateJavaScript("window.musicRecv&&window.musicRecv('\(type)',\(safe))")
    }

    func pushLib() {
        DispatchQueue.global(qos: .userInitiated).async {
            let lib = MusicStore.shared.library()
            DispatchQueue.main.async { self.send("lib", lib) }
        }
    }

    func webList() -> [[String: Any]] {
        var out: [[String: Any]] = []
        let now = Date()
        for (i, t) in tabs().enumerated() {
            guard let s = t.mp, now.timeIntervalSince(t.mpAt) < 6, let d = s.data(using: .utf8),
                  var j = (try? JSONSerialization.jsonObject(with: d)) as? [String: Any] else { continue }
            j["tab"] = i
            out.append(j)
        }
        return out
    }

    func userContentController(_ c: WKUserContentController, didReceive m: WKScriptMessage) {
        guard let d = m.body as? [String: Any], let a = d["a"] as? String else { return }
        DispatchQueue.main.async {
            let st = MusicStore.shared
            switch a {
            case "lib": self.pushLib()
            case "perm": st.requestAccess { _ in self.pushLib() }
            case "art":
                let ids = d["ids"] as? [String] ?? []
                DispatchQueue.global(qos: .userInitiated).async { let r = st.art(ids); DispatchQueue.main.async { self.send("art", r) } }
            case "play": st.play(d["ids"] as? [String] ?? [])
            case "toggle": st.toggle()
            case "next": st.next()
            case "prev": st.prev()
            case "seek": st.seek((d["ms"] as? Double) ?? 0)
            case "poll":
                if (d["src"] as? String) == "web" { self.send("web", self.webList()) } else { self.send("state", st.state()) }
            case "wcmd":
                let all = self.tabs()
                if let ti = d["tab"] as? Int, ti >= 0, ti < all.count, let w = all[ti].web {
                    let cmd = ((d["c"] as? String) ?? "").filter { $0.isLetter || $0.isNumber }
                    let v = (d["v"] as? Double).map { String($0) } ?? "null"
                    w.evaluateJavaScript("window.__stormWeb&&window.__stormWeb.cmd(\"\(cmd)\",\(v))")
                }
            case "open": if let u = d["url"] as? String, u.hasPrefix("https://") { self.onOpen(u) }
            case "set":
                let k = d["k"] as? String ?? "", v = (d["v"] as? Double) ?? 0
                if k == "speed" { st.setRate(v) }
                else if k == "repeat" { st.setRepeat(Int(v)) }
                else if k == "sleep" { st.sleep(Int(v)) { self.tabs().forEach { t in if t.mp != nil { t.web?.evaluateJavaScript("window.__stormWeb&&window.__stormWeb.cmd('pause')") } } } }
            case "close": self.onClose()
            default: break
            }
        }
    }
}
