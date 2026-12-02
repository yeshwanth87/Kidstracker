import SwiftUI

struct ProfileEditorSheet: View {
    @Environment(\.dismiss) private var dismiss
    @Environment(\.colorScheme) private var colorScheme

    let initialProfile: KidProfile?
    let onSave: (_ name: String, _ avatar: String, _ colorHex: Int64, _ goal: Int, _ reward: String) -> Void

    @State private var name: String
    @State private var selectedAvatar: String
    @State private var selectedColor: Int64
    @State private var goalText: String
    @State private var rewardTitle: String

    init(
        initialProfile: KidProfile? = nil,
        onSave: @escaping (_ name: String, _ avatar: String, _ colorHex: Int64, _ goal: Int, _ reward: String) -> Void
    ) {
        self.initialProfile = initialProfile
        self.onSave = onSave
        _name = State(initialValue: initialProfile?.name ?? "")
        _selectedAvatar = State(initialValue: initialProfile?.avatarEmoji ?? ProfileDefaults.avatars[0])
        _selectedColor = State(initialValue: initialProfile?.accentColorHex ?? ProfileDefaults.accentColors[0])
        _goalText = State(initialValue: String(initialProfile?.monthlyGoal ?? 100))
        _rewardTitle = State(initialValue: initialProfile?.rewardTitle ?? "")
    }

    private var isEditing: Bool { initialProfile != nil }
    private var parsedGoal: Int { Int(goalText) ?? 0 }
    private var isValid: Bool {
        !name.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty && parsedGoal >= 10
    }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    HStack(spacing: 12) {
                        ZStack {
                            Circle()
                                .fill(Color(argbHex: selectedColor).opacity(0.2))
                                .frame(width: 48, height: 48)
                            Text(selectedAvatar)
                                .font(.system(size: 26))
                        }
                        Text(isEditing ? "Edit Child Profile" : "Add Child Profile")
                            .font(.system(size: 20, weight: .bold))
                            .foregroundStyle(KudozColors.onSurface(colorScheme))
                    }

                    VStack(alignment: .leading, spacing: 6) {
                        Text("Child's Name")
                            .font(.system(size: 13, weight: .semibold))
                            .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                        TextField("e.g., Maya, Leo", text: $name)
                            .padding(12)
                            .background(
                                RoundedRectangle(cornerRadius: 14, style: .continuous)
                                    .stroke(KudozColors.onSurfaceMuted(colorScheme).opacity(0.35), lineWidth: 1)
                            )
                    }

                    VStack(alignment: .leading, spacing: 8) {
                        Text("Choose Avatar")
                            .font(.system(size: 13, weight: .semibold))
                            .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))

                        FlowWrapLayout(spacing: 8) {
                            ForEach(ProfileDefaults.avatars, id: \.self) { emoji in
                                let isSelected = emoji == selectedAvatar
                                Button {
                                    selectedAvatar = emoji
                                } label: {
                                    Text(emoji)
                                        .font(.system(size: 20))
                                        .frame(width: 42, height: 42)
                                        .background(
                                            isSelected
                                                ? Color(argbHex: selectedColor).opacity(0.22)
                                                : KudozColors.surfaceVariant(colorScheme),
                                            in: Circle()
                                        )
                                        .overlay(
                                            Circle()
                                                .stroke(isSelected ? Color(argbHex: selectedColor) : .clear, lineWidth: 2)
                                        )
                                }
                                .buttonStyle(.plain)
                            }
                        }
                    }

                    VStack(alignment: .leading, spacing: 8) {
                        Text("Theme Color")
                            .font(.system(size: 13, weight: .semibold))
                            .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))

                        FlowWrapLayout(spacing: 10) {
                            ForEach(ProfileDefaults.accentColors, id: \.self) { hex in
                                let isSelected = hex == selectedColor
                                Button {
                                    selectedColor = hex
                                } label: {
                                    ZStack {
                                        Circle()
                                            .fill(Color(argbHex: hex))
                                            .frame(width: 34, height: 34)
                                        if isSelected {
                                            Image(systemName: "checkmark")
                                                .font(.system(size: 14, weight: .bold))
                                                .foregroundStyle(.white)
                                        }
                                    }
                                }
                                .buttonStyle(.plain)
                            }
                        }
                    }

                    VStack(alignment: .leading, spacing: 6) {
                        Text("Monthly Star Goal ⭐")
                            .font(.system(size: 13, weight: .semibold))
                            .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                        TextField("100", text: $goalText)
                            .keyboardType(.numberPad)
                            .onChange(of: goalText) { _, newValue in
                                let filtered = String(newValue.filter(\.isNumber).prefix(4))
                                if filtered != newValue { goalText = filtered }
                            }
                            .padding(12)
                            .background(
                                RoundedRectangle(cornerRadius: 14, style: .continuous)
                                    .stroke(KudozColors.onSurfaceMuted(colorScheme).opacity(0.35), lineWidth: 1)
                            )
                        Text("Target cumulative Stars to complete the Monthly Mission (min 10)")
                            .font(.system(size: 12))
                            .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                    }

                    VStack(alignment: .leading, spacing: 6) {
                        Text("Monthly Mission Reward (Optional)")
                            .font(.system(size: 13, weight: .semibold))
                            .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                        TextField("e.g., Family Movie Night, New Book", text: $rewardTitle)
                            .padding(12)
                            .background(
                                RoundedRectangle(cornerRadius: 14, style: .continuous)
                                    .stroke(KudozColors.onSurfaceMuted(colorScheme).opacity(0.35), lineWidth: 1)
                            )
                    }

                    Button {
                        guard isValid else { return }
                        onSave(
                            name.trimmingCharacters(in: .whitespacesAndNewlines),
                            selectedAvatar,
                            selectedColor,
                            parsedGoal,
                            rewardTitle.trimmingCharacters(in: .whitespacesAndNewlines)
                        )
                        dismiss()
                    } label: {
                        Text(isEditing ? "Save Changes" : "Create Profile")
                            .font(.system(size: 16, weight: .bold))
                            .foregroundStyle(.white)
                            .frame(maxWidth: .infinity)
                            .frame(height: 50)
                            .background(
                                isValid ? KudozColors.primary(colorScheme) : KudozColors.primary(colorScheme).opacity(0.45),
                                in: RoundedRectangle(cornerRadius: 14, style: .continuous)
                            )
                    }
                    .disabled(!isValid)
                }
                .padding(20)
            }
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") { dismiss() }
                }
            }
        }
    }
}
