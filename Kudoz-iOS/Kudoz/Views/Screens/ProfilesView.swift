import SwiftUI

struct ProfilesView: View {
    @Environment(\.colorScheme) private var colorScheme

    @ObservedObject var viewModel: KudozViewModel
    let onAddProfileClick: () -> Void
    let onEditProfile: (KidProfile) -> Void
    let onDeleteProfile: (KidProfile) -> Void
    let onManagePresetsClick: () -> Void
    let onSetupOrChangePinClick: () -> Void
    let onDisablePinClick: () -> Void
    let onToggleLockNowClick: () -> Void
    let onToggleBiometrics: (Bool) -> Void
    let onLinkEmailClick: () -> Void
    let onSyncNowClick: () -> Void
    let onPullCloudClick: () -> Void
    let onSignOutClick: () -> Void
    let onDeleteAccountClick: () -> Void
    let onExportCsvClick: () -> Void
    let onExportJsonClick: () -> Void
    let onImportJsonClick: () -> Void

    var body: some View {
        ScrollView {
            LazyVStack(spacing: 14) {
                // Header
                HStack {
                    VStack(alignment: .leading, spacing: 2) {
                        Text("Kid Profiles")
                            .font(.system(size: 22, weight: .bold))
                            .foregroundStyle(KudozColors.onSurface(colorScheme))
                        Text("Manage each child's goals and rewards")
                            .font(.system(size: 13))
                            .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                    }
                    Spacer()
                    Button(action: onAddProfileClick) {
                        Label("Add Kid", systemImage: "plus")
                            .font(.system(size: 14, weight: .bold))
                            .foregroundStyle(.white)
                            .padding(.horizontal, 14)
                            .padding(.vertical, 10)
                            .background(KudozColors.primary(colorScheme), in: RoundedRectangle(cornerRadius: 14, style: .continuous))
                    }
                }

                // Profiles List
                if viewModel.profiles.isEmpty {
                    VStack(spacing: 8) {
                        Text("👨‍👩‍👧‍👦")
                            .font(.system(size: 36))
                        Text("No child profiles yet")
                            .font(.system(size: 16, weight: .semibold))
                            .foregroundStyle(KudozColors.onSurface(colorScheme))
                        Text("Add a profile for each child to track their ⭐ Stars, ⚡ Zaps, notes, and Monthly Mission Reports separately.")
                            .font(.system(size: 14))
                            .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                            .multilineTextAlignment(.center)
                    }
                    .frame(maxWidth: .infinity)
                    .padding(24)
                    .background(
                        KudozColors.surfaceVariant(colorScheme).opacity(0.5),
                        in: RoundedRectangle(cornerRadius: 20, style: .continuous)
                    )
                } else {
                    ForEach(viewModel.profiles) { profile in
                        profileRowCard(profile)
                    }
                }

                // Cloud Account & Multi-Device Sync Card
                cloudSyncCard

                // Export & Backup Data Card
                exportBackupCard

                // Parent PIN Lock & Biometrics Card
                parentPinCard

                // Quick Behavior Presets Card
                presetsCard
            }
            .padding(16)
        }
        .background(KudozColors.background(colorScheme).ignoresSafeArea())
    }

    private func profileRowCard(_ profile: KidProfile) -> some View {
        let accent = Color(argbHex: profile.accentColorHex)
        let score = viewModel.profileNetScoresThisMonth[profile.id] ?? 0
        let scoreText = score >= 0 ? "+\(score)" : "\(score)"

        return HStack(spacing: 12) {
            ZStack {
                Circle()
                    .fill(accent.opacity(0.18))
                    .frame(width: 52, height: 52)
                Text(profile.avatarEmoji)
                    .font(.system(size: 28))
            }

            VStack(alignment: .leading, spacing: 2) {
                Text(profile.name)
                    .font(.system(size: 17, weight: .bold))
                    .foregroundStyle(KudozColors.onSurface(colorScheme))
                Text("This month: \(scoreText) / \(profile.monthlyGoal) ⭐")
                    .font(.system(size: 13, weight: .semibold))
                    .foregroundStyle(score >= 0 ? KudozColors.goodGreen : KudozColors.unwantedRed)
                if !profile.rewardTitle.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty {
                    HStack(spacing: 4) {
                        Image(systemName: "trophy.fill")
                            .font(.system(size: 11))
                            .foregroundStyle(KudozColors.amber)
                        Text("Reward: \(profile.rewardTitle)")
                            .font(.system(size: 12))
                            .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                    }
                }
            }
            .frame(maxWidth: .infinity, alignment: .leading)

            HStack(spacing: 4) {
                Button {
                    onEditProfile(profile)
                } label: {
                    Image(systemName: "pencil")
                        .foregroundStyle(KudozColors.primary(colorScheme))
                        .frame(width: 36, height: 36)
                }
                .accessibilityLabel("Edit profile")

                Button(role: .destructive) {
                    onDeleteProfile(profile)
                } label: {
                    Image(systemName: "trash")
                        .foregroundStyle(KudozColors.unwantedRed)
                        .frame(width: 36, height: 36)
                }
                .accessibilityLabel("Delete profile")
            }
        }
        .padding(16)
        .background(KudozColors.surface(colorScheme), in: RoundedRectangle(cornerRadius: 20, style: .continuous))
        .shadow(color: .black.opacity(colorScheme == .dark ? 0.2 : 0.04), radius: 4, y: 1)
    }

    private var cloudSyncCard: some View {
        let cloud = viewModel.cloudAccount
        return VStack(alignment: .leading, spacing: 12) {
            HStack(spacing: 10) {
                Image(systemName: cloud.isSignedIn ? "icloud.fill" : "icloud.slash")
                    .font(.system(size: 20))
                    .foregroundStyle(cloud.isSignedIn ? KudozColors.goodGreen : KudozColors.primary(colorScheme))
                VStack(alignment: .leading, spacing: 2) {
                    Text("Cloud Sync & Parent Email")
                        .font(.system(size: 16, weight: .semibold))
                        .foregroundStyle(KudozColors.onSurface(colorScheme))
                    Text(
                        cloud.isSignedIn
                            ? "Linked to \(cloud.email ?? "Parent Account") — syncs across devices."
                            : "Optional: Link your email to back up Stars & Zaps and sync across parents' phones."
                    )
                    .font(.system(size: 13))
                    .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                }
                Spacer()
                if cloud.isSyncing {
                    ProgressView()
                }
            }

            if !cloud.isConfigured {
                Text("Add GoogleService-Info.plist to the Xcode target to activate Firebase Cloud Sync.")
                    .font(.system(size: 12, weight: .medium))
                    .foregroundStyle(KudozColors.amber)
            }

            if !cloud.isSignedIn {
                Button(action: onLinkEmailClick) {
                    Label("Link Email / Sign In", systemImage: "arrow.triangle.2.circlepath.icloud")
                        .font(.system(size: 15, weight: .bold))
                        .foregroundStyle(.white)
                        .frame(maxWidth: .infinity)
                        .frame(height: 46)
                        .background(KudozColors.primary(colorScheme), in: RoundedRectangle(cornerRadius: 14, style: .continuous))
                }
            } else {
                HStack(spacing: 8) {
                    Button(action: onSyncNowClick) {
                        Label("Sync Up", systemImage: "icloud.and.arrow.up")
                            .font(.system(size: 14, weight: .bold))
                            .foregroundStyle(.white)
                            .frame(maxWidth: .infinity)
                            .frame(height: 44)
                            .background(KudozColors.primary(colorScheme), in: RoundedRectangle(cornerRadius: 14, style: .continuous))
                    }
                    .disabled(cloud.isSyncing)

                    Button(action: onPullCloudClick) {
                        Label("Pull Latest", systemImage: "icloud.and.arrow.down")
                            .font(.system(size: 14, weight: .bold))
                            .foregroundStyle(KudozColors.primary(colorScheme))
                            .frame(maxWidth: .infinity)
                            .frame(height: 44)
                            .overlay(
                                RoundedRectangle(cornerRadius: 14, style: .continuous)
                                    .stroke(KudozColors.primary(colorScheme), lineWidth: 1.5)
                            )
                    }
                    .disabled(cloud.isSyncing)
                }

                HStack {
                    Button("Sign Out", action: onSignOutClick)
                        .font(.system(size: 14, weight: .semibold))
                        .disabled(cloud.isSyncing)
                    Spacer()
                    Button("Delete Account", role: .destructive, action: onDeleteAccountClick)
                        .font(.system(size: 14, weight: .semibold))
                        .disabled(cloud.isSyncing)
                }
            }
        }
        .padding(16)
        .background(KudozColors.surface(colorScheme), in: RoundedRectangle(cornerRadius: 20, style: .continuous))
    }

    private var exportBackupCard: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack(spacing: 10) {
                Image(systemName: "tablecells")
                    .font(.system(size: 20))
                    .foregroundStyle(KudozColors.primary(colorScheme))
                VStack(alignment: .leading, spacing: 2) {
                    Text("Export & Backup Data")
                        .font(.system(size: 16, weight: .semibold))
                        .foregroundStyle(KudozColors.onSurface(colorScheme))
                    Text("Export spreadsheets (.csv) for Excel/Numbers/Sheets or save/restore full JSON backups.")
                        .font(.system(size: 13))
                        .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                }
            }

            Button(action: onExportCsvClick) {
                Label("Export CSV Spreadsheet", systemImage: "square.and.arrow.up")
                    .font(.system(size: 15, weight: .bold))
                    .foregroundStyle(.white)
                    .frame(maxWidth: .infinity)
                    .frame(height: 46)
                    .background(KudozColors.primary(colorScheme), in: RoundedRectangle(cornerRadius: 14, style: .continuous))
            }

            HStack(spacing: 8) {
                Button(action: onExportJsonClick) {
                    Label("Save Backup", systemImage: "square.and.arrow.up")
                        .font(.system(size: 14, weight: .bold))
                        .foregroundStyle(KudozColors.primary(colorScheme))
                        .frame(maxWidth: .infinity)
                        .frame(height: 44)
                        .overlay(
                            RoundedRectangle(cornerRadius: 14, style: .continuous)
                                .stroke(KudozColors.primary(colorScheme), lineWidth: 1.5)
                        )
                }
                Button(action: onImportJsonClick) {
                    Label("Restore", systemImage: "square.and.arrow.down")
                        .font(.system(size: 14, weight: .bold))
                        .foregroundStyle(KudozColors.primary(colorScheme))
                        .frame(maxWidth: .infinity)
                        .frame(height: 44)
                        .overlay(
                            RoundedRectangle(cornerRadius: 14, style: .continuous)
                                .stroke(KudozColors.primary(colorScheme), lineWidth: 1.5)
                        )
                }
            }
        }
        .padding(16)
        .background(KudozColors.surface(colorScheme), in: RoundedRectangle(cornerRadius: 20, style: .continuous))
    }

    private var parentPinCard: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack(spacing: 10) {
                Image(systemName: viewModel.isParentPinEnabled && !viewModel.isParentUnlocked ? "lock.fill" : "lock.open.fill")
                    .font(.system(size: 20))
                    .foregroundStyle(KudozColors.primary(colorScheme))
                VStack(alignment: .leading, spacing: 2) {
                    Text("Parent PIN Lock (Keychain Protected)")
                        .font(.system(size: 16, weight: .semibold))
                        .foregroundStyle(KudozColors.onSurface(colorScheme))
                    Text(pinStatusDescription)
                        .font(.system(size: 13))
                        .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                }
            }

            if !viewModel.isParentPinEnabled {
                Button(action: onSetupOrChangePinClick) {
                    Label("Enable 4-Digit Parent PIN", systemImage: "lock.fill")
                        .font(.system(size: 15, weight: .bold))
                        .foregroundStyle(.white)
                        .frame(maxWidth: .infinity)
                        .frame(height: 46)
                        .background(KudozColors.primary(colorScheme), in: RoundedRectangle(cornerRadius: 14, style: .continuous))
                }
            } else {
                if viewModel.canUseBiometrics {
                    Toggle(
                        "Unlock with \(viewModel.biometricDisplayName)",
                        isOn: Binding(
                            get: { viewModel.isBiometricsEnabled },
                            set: { onToggleBiometrics($0) }
                        )
                    )
                    .font(.system(size: 14, weight: .medium))
                }

                HStack(spacing: 8) {
                    Button(action: onToggleLockNowClick) {
                        Label(
                            viewModel.isParentUnlocked ? "Lock Now" : "Unlock",
                            systemImage: viewModel.isParentUnlocked ? "lock.fill" : "lock.open.fill"
                        )
                        .font(.system(size: 14, weight: .bold))
                        .foregroundStyle(.white)
                        .frame(maxWidth: .infinity)
                        .frame(height: 44)
                        .background(
                            viewModel.isParentUnlocked ? KudozColors.primary(colorScheme) : KudozColors.goodGreen,
                            in: RoundedRectangle(cornerRadius: 14, style: .continuous)
                        )
                    }

                    Button(action: onSetupOrChangePinClick) {
                        Text("Change PIN")
                            .font(.system(size: 14, weight: .bold))
                            .foregroundStyle(KudozColors.primary(colorScheme))
                            .frame(maxWidth: .infinity)
                            .frame(height: 44)
                            .overlay(
                                RoundedRectangle(cornerRadius: 14, style: .continuous)
                                    .stroke(KudozColors.primary(colorScheme), lineWidth: 1.5)
                            )
                    }
                }

                HStack {
                    Spacer()
                    Button("Turn Off Parent PIN", role: .destructive, action: onDisablePinClick)
                        .font(.system(size: 14, weight: .semibold))
                }
            }
        }
        .padding(16)
        .background(KudozColors.surface(colorScheme), in: RoundedRectangle(cornerRadius: 20, style: .continuous))
    }

    private var pinStatusDescription: String {
        if !viewModel.isParentPinEnabled {
            return "Off — anyone can add Stars, Zaps, or edit profiles."
        } else if viewModel.isParentUnlocked {
            return "Enabled (Parent Mode Unlocked) — tap Lock before handing phone to kids."
        } else {
            return "Enabled (Kid View Active) — kids can view scores, parents need PIN to edit."
        }
    }

    private var presetsCard: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack(spacing: 10) {
                Image(systemName: "slider.horizontal.3")
                    .font(.system(size: 20))
                    .foregroundStyle(KudozColors.primary(colorScheme))
                VStack(alignment: .leading, spacing: 2) {
                    Text("Quick Behavior Presets")
                        .font(.system(size: 16, weight: .semibold))
                        .foregroundStyle(KudozColors.onSurface(colorScheme))
                    Text("\(viewModel.presets.count) presets configured for one-tap logging")
                        .font(.system(size: 13))
                        .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                }
            }

            Button(action: onManagePresetsClick) {
                Text("Customize Star & Zap Presets")
                    .font(.system(size: 14, weight: .bold))
                    .foregroundStyle(KudozColors.primary(colorScheme))
                    .frame(maxWidth: .infinity)
                    .frame(height: 44)
                    .overlay(
                        RoundedRectangle(cornerRadius: 14, style: .continuous)
                            .stroke(KudozColors.primary(colorScheme), lineWidth: 1.5)
                    )
            }
        }
        .padding(16)
        .background(KudozColors.surface(colorScheme), in: RoundedRectangle(cornerRadius: 20, style: .continuous))
    }
}
