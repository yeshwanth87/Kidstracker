import SwiftUI

struct MonthlyReportView: View {
    @Environment(\.colorScheme) private var colorScheme

    @ObservedObject var viewModel: KudozViewModel
    let onEditEntry: (BehaviorEntry) -> Void
    let onDeleteEntry: (BehaviorEntry) -> Void

    @State private var showAtlas = false
    @State private var inspectingConstellation: Constellation?
    @State private var shareItem: ActivityShareItem?

    var body: some View {
        Group {
            if viewModel.profiles.isEmpty || viewModel.reportMonthSummary == nil {
                Text("Create a child profile first to view their Monthly Mission Report.")
                    .font(.system(size: 15))
                    .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                    .multilineTextAlignment(.center)
                    .padding(24)
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
            } else if let summary = viewModel.reportMonthSummary {
                let isCurrentMonth = viewModel.reportMonth == YearMonthValue.now()
                let monthTitle = summary.yearMonth.formattedMonthYear()

                ScrollView {
                    LazyVStack(spacing: 14) {
                        ProfileSwitcherRow(
                            profiles: viewModel.profiles,
                            selectedProfileId: viewModel.selectedProfile?.id,
                            profileScores: viewModel.profileNetScoresThisMonth,
                            onSelect: viewModel.selectProfile
                        )

                        // Month Navigator Bar
                        HStack {
                            Button(action: viewModel.previousReportMonth) {
                                Image(systemName: "chevron.left")
                                    .font(.system(size: 18, weight: .semibold))
                                    .frame(width: 40, height: 40)
                            }
                            .accessibilityLabel("Previous month")

                            Spacer()

                            VStack(spacing: 2) {
                                Text(monthTitle)
                                    .font(.system(size: 18, weight: .bold))
                                    .foregroundStyle(KudozColors.onSurface(colorScheme))
                                Text(isCurrentMonth ? "🚀 Monthly Mission Report" : "📦 Archived Mission Report")
                                    .font(.system(size: 12, weight: .medium))
                                    .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                            }

                            Spacer()

                            Button(action: viewModel.nextReportMonth) {
                                Image(systemName: "chevron.right")
                                    .font(.system(size: 18, weight: .semibold))
                                    .frame(width: 40, height: 40)
                            }
                            .disabled(isCurrentMonth)
                            .accessibilityLabel("Next month")
                        }
                        .padding(.horizontal, 10)
                        .padding(.vertical, 6)
                        .background(KudozColors.surface(colorScheme), in: RoundedRectangle(cornerRadius: 18, style: .continuous))
                        .padding(.horizontal, 16)

                        // Cumulative Final Output Card
                        cumulativeFinalScoreCard(summary: summary) {
                            shareItem = ActivityShareItem(
                                items: [summary.formatShareableReport()],
                                subject: "Kudoz Monthly Mission Report - \(summary.profile.name) (\(monthTitle))"
                            )
                        }
                        .padding(.horizontal, 16)

                        // 88 Constellations Cosmic Voyage Card
                        constellationVoyageCard(summary: summary)
                            .padding(.horizontal, 16)

                        // Positivity Breakdown
                        positivityBreakdownCard(summary: summary)
                            .padding(.horizontal, 16)

                        // Top Star Habits
                        if !summary.topGoodHabits.isEmpty {
                            habitInsightsCard(
                                title: "Top Star Habits ⭐",
                                subtitle: "Strengths to celebrate this month",
                                stats: summary.topGoodHabits,
                                isPositive: true
                            )
                            .padding(.horizontal, 16)
                        }

                        // Zaps to Dodge
                        if !summary.topUnwantedHabits.isEmpty {
                            habitInsightsCard(
                                title: "Zaps to Dodge ⚡",
                                subtitle: "Focus areas to power up next month",
                                stats: summary.topUnwantedHabits,
                                isPositive: false
                            )
                            .padding(.horizontal, 16)
                        }

                        // Full Monthly Log Header
                        HStack {
                            Text("Mission Log & Notes")
                                .font(.system(size: 18, weight: .bold))
                                .foregroundStyle(KudozColors.onSurface(colorScheme))
                            Spacer()
                            Text("\(summary.entries.count) entries")
                                .font(.system(size: 13, weight: .semibold))
                                .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                        }
                        .padding(.horizontal, 16)
                        .padding(.top, 4)

                        if summary.entries.isEmpty {
                            Text("No Stars or Zaps were recorded for \(summary.profile.name) in \(monthTitle).")
                                .font(.system(size: 14))
                                .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                                .multilineTextAlignment(.center)
                                .frame(maxWidth: .infinity)
                                .padding(24)
                                .background(
                                    KudozColors.surfaceVariant(colorScheme).opacity(0.5),
                                    in: RoundedRectangle(cornerRadius: 18, style: .continuous)
                                )
                                .padding(.horizontal, 16)
                        } else {
                            ForEach(summary.entries) { entry in
                                BehaviorEntryCard(
                                    entry: entry,
                                    onEdit: onEditEntry,
                                    onDelete: onDeleteEntry
                                )
                                .padding(.horizontal, 16)
                            }
                        }
                    }
                    .padding(.vertical, 8)
                    .padding(.bottom, 24)
                }
            }
        }
        .background(KudozColors.background(colorScheme).ignoresSafeArea())
        .sheet(isPresented: $showAtlas) {
            StargazerAtlasSheet(
                initialMonth: viewModel.reportMonthSummary?.yearMonth.month ?? YearMonthValue.now().month,
                currentScoreThisMonth: viewModel.reportMonthSummary?.netScore ?? 0
            )
        }
        .sheet(item: $inspectingConstellation) { constellation in
            MilestoneUnlockedSheet(
                constellation: constellation,
                currentScore: viewModel.reportMonthSummary?.netScore ?? 0
            )
        }
        .sheet(item: $shareItem) { item in
            ShareSheet(items: item.items, subject: item.subject)
        }
    }

    private func cumulativeFinalScoreCard(summary: MonthlySummary, onShareClick: @escaping () -> Void) -> some View {
        let accent = Color(argbHex: summary.profile.accentColorHex)
        let scoreText = summary.netScore >= 0 ? "+\(summary.netScore)" : "\(summary.netScore)"
        let statusBg = summary.goalReached ? KudozColors.amberSoft : KudozColors.surfaceVariant(colorScheme)
        let statusTextColor = summary.goalReached ? Color(argbHex: 0xFF92400E) : KudozColors.onSurfaceMuted(colorScheme)

        return VStack(spacing: 10) {
            ZStack {
                Circle()
                    .fill(accent.opacity(0.16))
                    .frame(width: 64, height: 64)
                Text(summary.rank.emoji)
                    .font(.system(size: 34))
            }

            Text("\(summary.profile.avatarEmoji) \(summary.profile.name) • \(summary.rank.title)")
                .font(.system(size: 18, weight: .bold))
                .foregroundStyle(KudozColors.onSurface(colorScheme))
                .multilineTextAlignment(.center)

            Text("\(scoreText) ⭐")
                .font(.system(size: 36, weight: .heavy))
                .foregroundStyle(summary.netScore >= 0 ? KudozColors.goodGreen : KudozColors.unwantedRed)

            Text(summary.rank.message)
                .font(.system(size: 14))
                .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                .multilineTextAlignment(.center)

            HStack(spacing: 8) {
                Image(systemName: "trophy.fill")
                    .font(.system(size: 15))
                    .foregroundStyle(summary.goalReached ? KudozColors.amber : statusTextColor)
                Text(rewardBannerText(summary: summary))
                    .font(.system(size: 13, weight: .semibold))
                    .foregroundStyle(statusTextColor)
                    .multilineTextAlignment(.center)
            }
            .frame(maxWidth: .infinity)
            .padding(.horizontal, 14)
            .padding(.vertical, 10)
            .background(statusBg, in: RoundedRectangle(cornerRadius: 14, style: .continuous))

            Button(action: onShareClick) {
                Label("Share Monthly Mission Report", systemImage: "square.and.arrow.up")
                    .font(.system(size: 15, weight: .bold))
                    .foregroundStyle(.white)
                    .frame(maxWidth: .infinity)
                    .frame(height: 46)
                    .background(KudozColors.primary(colorScheme), in: RoundedRectangle(cornerRadius: 14, style: .continuous))
            }
            .padding(.top, 2)
        }
        .padding(20)
        .background(KudozColors.surface(colorScheme), in: RoundedRectangle(cornerRadius: 24, style: .continuous))
        .shadow(color: .black.opacity(colorScheme == .dark ? 0.2 : 0.04), radius: 5, y: 2)
    }

    private func rewardBannerText(summary: MonthlySummary) -> String {
        let hasReward = !summary.profile.rewardTitle.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty
        if summary.goalReached && hasReward {
            return "Mission Complete! Reward: \(summary.profile.rewardTitle)"
        } else if summary.goalReached {
            return "Monthly Mission Goal of \(summary.profile.monthlyGoal) ⭐ Reached!"
        } else if hasReward {
            return "\(summary.pointsRemainingToGoal) ⭐ away from \(summary.profile.rewardTitle)"
        } else {
            return "\(summary.pointsRemainingToGoal) ⭐ away from Mission Goal (\(summary.profile.monthlyGoal) ⭐)"
        }
    }

    private func constellationVoyageCard(summary: MonthlySummary) -> some View {
        let constellations = summary.monthlyConstellations
        let unlocked = summary.unlockedConstellations
        let monthTitle = summary.yearMonth.formattedMonthName()

        return VStack(alignment: .leading, spacing: 14) {
            HStack {
                HStack(spacing: 8) {
                    Text("🌌")
                        .font(.system(size: 24))
                    VStack(alignment: .leading, spacing: 2) {
                        Text("\(monthTitle) Constellation Voyage")
                            .font(.system(size: 16, weight: .bold))
                            .foregroundStyle(KudozColors.onSurface(colorScheme))
                        Text("\(unlocked.count) of \(constellations.count) Discovered this Month")
                            .font(.system(size: 12))
                            .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                    }
                }
                Spacer()
                Button {
                    showAtlas = true
                } label: {
                    Text("🔭 88 Atlas")
                        .font(.system(size: 12, weight: .bold))
                        .foregroundStyle(KudozColors.purple)
                        .padding(.horizontal, 10)
                        .padding(.vertical, 6)
                        .background(KudozColors.purple.opacity(0.12), in: RoundedRectangle(cornerRadius: 12, style: .continuous))
                        .overlay(
                            RoundedRectangle(cornerRadius: 12, style: .continuous)
                                .stroke(KudozColors.purple.opacity(0.3), lineWidth: 1)
                        )
                }
                .buttonStyle(.plain)
            }

            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 10) {
                    ForEach(constellations) { constell in
                        let isUnlocked = summary.netScore >= constell.requiredStars
                        Button {
                            inspectingConstellation = constell
                        } label: {
                            VStack(spacing: 6) {
                                ZStack {
                                    Circle()
                                        .fill(
                                            isUnlocked
                                                ? KudozColors.amber.opacity(0.25)
                                                : KudozColors.surfaceVariant(colorScheme)
                                        )
                                        .frame(width: 42, height: 42)
                                    if isUnlocked {
                                        Text(constell.emoji)
                                            .font(.system(size: 22))
                                    } else {
                                        Image(systemName: "lock.fill")
                                            .font(.system(size: 16))
                                            .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                                    }
                                }
                                Text(constell.name)
                                    .font(.system(size: 13, weight: .bold))
                                    .foregroundStyle(isUnlocked ? .white : KudozColors.onSurface(colorScheme))
                                    .lineLimit(1)
                                Text(isUnlocked ? "★ \(constell.requiredStars) ⭐" : "🔒 \(constell.requiredStars) ⭐")
                                    .font(.system(size: 11, weight: .semibold))
                                    .foregroundStyle(isUnlocked ? KudozColors.amber : KudozColors.onSurfaceMuted(colorScheme))
                            }
                            .frame(width: 130)
                            .padding(12)
                            .background(
                                isUnlocked ? KudozColors.navy : KudozColors.surfaceVariant(colorScheme).opacity(0.45),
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
            }
        }
        .padding(18)
        .background(KudozColors.surface(colorScheme), in: RoundedRectangle(cornerRadius: 22, style: .continuous))
        .shadow(color: .black.opacity(colorScheme == .dark ? 0.2 : 0.04), radius: 4, y: 2)
    }

    private func positivityBreakdownCard(summary: MonthlySummary) -> some View {
        let goodWeight = min(max(Double(summary.positivityRatio), 0.05), 0.95)
        let hasBoth = summary.totalGoodPoints > 0 && summary.totalUnwantedPoints < 0

        return VStack(alignment: .leading, spacing: 12) {
            Text("Stars vs. Zaps Breakdown")
                .font(.system(size: 16, weight: .semibold))
                .foregroundStyle(KudozColors.onSurface(colorScheme))

            GeometryReader { geo in
                HStack(spacing: 0) {
                    if summary.totalGoodPoints == 0 && summary.totalUnwantedPoints == 0 {
                        Rectangle().fill(KudozColors.surfaceVariant(colorScheme))
                    } else if !hasBoth {
                        Rectangle().fill(summary.totalGoodPoints > 0 ? KudozColors.goodGreen : KudozColors.unwantedRed)
                    } else {
                        Rectangle()
                            .fill(KudozColors.goodGreen)
                            .frame(width: geo.size.width * goodWeight)
                        Rectangle()
                            .fill(KudozColors.unwantedRed)
                    }
                }
                .clipShape(Capsule())
            }
            .frame(height: 14)

            HStack(spacing: 10) {
                VStack(alignment: .leading, spacing: 2) {
                    Text("Stars Earned")
                        .font(.system(size: 12, weight: .medium))
                        .foregroundStyle(KudozColors.goodGreen)
                    Text("+\(summary.totalGoodPoints) ⭐")
                        .font(.system(size: 18, weight: .heavy))
                        .foregroundStyle(KudozColors.goodGreen)
                    Text("\(summary.goodCount) star wins")
                        .font(.system(size: 12))
                        .foregroundStyle(KudozColors.goodGreen.opacity(0.85))
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(12)
                .background(
                    colorScheme == .dark ? KudozColors.goodGreen.opacity(0.18) : KudozColors.goodGreenSurface,
                    in: RoundedRectangle(cornerRadius: 14, style: .continuous)
                )

                VStack(alignment: .leading, spacing: 2) {
                    Text("Zaps")
                        .font(.system(size: 12, weight: .medium))
                        .foregroundStyle(KudozColors.unwantedRed)
                    Text("\(summary.totalUnwantedPoints) ⚡")
                        .font(.system(size: 18, weight: .heavy))
                        .foregroundStyle(KudozColors.unwantedRed)
                    Text("\(summary.unwantedCount) zaps logged")
                        .font(.system(size: 12))
                        .foregroundStyle(KudozColors.unwantedRed.opacity(0.85))
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(12)
                .background(
                    colorScheme == .dark ? KudozColors.unwantedRed.opacity(0.18) : KudozColors.unwantedRedSurface,
                    in: RoundedRectangle(cornerRadius: 14, style: .continuous)
                )
            }
        }
        .padding(16)
        .background(KudozColors.surface(colorScheme), in: RoundedRectangle(cornerRadius: 20, style: .continuous))
    }

    private func habitInsightsCard(title: String, subtitle: String, stats: [HabitStat], isPositive: Bool) -> some View {
        let accent = isPositive ? KudozColors.goodGreen : KudozColors.unwantedRed
        let softBg = colorScheme == .dark
            ? accent.opacity(0.18)
            : (isPositive ? KudozColors.goodGreenSurface : KudozColors.unwantedRedSurface)

        return VStack(alignment: .leading, spacing: 10) {
            VStack(alignment: .leading, spacing: 2) {
                Text(title)
                    .font(.system(size: 16, weight: .semibold))
                    .foregroundStyle(KudozColors.onSurface(colorScheme))
                Text(subtitle)
                    .font(.system(size: 12))
                    .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
            }

            ForEach(stats) { stat in
                HStack {
                    VStack(alignment: .leading, spacing: 2) {
                        Text(stat.title)
                            .font(.system(size: 15, weight: .medium))
                            .foregroundStyle(KudozColors.onSurface(colorScheme))
                        Text("Logged \(stat.count) \(stat.count == 1 ? "time" : "times")")
                            .font(.system(size: 12))
                            .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                    }
                    Spacer()
                    Text(stat.totalPoints >= 0 ? "+\(stat.totalPoints) ⭐" : "\(stat.totalPoints) ⚡")
                        .font(.system(size: 13, weight: .bold))
                        .foregroundStyle(accent)
                        .padding(.horizontal, 10)
                        .padding(.vertical, 5)
                        .background(softBg, in: RoundedRectangle(cornerRadius: 10, style: .continuous))
                }
            }
        }
        .padding(16)
        .background(KudozColors.surface(colorScheme), in: RoundedRectangle(cornerRadius: 20, style: .continuous))
    }
}
