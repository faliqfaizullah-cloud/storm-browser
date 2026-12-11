import SwiftUI
import UIKit

extension Color {
    init(hex: UInt32) {
        self.init(.sRGB, red: Double((hex >> 16) & 255) / 255, green: Double((hex >> 8) & 255) / 255, blue: Double(hex & 255) / 255, opacity: 1)
    }
}

/// Blend a colour 40% towards white (used by the Minimal theme).
func softHex(_ h: UInt32) -> UInt32 {
    func f(_ v: UInt32) -> UInt32 { UInt32(Double(v) * 0.6 + 255 * 0.4) }
    return (f((h >> 16) & 255) << 16) | (f((h >> 8) & 255) << 8) | f(h & 255)
}

func n2(_ n: Int) -> String { String(format: "%02d", n) }

struct Palette {
    static let accents: [UInt32] = [0xFF5500, 0x4A4DFF, 0xC8F23C, 0xFF4FA3, 0x8E6BFF, 0xFFC928]
    let theme: Int          // 0 light, 1 OLED, 2 minimal
    let accentIndex: Int

    var mini: Bool { theme == 2 }
    var paper: Color { theme == 1 ? Color.black : (theme == 2 ? Color.white : Color(hex: 0xF0EEE9)) }
    var ink: Color { theme == 1 ? Color(hex: 0xF2F2F2) : (theme == 2 ? Color(hex: 0x1C1C1E) : Color(hex: 0x111111)) }
    var line: CGFloat { theme == 2 ? 0.7 : 1.6 }
    var acc: Color {
        let h = Palette.accents[accentIndex % Palette.accents.count]
        return Color(hex: mini ? softHex(h) : h)
    }
    var onAcc: Color { (!mini && (accentIndex == 1 || accentIndex == 4)) ? Color.white : Color(hex: 0x111111) }

    func D(_ s: CGFloat) -> Font { mini ? Font.system(size: s, weight: .light) : Font.custom("AvenirNextCondensed-Heavy", size: s) }
    func L(_ s: CGFloat) -> Font { mini ? Font.system(size: s, weight: .medium) : Font.custom("AvenirNextCondensed-DemiBold", size: s) }
}

/// Big display text (heavy condensed, upper-case — or light sentence-case in the Minimal theme).
struct DText: View {
    @ObservedObject var store = Store.shared
    let s: String
    let size: CGFloat
    var color: Color? = nil
    var body: some View {
        let p = store.palette
        Text(p.mini ? s : s.uppercased())
            .font(p.D(size))
            .foregroundColor(color ?? p.ink)
            .lineSpacing(p.mini ? 0 : -size * 0.12)
    }
}

/// Small label text.
struct LText: View {
    @ObservedObject var store = Store.shared
    let s: String
    let size: CGFloat
    var color: Color? = nil
    var body: some View {
        let p = store.palette
        Text(p.mini ? s : s.uppercased())
            .font(p.L(size))
            .tracking(p.mini ? 0.2 : 0.6)
            .foregroundColor(color ?? p.ink)
    }
}

extension View {
    func boxed(_ color: Color, _ width: CGFloat) -> some View {
        self.overlay(Rectangle().stroke(color, lineWidth: width))
    }
}


// MARK: - glass cards and soft colour orbs (upper part of Home)

extension View {
    /// Frosted-glass card: blurred material, light sheen, thin bright edge.
    func glass(_ p: Palette, tint: Color? = nil, tintOpacity: Double = 0.55, radius: CGFloat = 20) -> some View {
        let dark = p.theme == 1
        return self
            .background {
                ZStack {
                    Rectangle().fill(.ultraThinMaterial).environment(\.colorScheme, dark ? .dark : .light)
                    if let t = tint { Rectangle().fill(t.opacity(tintOpacity)) }
                    LinearGradient(colors: [Color.white.opacity(dark ? 0.16 : 0.38), Color.white.opacity(dark ? 0.03 : 0.06)], startPoint: .topLeading, endPoint: .bottomTrailing)
                }
            }
            .clipShape(RoundedRectangle(cornerRadius: radius, style: .continuous))
            .overlay(RoundedRectangle(cornerRadius: radius, style: .continuous).stroke(Color.white.opacity(dark ? 0.24 : 0.7), lineWidth: 1))
            .shadow(color: Color.black.opacity(dark ? 0.35 : 0.10), radius: 14, x: 0, y: 8)
    }
}

/// Large blurred colour orbs that sit behind the glass cards.
struct Aurora: View {
    let acc: Color
    var body: some View {
        ZStack {
            Circle().fill(acc.opacity(0.62)).frame(width: 300, height: 300).offset(x: 120, y: -170)
            Circle().fill(Color(hex: 0x5B7CFF).opacity(0.5)).frame(width: 260, height: 260).offset(x: -140, y: -30)
            Circle().fill(Color(hex: 0xFF5FB8).opacity(0.42)).frame(width: 240, height: 240).offset(x: 110, y: 130)
        }
        .blur(radius: 55)
        .frame(maxWidth: .infinity)
        .frame(height: 540)
        .clipped()
        .mask(LinearGradient(colors: [Color.black, Color.black, Color.clear], startPoint: .top, endPoint: .bottom))
        .allowsHitTesting(false)
    }
}
