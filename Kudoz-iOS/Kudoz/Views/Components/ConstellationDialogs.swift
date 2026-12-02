import SwiftUI

struct MilestoneUnlockedSheet: View {
    @Environment(\.dismiss) private var dismiss
    @Environment(\.colorScheme) private var colorScheme
    @State private var pulse = false

    let constellation: Constellation
    let currentScore: Int

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 16) {
                    // Header Tag
                    HStack(spacing: 6) {
                        Image(systemName: "sparkles")
                            .font(.system(size: 13, weight: .bold))
                        Text("NEW CONSTELLATION UNLOCKED!")
                            .font(.system(size: 12, weight: .bold))
                    }
                    .foregroundStyle(KudozColors.amber)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 6)
                    .background(KudozColors.amber.opacity(0.2), in: RoundedRectangle(cornerRadius: 12, style: .continuous))
                    .overlay(
                        RoundedRectangle(cornerRadius: 12, style: .continuous)
                            .stroke(KudozColors.amber, lineWidth: 1)
                    )

                    // Pulsing Badge
                    ZStack {
                        Circle()
                            .fill(
                                RadialGradient(
                                    colors: [KudozColors.amber, KudozColors.purple, .clear],
                                    center: .center,
                                    startRadius: 8,
                                    endRadius: 52
                                )
                            )
                            .frame(width: 100, height: 100)
                        Circle()
                            .fill(KudozColors.navy)
                            .frame(width: 86, height: 86)
                        Text(constellation.emoji)
                            .font(.system(size: 44))
                    }
                    .scaleEffect(pulse ? 1.07 : 0.92)
                    .animation(.easeInOut(duration: 1.2).repeatForever(autoreverses: true), value: pulse)
                    .onAppear { pulse = true }

                    VStack(spacing: 4) {
                        Text(constellation.name)
                            .font(.system(size: 26, weight: .heavy))
                            .foregroundStyle(.white)
                        Text("\(constellation.englishTitle) • Month \(constellation.month)")
                            .font(.system(size: 16, weight: .semibold))
                            .foregroundStyle(KudozColors.amber)
                        Text("Alpha Star: \(constellation.alphaStar) (Required: \(constellation.requiredStars) ⭐ • You have: \(currentScore) ⭐)")
                            .font(.system(size: 12))
                            .foregroundStyle(.white.opacity(0.75))
                            .multilineTextAlignment(.center)
                    }

                    // Space Briefing Card
                    VStack(alignment: .leading, spacing: 6) {
                        HStack(spacing: 8) {
                            Text("🔭")
                                .font(.system(size: 18))
                            Text("Space Briefing")
                                .font(.system(size: 15, weight: .bold))
                                .foregroundStyle(KudozColors.onSurface(colorScheme))
                        }
                        Text(constellation.astronomyBriefing)
                            .font(.system(size: 14))
                            .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(14)
                    .background(KudozColors.surface(colorScheme).opacity(0.92), in: RoundedRectangle(cornerRadius: 16, style: .continuous))

                    // Cosmic Life Lesson Card
                    VStack(alignment: .leading, spacing: 6) {
                        HStack(spacing: 8) {
                            Text("💡")
                                .font(.system(size: 18))
                            Text("Cosmic Life Lesson")
                                .font(.system(size: 15, weight: .bold))
                                .foregroundStyle(KudozColors.purple)
                        }
                        Text(constellation.lifeLesson)
                            .font(.system(size: 14))
                            .foregroundStyle(KudozColors.onSurface(colorScheme))
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(14)
                    .background(KudozColors.surface(colorScheme), in: RoundedRectangle(cornerRadius: 16, style: .continuous))
                    .overlay(
                        RoundedRectangle(cornerRadius: 16, style: .continuous)
                            .stroke(KudozColors.purple.opacity(0.45), lineWidth: 1)
                    )

                    Button {
                        dismiss()
                    } label: {
                        Text("Keep Shining! ⭐")
                            .font(.system(size: 16, weight: .bold))
                            .foregroundStyle(.black)
                            .frame(maxWidth: .infinity)
                            .frame(height: 50)
                            .background(KudozColors.amber, in: RoundedRectangle(cornerRadius: 14, style: .continuous))
                    }
                    .padding(.top, 4)
                }
                .padding(24)
            }
            .background(
                LinearGradient(
                    colors: [KudozColors.navy, KudozColors.navy.opacity(0.92), KudozColors.background(colorScheme)],
                    startPoint: .top,
                    endPoint: .bottom
                )
                .ignoresSafeArea()
            )
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) {
                    Button {
                        dismiss()
                    } label: {
                        Image(systemName: "xmark.circle.fill")
                            .foregroundStyle(.white.opacity(0.75))
                    }
                }
            }
        }
    }
}

struct StargazerAtlasSheet: View {
    @Environment(\.dismiss) private var dismiss
    @Environment(\.colorScheme) private var colorScheme

    let initialMonth: Int
    let currentScoreThisMonth: Int

    @State private var selectedMonth: Int
    @State private var inspectingConstellation: Constellation?

    init(initialMonth: Int, currentScoreThisMonth: Int) {
        let clamped = min(max(initialMonth, 1), 12)
        self.initialMonth = clamped
        self.currentScoreThisMonth = currentScoreThisMonth
        _selectedMonth = State(initialValue: clamped)
    }

    private var monthConstellations: [Constellation] {
        ConstellationCatalog.constellations(forMonth: selectedMonth)
    }

    private var unlockedInSelectedMonth: Int {
        guard selectedMonth == initialMonth else { return 0 }
        return monthConstellations.filter { currentScoreThisMonth >= $0.requiredStars }.count
    }

    private var selectedMonthTitle: String {
        YearMonthValue(year: 2026, month: selectedMonth).formattedMonthName()
    }

    var body: some View {
        NavigationStack {
            VStack(spacing: 14) {
                // Month Chips
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 8) {
                        ForEach(1...12, id: \.self) { monthNum in
                            let isSelected = monthNum == selectedMonth
                            let isCurrent = monthNum == initialMonth
                            let shortName = Calendar.current.shortMonthSymbols[monthNum - 1]
                            Button {
                                selectedMonth = monthNum
                            } label: {
                                Text(isCurrent ? "★ \(shortName)" : shortName)
                                    .font(.system(size: 13, weight: isSelected ? .bold : .medium))
                                    .foregroundStyle(isSelected ? .white : KudozColors.onSurface(colorScheme))
                                    .padding(.horizontal, 12)
                                    .padding(.vertical, 8)
                                    .background(
                                        isSelected ? KudozColors.purple : KudozColors.surfaceVariant(colorScheme),
                                        in: RoundedRectangle(cornerRadius: 12, style: .continuous)
                                    )
                            }
                            .buttonStyle(.plain)
                        }
                    }
                    .padding(.horizontal, 16)
                }

                // Banner
                HStack {
                    VStack(alignment: .leading, spacing: 2) {
                        Text("\(selectedMonthTitle) Sky Expedition")
                            .font(.system(size: 16, weight: .bold))
                            .foregroundStyle(KudozColors.onSurface(colorScheme))
                        Text("\(monthConstellations.count) Constellations in this month's sky")
                            .font(.system(size: 12))
                            .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                    }
                    Spacer()
                    Text(
                        selectedMonth == initialMonth
                            ? "\(unlockedInSelectedMonth) / \(monthConstellations.count) Unlocked"
                            : "Upcoming Month"
                    )
                    .font(.system(size: 12, weight: .bold))
                    .foregroundStyle(KudozColors.amber)
                    .padding(.horizontal, 10)
                    .padding(.vertical, 5)
                    .background(KudozColors.amber.opacity(0.2), in: RoundedRectangle(cornerRadius: 10, style: .continuous))
                }
                .padding(12)
                .background(
                    KudozColors.surfaceVariant(colorScheme).opacity(0.55),
                    in: RoundedRectangle(cornerRadius: 14, style: .continuous)
                )
                .padding(.horizontal, 16)

                // List
                ScrollView {
                    LazyVStack(spacing: 10) {
                        ForEach(monthConstellations) { constellation in
                            let isUnlocked = selectedMonth == initialMonth && currentScoreThisMonth >= constellation.requiredStars
                            Button {
                                inspectingConstellation = constellation
                            } label: {
                                HStack(spacing: 14) {
                                    ZStack {
                                        Circle()
                                            .fill(isUnlocked ? KudozColors.navy : KudozColors.surfaceVariant(colorScheme))
                                            .frame(width: 48, height: 48)
                                        if isUnlocked {
                                            Text(constellation.emoji)
                                                .font(.system(size: 24))
                                        } else {
                                            Image(systemName: "lock.fill")
                                                .font(.system(size: 18))
                                                .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                                        }
                                    }

                                    VStack(alignment: .leading, spacing: 3) {
                                        HStack(spacing: 6) {
                                            Text(constellation.name)
                                                .font(.system(size: 16, weight: .bold))
                                                .foregroundStyle(isUnlocked ? KudozColors.onSurface(colorScheme) : KudozColors.onSurfaceMuted(colorScheme))
                                            Text("(\(constellation.englishTitle))")
                                                .font(.system(size: 12))
                                                .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                                                .lineLimit(1)
                                        }
                                        Text("Alpha Star: \(constellation.alphaStar)")
                                            .font(.system(size: 12))
                                            .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                                        Text(
                                            isUnlocked
                                                ? "✅ Discovered at \(constellation.requiredStars) ⭐ • Tap for briefing"
                                                : "🔒 Requires \(constellation.requiredStars) ⭐ in \(selectedMonthTitle)"
                                        )
                                        .font(.system(size: 12, weight: .semibold))
                                        .foregroundStyle(isUnlocked ? KudozColors.amber : KudozColors.onSurfaceMuted(colorScheme))
                                    }
                                    .frame(maxWidth: .infinity, alignment: .leading)
                                }
                                .padding(14)
                                .background(
                                    isUnlocked
                                        ? KudozColors.surface(colorScheme)
                                        : KudozColors.surfaceVariant(colorScheme).opacity(0.35),
                                    in: RoundedRectangle(cornerRadius: 16, style: .continuous)
                                )
                                .overlay(
                                    RoundedRectangle(cornerRadius: 16, style: .continuous)
                                        .stroke(
                                            isUnlocked ? KudozColors.amber : KudozColors.onSurfaceMuted(colorScheme).opacity(0.25),
                                            lineWidth: isUnlocked ? 1.5 : 1
                                        )
                                )
                            }
                            .buttonStyle(.plain)
                        }
                    }
                    .padding(.horizontal, 16)
                    .padding(.bottom, 20)
                }
            }
            .padding(.top, 8)
            .background(KudozColors.background(colorScheme).ignoresSafeArea())
            .navigationTitle("🔭 88 Stargazer Atlas")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) {
                    Button("Done") { dismiss() }
                }
            }
            .sheet(item: $inspectingConstellation) { constellation in
                MilestoneUnlockedSheet(constellation: constellation, currentScore: currentScoreThisMonth)
            }
        }
    }
}
