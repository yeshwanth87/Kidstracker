import SwiftUI

struct HomeView: View {
    @Environment(\.colorScheme) private var colorScheme

    @ObservedObject var viewModel: KudozViewModel
    let onAddProfileClick: () -> Void
    let onLogBehaviorClick: (_ isPositive: Bool) -> Void
    let onEditEntry: (BehaviorEntry) -> Void
    let onDeleteEntry: (BehaviorEntry) -> Void

    @State private var showAtlas = false
    @State private var inspectingConstellation: Constellation?

    var body: some View {
        Group {
            if viewModel.profiles.isEmpty {
                if viewModel.isLoading {
                    ProgressView()
                        .frame(maxWidth: .infinity, maxHeight: .infinity)
                } else {
                    WelcomeEmptyStateView(onCreateFirstProfile: onAddProfileClick)
                }
            } else {
                ScrollView {
                    LazyVStack(spacing: 14) {
                        ProfileSwitcherRow(
                            profiles: viewModel.profiles,
                            selectedProfileId: viewModel.selectedProfile?.id,
                            profileScores: viewModel.profileNetScoresThisMonth,
                            onSelect: viewModel.selectProfile,
                            onAddProfile: onAddProfileClick
                        )

                        if let summary = viewModel.currentMonthSummary {
                            HeroMonthlyScoreCard(
                                summary: summary,
                                onOpenAtlas: { showAtlas = true },
                                onOpenConstellation: { inspectingConstellation = $0 }
                            )
                            .padding(.horizontal, 16)
                        }

                        if viewModel.selectedProfile != nil {
                            HStack(spacing: 12) {
                                Button {
                                    onLogBehaviorClick(true)
                                } label: {
                                    HStack(spacing: 8) {
                                        Image(systemName: "star.fill")
                                            .font(.system(size: 16, weight: .bold))
                                        Text("Add Stars")
                                            .font(.system(size: 16, weight: .bold))
                                    }
                                    .foregroundStyle(.white)
                                    .frame(maxWidth: .infinity)
                                    .frame(height: 54)
                                    .background(KudozColors.goodGreen, in: RoundedRectangle(cornerRadius: 16, style: .continuous))
                                }
                                .buttonStyle(.plain)

                                Button {
                                    onLogBehaviorClick(false)
                                } label: {
                                    HStack(spacing: 8) {
                                        Image(systemName: "bolt.fill")
                                            .font(.system(size: 16, weight: .bold))
                                        Text("Log Zap")
                                            .font(.system(size: 16, weight: .bold))
                                    }
                                    .foregroundStyle(.white)
                                    .frame(maxWidth: .infinity)
                                    .frame(height: 54)
                                    .background(KudozColors.unwantedRed, in: RoundedRectangle(cornerRadius: 16, style: .continuous))
                                }
                                .buttonStyle(.plain)
                            }
                            .padding(.horizontal, 16)
                        }

                        // Activity Section Header + Filters
                        VStack(alignment: .leading, spacing: 10) {
                            HStack {
                                Text("This Month's Mission Log")
                                    .font(.system(size: 18, weight: .bold))
                                    .foregroundStyle(KudozColors.onSurface(colorScheme))
                                Spacer()
                                Text("\(viewModel.filteredHomeEntries.count) entries")
                                    .font(.system(size: 13, weight: .semibold))
                                    .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                            }

                            HStack(spacing: 8) {
                                ForEach(EntryFilter.allCases) { filter in
                                    let selected = viewModel.homeFilter == filter
                                    Button {
                                        viewModel.setHomeFilter(filter)
                                    } label: {
                                        Text(filter.rawValue)
                                            .font(.system(size: 13, weight: selected ? .bold : .medium))
                                            .foregroundStyle(selected ? .white : KudozColors.onSurface(colorScheme))
                                            .padding(.horizontal, 12)
                                            .padding(.vertical, 7)
                                            .background(
                                                selected ? KudozColors.primary(colorScheme) : KudozColors.surfaceVariant(colorScheme),
                                                in: RoundedRectangle(cornerRadius: 12, style: .continuous)
                                            )
                                    }
                                    .buttonStyle(.plain)
                                }
                            }
                        }
                        .padding(.horizontal, 16)

                        let entries = viewModel.filteredHomeEntries
                        if entries.isEmpty {
                            VStack(spacing: 8) {
                                Text("✨")
                                    .font(.system(size: 36))
                                Text("No mission entries yet")
                                    .font(.system(size: 16, weight: .semibold))
                                    .foregroundStyle(KudozColors.onSurface(colorScheme))
                                Text("Tap Add Stars or Log Zap above to record \(viewModel.selectedProfile?.name ?? "your child")'s daily wins and notes.")
                                    .font(.system(size: 14))
                                    .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                                    .multilineTextAlignment(.center)
                            }
                            .frame(maxWidth: .infinity)
                            .padding(28)
                            .background(
                                KudozColors.surfaceVariant(colorScheme).opacity(0.5),
                                in: RoundedRectangle(cornerRadius: 20, style: .continuous)
                            )
                            .padding(.horizontal, 16)
                        } else {
                            ForEach(entries) { entry in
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
                    .padding(.bottom, 20)
                }
            }
        }
        .background(KudozColors.background(colorScheme).ignoresSafeArea())
        .sheet(isPresented: $showAtlas) {
            StargazerAtlasSheet(
                initialMonth: viewModel.currentMonthSummary?.yearMonth.month ?? YearMonthValue.now().month,
                currentScoreThisMonth: viewModel.currentMonthSummary?.netScore ?? 0
            )
        }
        .sheet(item: $inspectingConstellation) { constellation in
            MilestoneUnlockedSheet(
                constellation: constellation,
                currentScore: viewModel.currentMonthSummary?.netScore ?? 0
            )
        }
    }
}

private struct HeroMonthlyScoreCard: View {
    let summary: MonthlySummary
    let onOpenAtlas: () -> Void
    let onOpenConstellation: (Constellation) -> Void

    private var accent: Color { Color(argbHex: summary.profile.accentColorHex) }

    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            // Top Row
            HStack(alignment: .center, spacing: 8) {
                HStack(spacing: 10) {
                    ZStack {
                        Circle()
                            .fill(.white.opacity(0.22))
                            .frame(width: 46, height: 46)
                        Text(summary.profile.avatarEmoji)
                            .font(.system(size: 24))
                    }
                    VStack(alignment: .leading, spacing: 1) {
                        Text(summary.profile.name)
                            .font(.system(size: 18, weight: .bold))
                            .foregroundStyle(.white)
                            .lineLimit(1)
                        Text(summary.yearMonth.formattedMonthYear())
                            .font(.system(size: 12, weight: .medium))
                            .foregroundStyle(.white.opacity(0.85))
                    }
                }
                Spacer(minLength: 4)
                HStack(spacing: 6) {
                    if let constell = summary.highestUnlockedConstellation {
                        Button {
                            onOpenConstellation(constell)
                        } label: {
                            Text("\(constell.emoji) \(constell.name)")
                                .font(.system(size: 11, weight: .bold))
                                .foregroundStyle(.white)
                                .padding(.horizontal, 8)
                                .padding(.vertical, 5)
                                .background(KudozColors.amber.opacity(0.32), in: RoundedRectangle(cornerRadius: 12, style: .continuous))
                                .overlay(
                                    RoundedRectangle(cornerRadius: 12, style: .continuous)
                                        .stroke(KudozColors.amber, lineWidth: 1)
                                )
                        }
                        .buttonStyle(.plain)
                    }

                    Text("\(summary.rank.emoji) \(summary.rank.title)")
                        .font(.system(size: 11, weight: .bold))
                        .foregroundStyle(.white)
                        .padding(.horizontal, 8)
                        .padding(.vertical, 5)
                        .background(.white.opacity(0.2), in: RoundedRectangle(cornerRadius: 12, style: .continuous))
                }
            }

            // Score & Progress
            VStack(alignment: .leading, spacing: 8) {
                HStack(alignment: .bottom) {
                    let scoreFormatted = summary.netScore >= 0 ? "+\(summary.netScore)" : "\(summary.netScore)"
                    Text("\(scoreFormatted) ⭐")
                        .font(.system(size: 36, weight: .heavy))
                        .foregroundStyle(.white)
                    Spacer()
                    Text("Goal: \(summary.profile.monthlyGoal) ⭐")
                        .font(.system(size: 14, weight: .semibold))
                        .foregroundStyle(.white.opacity(0.9))
                }

                GeometryReader { geo in
                    ZStack(alignment: .leading) {
                        Capsule()
                            .fill(.white.opacity(0.25))
                        Capsule()
                            .fill(KudozColors.starYellow)
                            .frame(width: geo.size.width * CGFloat(summary.goalProgress))
                            .animation(.easeInOut(duration: 0.5), value: summary.goalProgress)
                    }
                }
                .frame(height: 10)

                // Constellation Milestone Tracker Bar
                Button(action: onOpenAtlas) {
                    HStack {
                        HStack(spacing: 6) {
                            Text("🌌")
                                .font(.system(size: 14))
                            Text(
                                summary.nextConstellation.map {
                                    "Next: \($0.emoji) \($0.name) (\(summary.starsToNextConstellation) ⭐ to go)"
                                } ?? "All \(summary.monthlyConstellations.count) Constellations Discovered! 🎉"
                            )
                            .font(.system(size: 12, weight: .semibold))
                            .foregroundStyle(.white)
                            .lineLimit(1)
                        }
                        Spacer(minLength: 8)
                        Text("🔭 88 Atlas")
                            .font(.system(size: 12, weight: .bold))
                            .foregroundStyle(KudozColors.starYellow)
                    }
                    .padding(.horizontal, 10)
                    .padding(.vertical, 7)
                    .background(.white.opacity(0.16), in: RoundedRectangle(cornerRadius: 12, style: .continuous))
                }
                .buttonStyle(.plain)

                if !summary.profile.rewardTitle.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty {
                    HStack(spacing: 6) {
                        Image(systemName: "trophy.fill")
                            .font(.system(size: 13))
                            .foregroundStyle(KudozColors.starYellow)
                        Text(
                            summary.goalReached
                                ? "Mission Reward Unlocked: \(summary.profile.rewardTitle)!"
                                : "\(summary.pointsRemainingToGoal) ⭐ to unlock: \(summary.profile.rewardTitle)"
                        )
                        .font(.system(size: 12, weight: .medium))
                        .foregroundStyle(.white.opacity(0.95))
                    }
                }
            }

            // Sub-stats
            HStack {
                statMiniItem(label: "Stars (+)", value: "+\(summary.totalGoodPoints) ⭐", count: "\(summary.goodCount)x")
                Spacer()
                statMiniItem(label: "Zaps (-)", value: "\(summary.totalUnwantedPoints) ⚡", count: "\(summary.unwantedCount)x")
                Spacer()
                statMiniItem(label: "Star Rate", value: "\(Int(summary.positivityRatio * 100))%", count: "\(summary.totalCount) total")
            }
            .padding(.horizontal, 14)
            .padding(.vertical, 10)
            .background(.black.opacity(0.16), in: RoundedRectangle(cornerRadius: 14, style: .continuous))
        }
        .padding(20)
        .background(
            LinearGradient(
                colors: [accent, accent.darkened(by: 0.72)],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            ),
            in: RoundedRectangle(cornerRadius: 24, style: .continuous)
        )
        .shadow(color: accent.opacity(0.25), radius: 8, y: 4)
    }

    private func statMiniItem(label: String, value: String, count: String) -> some View {
        VStack(spacing: 2) {
            Text(label)
                .font(.system(size: 11, weight: .medium))
                .foregroundStyle(.white.opacity(0.78))
            Text(value)
                .font(.system(size: 15, weight: .heavy))
                .foregroundStyle(.white)
            Text(count)
                .font(.system(size: 11))
                .foregroundStyle(.white.opacity(0.75))
        }
    }
}

private struct WelcomeEmptyStateView: View {
    @Environment(\.colorScheme) private var colorScheme
    let onCreateFirstProfile: () -> Void

    var body: some View {
        VStack(spacing: 16) {
            ZStack {
                Circle()
                    .fill(KudozColors.primaryContainer(colorScheme))
                    .frame(width: 96, height: 96)
                Text("🌟")
                    .font(.system(size: 48))
            }

            Text("Welcome to Kudoz!")
                .font(.system(size: 24, weight: .bold))
                .foregroundStyle(KudozColors.onSurface(colorScheme))

            Text("Award ⭐ Stars for great daily habits, log ⚡ Zaps for unwanted routines with notes, and celebrate every child's Monthly Mission Report!")
                .font(.system(size: 15))
                .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                .multilineTextAlignment(.center)
                .padding(.horizontal, 24)

            Button(action: onCreateFirstProfile) {
                Label("Create First Child Profile", systemImage: "plus")
                    .font(.system(size: 16, weight: .bold))
                    .foregroundStyle(.white)
                    .frame(maxWidth: 280)
                    .frame(height: 54)
                    .background(KudozColors.primary(colorScheme), in: RoundedRectangle(cornerRadius: 16, style: .continuous))
            }
            .padding(.top, 8)
        }
        .padding(24)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }
}
