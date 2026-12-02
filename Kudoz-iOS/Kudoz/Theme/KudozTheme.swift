import SwiftUI

public enum KudozColors {
    // Brand & Palette
    public static let indigo = Color(argbHex: 0xFF4F46E5)
    public static let indigoLight = Color(argbHex: 0xFFEEF2FF)
    public static let indigoDark = Color(argbHex: 0xFF3730A3)

    public static let amber = Color(argbHex: 0xFFF59E0B)
    public static let amberSoft = Color(argbHex: 0xFFFEF3C7)
    public static let starYellow = Color(argbHex: 0xFFFDE047)

    // Celestial & Constellation Palette
    public static let navy = Color(argbHex: 0xFF0F172A)
    public static let purple = Color(argbHex: 0xFF7C3AED)
    public static let blue = Color(argbHex: 0xFF2563EB)

    // Positive (Good Behavior)
    public static let goodGreen = Color(argbHex: 0xFF10B981)
    public static let goodGreenDark = Color(argbHex: 0xFF047857)
    public static let goodGreenSurface = Color(argbHex: 0xFFECFDF5)

    // Negative (Unwanted Behavior)
    public static let unwantedRed = Color(argbHex: 0xFFEF4444)
    public static let unwantedRedDark = Color(argbHex: 0xFFB91C1C)
    public static let unwantedRedSurface = Color(argbHex: 0xFFFEF2F2)

    // Adaptive Neutrals
    public static func background(_ scheme: ColorScheme) -> Color {
        scheme == .dark ? Color(argbHex: 0xFF0F172A) : Color(argbHex: 0xFFF8FAFC)
    }

    public static func surface(_ scheme: ColorScheme) -> Color {
        scheme == .dark ? Color(argbHex: 0xFF1E293B) : Color(argbHex: 0xFFFFFFFF)
    }

    public static func surfaceVariant(_ scheme: ColorScheme) -> Color {
        scheme == .dark ? Color(argbHex: 0xFF334155) : Color(argbHex: 0xFFF1F5F9)
    }

    public static func onSurface(_ scheme: ColorScheme) -> Color {
        scheme == .dark ? Color(argbHex: 0xFFF8FAFC) : Color(argbHex: 0xFF0F172A)
    }

    public static func onSurfaceMuted(_ scheme: ColorScheme) -> Color {
        scheme == .dark ? Color(argbHex: 0xFF94A3B8) : Color(argbHex: 0xFF64748B)
    }

    public static func primary(_ scheme: ColorScheme) -> Color {
        scheme == .dark ? Color(argbHex: 0xFF818CF8) : indigo
    }

    public static func primaryContainer(_ scheme: ColorScheme) -> Color {
        scheme == .dark ? Color(argbHex: 0xFF312E81) : indigoLight
    }
}

public extension Color {
    init(argbHex: Int64) {
        let a = Double((argbHex >> 24) & 0xFF) / 255.0
        let r = Double((argbHex >> 16) & 0xFF) / 255.0
        let g = Double((argbHex >> 8) & 0xFF) / 255.0
        let b = Double(argbHex & 0xFF) / 255.0
        self.init(.sRGB, red: r, green: g, blue: b, opacity: a)
    }

    func darkened(by factor: Double = 0.72) -> Color {
        #if canImport(UIKit)
        var r: CGFloat = 0
        var g: CGFloat = 0
        var b: CGFloat = 0
        var a: CGFloat = 1
        UIColor(self).getRed(&r, green: &g, blue: &b, alpha: &a)
        return Color(
            .sRGB,
            red: min(max(Double(r) * factor, 0), 1),
            green: min(max(Double(g) * factor, 0), 1),
            blue: min(max(Double(b) * factor, 0), 1),
            opacity: Double(a)
        )
        #else
        return self
        #endif
    }
}
