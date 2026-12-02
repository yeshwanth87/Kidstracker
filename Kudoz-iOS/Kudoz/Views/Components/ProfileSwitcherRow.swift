import SwiftUI

struct ProfileSwitcherRow: View {
    @Environment(\.colorScheme) private var colorScheme
    let profiles: [KidProfile]
    let selectedProfileId: Int64?
    let profileScores: [Int64: Int]
    let onSelect: (Int64) -> Unit
    var onAddProfile: (() -> Void)?

    var body: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 10) {
                ForEach(profiles) { profile in
                    let isSelected = profile.id == selectedProfileId
                    let accent = Color(argbHex: profile.accentColorHex)
                    let score = profileScores[profile.id] ?? 0
                    let scoreLabel = score >= 0 ? "+\(score)" : "\(score)"

                    Button {
                        onSelect(profile.id)
                    } label: {
                        HStack(spacing: 8) {
                            ZStack {
                                Circle()
                                    .fill(accent.opacity(0.2))
                                    .frame(width: 34, height: 34)
                                Text(profile.avatarEmoji)
                                    .font(.system(size: 18))
                            }
                            VStack(alignment: .leading, spacing: 1) {
                                Text(profile.name)
                                    .font(.system(size: 14, weight: .bold))
                                    .foregroundStyle(KudozColors.onSurface(colorScheme))
                                Text("\(scoreLabel) ⭐")
                                    .font(.system(size: 12, weight: .semibold))
                                    .foregroundStyle(score >= 0 ? KudozColors.goodGreen : KudozColors.unwantedRed)
                            }
                        }
                        .padding(.horizontal, 12)
                        .padding(.vertical, 8)
                        .background(
                            isSelected ? accent.opacity(0.14) : KudozColors.surface(colorScheme),
                            in: RoundedRectangle(cornerRadius: 18, style: .continuous)
                        )
                        .overlay(
                            RoundedRectangle(cornerRadius: 18, style: .continuous)
                                .stroke(isSelected ? accent : .clear, lineWidth: 2)
                        )
                        .shadow(color: .black.opacity(isSelected || colorScheme == .dark ? 0 : 0.04), radius: 3, y: 1)
                    }
                    .buttonStyle(.plain)
                }

                if let onAddProfile {
                    Button(action: onAddProfile) {
                        HStack(spacing: 4) {
                            Image(systemName: "plus")
                                .font(.system(size: 14, weight: .semibold))
                            Text("Add Kid")
                                .font(.system(size: 14, weight: .semibold))
                        }
                        .foregroundStyle(KudozColors.onSurface(colorScheme))
                        .padding(.horizontal, 14)
                        .padding(.vertical, 14)
                        .background(
                            KudozColors.surfaceVariant(colorScheme).opacity(0.75),
                            in: RoundedRectangle(cornerRadius: 18, style: .continuous)
                        )
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(.horizontal, 16)
            .padding(.vertical, 4)
        }
    }
}
