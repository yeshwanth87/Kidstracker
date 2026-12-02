import SwiftUI

struct AddEntrySheet: View {
    @Environment(\.dismiss) private var dismiss
    @Environment(\.colorScheme) private var colorScheme

    let childName: String
    let presets: [BehaviorPreset]
    let editingEntry: BehaviorEntry?
    let onSave: (_ title: String, _ signedPoints: Int, _ notes: String, _ timestamp: Int64) -> Void

    @State private var isPositive: Bool
    @State private var title: String
    @State private var pointsText: String
    @State private var notes: String
    @State private var selectedDate: Date

    private let pointQuickValues = [5, 10, 15, 20, 25]

    init(
        childName: String,
        initialIsPositive: Bool,
        presets: [BehaviorPreset],
        editingEntry: BehaviorEntry? = nil,
        onSave: @escaping (_ title: String, _ signedPoints: Int, _ notes: String, _ timestamp: Int64) -> Void
    ) {
        self.childName = childName
        self.presets = presets
        self.editingEntry = editingEntry
        self.onSave = onSave
        _isPositive = State(initialValue: editingEntry?.isPositive ?? initialIsPositive)
        _title = State(initialValue: editingEntry?.title ?? "")
        _pointsText = State(initialValue: editingEntry.map { String(abs($0.points)) } ?? "10")
        _notes = State(initialValue: editingEntry?.notes ?? "")
        let initialDate = editingEntry.map { Date(timeIntervalSince1970: TimeInterval($0.timestamp) / 1000.0) } ?? Date()
        _selectedDate = State(initialValue: initialDate)
    }

    private var matchingPresets: [BehaviorPreset] {
        presets.filter { $0.isPositive == isPositive }
    }

    private var parsedPoints: Int {
        min(max(Int(pointsText) ?? 0, 0), 1000)
    }

    private var isValid: Bool {
        !title.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty && parsedPoints > 0
    }

    private var accentColor: Color {
        isPositive ? KudozColors.goodGreen : KudozColors.unwantedRed
    }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 18) {
                    // Stars vs Zaps Toggle
                    HStack(spacing: 6) {
                        behaviorTabButton(label: "Earn Stars (+)", systemImage: "star.fill", selected: isPositive, color: KudozColors.goodGreen) {
                            isPositive = true
                        }
                        behaviorTabButton(label: "Log Zap (-)", systemImage: "bolt.fill", selected: !isPositive, color: KudozColors.unwantedRed) {
                            isPositive = false
                        }
                    }
                    .padding(4)
                    .background(KudozColors.surfaceVariant(colorScheme), in: RoundedRectangle(cornerRadius: 16, style: .continuous))

                    // Quick Presets
                    if !matchingPresets.isEmpty {
                        VStack(alignment: .leading, spacing: 8) {
                            Text(isPositive ? "Quick Star Missions" : "Common Zaps to Avoid")
                                .font(.system(size: 13, weight: .semibold))
                                .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))

                            FlowWrapLayout(spacing: 8) {
                                ForEach(matchingPresets) { preset in
                                    let ptsAbs = abs(preset.defaultPoints)
                                    let unit = preset.isPositive ? "+\(ptsAbs) ⭐" : "-\(ptsAbs) ⚡"
                                    Button {
                                        title = preset.title
                                        pointsText = String(ptsAbs)
                                    } label: {
                                        Text("\(preset.emoji) \(preset.title) (\(unit))")
                                            .font(.system(size: 13, weight: .medium))
                                            .foregroundStyle(KudozColors.onSurface(colorScheme))
                                            .padding(.horizontal, 12)
                                            .padding(.vertical, 8)
                                            .background(
                                                KudozColors.surfaceVariant(colorScheme),
                                                in: RoundedRectangle(cornerRadius: 12, style: .continuous)
                                            )
                                    }
                                    .buttonStyle(.plain)
                                }
                            }
                        }
                    }

                    // Title Input
                    VStack(alignment: .leading, spacing: 6) {
                        Text(isPositive ? "What earned Stars today?" : "What caused a Zap?")
                            .font(.system(size: 13, weight: .semibold))
                            .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                        TextField(
                            isPositive ? "e.g., Finished homework early" : "e.g., Refused to put away toys",
                            text: $title
                        )
                        .textFieldStyle(.plain)
                        .padding(12)
                        .background(
                            RoundedRectangle(cornerRadius: 14, style: .continuous)
                                .stroke(KudozColors.onSurfaceMuted(colorScheme).opacity(0.35), lineWidth: 1)
                        )
                    }

                    // Points Quick Chips + Custom Field
                    VStack(alignment: .leading, spacing: 8) {
                        Text(isPositive ? "Stars to Award ⭐" : "Zaps to Deduct ⚡")
                            .font(.system(size: 13, weight: .semibold))
                            .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))

                        HStack(spacing: 8) {
                            ForEach(pointQuickValues, id: \.self) { value in
                                let selected = pointsText == String(value)
                                Button {
                                    pointsText = String(value)
                                } label: {
                                    Text("\(isPositive ? "+" : "-")\(value)")
                                        .font(.system(size: 14, weight: .bold))
                                        .foregroundStyle(selected ? accentColor : KudozColors.onSurface(colorScheme))
                                        .frame(maxWidth: .infinity)
                                        .padding(.vertical, 8)
                                        .background(
                                            selected
                                                ? (isPositive ? KudozColors.goodGreenSurface : KudozColors.unwantedRedSurface)
                                                : KudozColors.surfaceVariant(colorScheme),
                                            in: RoundedRectangle(cornerRadius: 10, style: .continuous)
                                        )
                                        .overlay(
                                            RoundedRectangle(cornerRadius: 10, style: .continuous)
                                                .stroke(selected ? accentColor : .clear, lineWidth: 1.5)
                                        )
                                }
                                .buttonStyle(.plain)
                            }
                        }

                        HStack(spacing: 6) {
                            Text(isPositive ? "+" : "-")
                                .font(.system(size: 16, weight: .bold))
                                .foregroundStyle(accentColor)
                            TextField(isPositive ? "Custom Stars" : "Custom Zaps", text: $pointsText)
                                .keyboardType(.numberPad)
                                .onChange(of: pointsText) { _, newValue in
                                    let filtered = String(newValue.filter(\.isNumber).prefix(3))
                                    if filtered != newValue {
                                        pointsText = filtered
                                    }
                                }
                        }
                        .padding(12)
                        .background(
                            RoundedRectangle(cornerRadius: 14, style: .continuous)
                                .stroke(KudozColors.onSurfaceMuted(colorScheme).opacity(0.35), lineWidth: 1)
                        )
                    }

                    // Notes Field
                    VStack(alignment: .leading, spacing: 6) {
                        Text("Notes / Context")
                            .font(.system(size: 13, weight: .semibold))
                            .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                        TextField(
                            isPositive
                                ? "e.g., Did it on the first ask with a great attitude!"
                                : "e.g., Needed 3 reminders, talked about doing better tomorrow.",
                            text: $notes,
                            axis: .vertical
                        )
                        .lineLimit(2...4)
                        .padding(12)
                        .background(
                            RoundedRectangle(cornerRadius: 14, style: .continuous)
                                .stroke(KudozColors.onSurfaceMuted(colorScheme).opacity(0.35), lineWidth: 1)
                        )
                    }

                    // Date Picker
                    HStack {
                        Text("Entry Date")
                            .font(.system(size: 14, weight: .semibold))
                            .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                        Spacer()
                        DatePicker(
                            "Entry Date",
                            selection: $selectedDate,
                            displayedComponents: [.date]
                        )
                        .labelsHidden()
                    }

                    // Save Button
                    Button {
                        guard isValid else { return }
                        let signedPoints = isPositive ? parsedPoints : -parsedPoints
                        let timestampMs = Int64(selectedDate.timeIntervalSince1970 * 1000)
                        onSave(
                            title.trimmingCharacters(in: .whitespacesAndNewlines),
                            signedPoints,
                            notes.trimmingCharacters(in: .whitespacesAndNewlines),
                            timestampMs
                        )
                        dismiss()
                    } label: {
                        let unit = isPositive ? "+\(parsedPoints) ⭐" : "-\(parsedPoints) ⚡"
                        Text(
                            editingEntry != nil
                                ? "Update Entry (\(unit))"
                                : (isPositive ? "Award \(unit)" : "Log Zap (\(unit))")
                        )
                        .font(.system(size: 16, weight: .bold))
                        .foregroundStyle(.white)
                        .frame(maxWidth: .infinity)
                        .frame(height: 52)
                        .background(isValid ? accentColor : accentColor.opacity(0.45), in: RoundedRectangle(cornerRadius: 16, style: .continuous))
                    }
                    .disabled(!isValid)
                }
                .padding(20)
            }
            .navigationTitle(editingEntry != nil ? "Edit Entry for \(childName)" : "Log Behavior for \(childName)")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") { dismiss() }
                }
            }
        }
    }

    private func behaviorTabButton(
        label: String,
        systemImage: String,
        selected: Bool,
        color: Color,
        action: @escaping () -> Void
    ) -> some View {
        Button(action: action) {
            HStack(spacing: 6) {
                Image(systemName: systemImage)
                    .font(.system(size: 14, weight: .semibold))
                Text(label)
                    .font(.system(size: 14, weight: .bold))
            }
            .foregroundStyle(selected ? .white : KudozColors.onSurfaceMuted(colorScheme))
            .frame(maxWidth: .infinity)
            .padding(.vertical, 10)
            .background(selected ? color : .clear, in: RoundedRectangle(cornerRadius: 12, style: .continuous))
        }
        .buttonStyle(.plain)
    }
}

struct FlowWrapLayout: Layout {
    var spacing: CGFloat = 8

    func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) -> CGSize {
        let maxWidth = proposal.width ?? .infinity
        var currentX: CGFloat = 0
        var currentY: CGFloat = 0
        var lineHeight: CGFloat = 0

        for subview in subviews {
            let size = subview.sizeThatFits(.unspecified)
            if currentX + size.width > maxWidth && currentX > 0 {
                currentX = 0
                currentY += lineHeight + spacing
                lineHeight = 0
            }
            currentX += size.width + spacing
            lineHeight = max(lineHeight, size.height)
        }
        return CGSize(width: proposal.width ?? currentX, height: currentY + lineHeight)
    }

    func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) {
        var currentX = bounds.minX
        var currentY = bounds.minY
        var lineHeight: CGFloat = 0

        for subview in subviews {
            let size = subview.sizeThatFits(.unspecified)
            if currentX + size.width > bounds.maxX && currentX > bounds.minX {
                currentX = bounds.minX
                currentY += lineHeight + spacing
                lineHeight = 0
            }
            subview.place(at: CGPoint(x: currentX, y: currentY), proposal: ProposedViewSize(size))
            currentX += size.width + spacing
            lineHeight = max(lineHeight, size.height)
        }
    }
}
