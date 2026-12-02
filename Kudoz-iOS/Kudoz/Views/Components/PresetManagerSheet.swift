import SwiftUI

struct PresetManagerSheet: View {
    @Environment(\.dismiss) private var dismiss
    @Environment(\.colorScheme) private var colorScheme

    let presets: [BehaviorPreset]
    let onAddPreset: (_ title: String, _ signedPoints: Int, _ emoji: String) -> Void
    let onDeletePreset: (BehaviorPreset) -> Void

    @State private var title = ""
    @State private var pointsText = "10"
    @State private var isPositive = true

    private var parsedPoints: Int {
        min(max(Int(pointsText) ?? 0, 0), 1000)
    }

    private var canAdd: Bool {
        !title.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty && parsedPoints > 0
    }

    var body: some View {
        NavigationStack {
            VStack(spacing: 14) {
                HStack(spacing: 8) {
                    chipButton(title: "⭐ Star (+)", selected: isPositive, color: KudozColors.goodGreen) {
                        isPositive = true
                    }
                    chipButton(title: "⚡ Zap (-)", selected: !isPositive, color: KudozColors.unwantedRed) {
                        isPositive = false
                    }
                }
                .padding(.horizontal, 16)

                HStack(spacing: 8) {
                    TextField("Habit Name", text: $title)
                        .padding(12)
                        .background(
                            RoundedRectangle(cornerRadius: 12, style: .continuous)
                                .stroke(KudozColors.onSurfaceMuted(colorScheme).opacity(0.35), lineWidth: 1)
                        )

                    TextField(isPositive ? "⭐" : "⚡", text: $pointsText)
                        .keyboardType(.numberPad)
                        .multilineTextAlignment(.center)
                        .frame(width: 72)
                        .onChange(of: pointsText) { _, newValue in
                            let filtered = String(newValue.filter(\.isNumber).prefix(3))
                            if filtered != newValue { pointsText = filtered }
                        }
                        .padding(12)
                        .background(
                            RoundedRectangle(cornerRadius: 12, style: .continuous)
                                .stroke(KudozColors.onSurfaceMuted(colorScheme).opacity(0.35), lineWidth: 1)
                        )
                }
                .padding(.horizontal, 16)

                Button {
                    guard canAdd else { return }
                    let signed = isPositive ? parsedPoints : -parsedPoints
                    let emoji = isPositive ? "⭐" : "⚡"
                    onAddPreset(title.trimmingCharacters(in: .whitespacesAndNewlines), signed, emoji)
                    title = ""
                } label: {
                    Label("Add Quick Preset", systemImage: "plus")
                        .font(.system(size: 15, weight: .bold))
                        .foregroundStyle(.white)
                        .frame(maxWidth: .infinity)
                        .frame(height: 46)
                        .background(
                            canAdd ? KudozColors.primary(colorScheme) : KudozColors.primary(colorScheme).opacity(0.45),
                            in: RoundedRectangle(cornerRadius: 12, style: .continuous)
                        )
                }
                .disabled(!canAdd)
                .padding(.horizontal, 16)

                Divider()

                List {
                    ForEach(presets) { preset in
                        HStack(spacing: 10) {
                            Text("\(preset.emoji) \(preset.title)")
                                .font(.system(size: 15))
                                .foregroundStyle(KudozColors.onSurface(colorScheme))
                            Spacer()
                            Text(preset.defaultPoints >= 0 ? "+\(preset.defaultPoints) ⭐" : "\(preset.defaultPoints) ⚡")
                                .font(.system(size: 14, weight: .bold))
                                .foregroundStyle(preset.isPositive ? KudozColors.goodGreen : KudozColors.unwantedRed)
                            Button(role: .destructive) {
                                onDeletePreset(preset)
                            } label: {
                                Image(systemName: "trash")
                                    .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                            }
                            .buttonStyle(.plain)
                        }
                    }
                }
                .listStyle(.plain)
            }
            .padding(.top, 12)
            .navigationTitle("Manage Star & Zap Presets")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) {
                    Button("Done") { dismiss() }
                }
            }
        }
    }

    private func chipButton(title: String, selected: Bool, color: Color, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(title)
                .font(.system(size: 14, weight: .semibold))
                .foregroundStyle(selected ? .white : KudozColors.onSurface(colorScheme))
                .frame(maxWidth: .infinity)
                .padding(.vertical, 8)
                .background(
                    selected ? color : KudozColors.surfaceVariant(colorScheme),
                    in: RoundedRectangle(cornerRadius: 12, style: .continuous)
                )
        }
        .buttonStyle(.plain)
    }
}
