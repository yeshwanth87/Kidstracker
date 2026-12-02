import SwiftUI

struct BehaviorEntryCard: View {
    @Environment(\.colorScheme) private var colorScheme
    let entry: BehaviorEntry
    var onEdit: ((BehaviorEntry) -> Void)?
    var onDelete: ((BehaviorEntry) -> Void)?

    private var isGood: Bool { entry.isPositive }
    private var accent: Color { isGood ? KudozColors.goodGreen : KudozColors.unwantedRed }
    private var softBg: Color {
        if colorScheme == .dark {
            return accent.opacity(0.18)
        }
        return isGood ? KudozColors.goodGreenSurface : KudozColors.unwantedRedSurface
    }

    private var dateTimeLabel: String {
        let date = Date(timeIntervalSince1970: TimeInterval(entry.timestamp) / 1000.0)
        return Self.dateTimeFormatter.string(from: date)
    }

    private static let dateTimeFormatter: DateFormatter = {
        let f = DateFormatter()
        f.locale = .current
        f.dateFormat = "MMM d • h:mm a"
        return f
    }()

    var body: some View {
        VStack(alignment: .leading, spacing: 10) {
            HStack(spacing: 12) {
                ZStack {
                    Circle()
                        .fill(softBg)
                        .frame(width: 40, height: 40)
                    Image(systemName: isGood ? "star.fill" : "bolt.fill")
                        .font(.system(size: 18, weight: .semibold))
                        .foregroundStyle(accent)
                }

                VStack(alignment: .leading, spacing: 2) {
                    Text(entry.title)
                        .font(.system(size: 16, weight: .semibold))
                        .foregroundStyle(KudozColors.onSurface(colorScheme))
                        .lineLimit(2)
                    Text(dateTimeLabel)
                        .font(.system(size: 12, weight: .medium))
                        .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                }
                .frame(maxWidth: .infinity, alignment: .leading)

                Text(isGood ? "+\(entry.points) ⭐" : "\(entry.points) ⚡")
                    .font(.system(size: 15, weight: .heavy))
                    .foregroundStyle(accent)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 6)
                    .background(softBg, in: RoundedRectangle(cornerRadius: 12, style: .continuous))
            }

            if !entry.notes.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty {
                HStack(alignment: .top, spacing: 8) {
                    Image(systemName: "note.text")
                        .font(.system(size: 14))
                        .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                        .padding(.top, 2)
                    Text(entry.notes)
                        .font(.system(size: 14))
                        .foregroundStyle(KudozColors.onSurface(colorScheme))
                        .frame(maxWidth: .infinity, alignment: .leading)
                }
                .padding(.horizontal, 10)
                .padding(.vertical, 8)
                .background(
                    KudozColors.surfaceVariant(colorScheme).opacity(0.65),
                    in: RoundedRectangle(cornerRadius: 12, style: .continuous)
                )
            }

            if onEdit != nil || onDelete != nil {
                HStack(spacing: 12) {
                    Spacer()
                    if let onEdit {
                        Button {
                            onEdit(entry)
                        } label: {
                            Image(systemName: "pencil")
                                .font(.system(size: 15, weight: .medium))
                                .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                                .frame(width: 32, height: 32)
                        }
                        .accessibilityLabel("Edit entry")
                    }
                    if let onDelete {
                        Button(role: .destructive) {
                            onDelete(entry)
                        } label: {
                            Image(systemName: "trash")
                                .font(.system(size: 15, weight: .medium))
                                .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                                .frame(width: 32, height: 32)
                        }
                        .accessibilityLabel("Delete entry")
                    }
                }
            }
        }
        .padding(14)
        .background(
            KudozColors.surface(colorScheme),
            in: RoundedRectangle(cornerRadius: 18, style: .continuous)
        )
        .shadow(color: .black.opacity(colorScheme == .dark ? 0.2 : 0.04), radius: 4, y: 1)
    }
}
