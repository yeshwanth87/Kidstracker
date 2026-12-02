import SwiftUI
import UniformTypeIdentifiers

enum KudozTab: Hashable {
    case home
    case monthly
    case profiles
}

struct KudozAppRootView: View {
    @Environment(\.colorScheme) private var colorScheme
    @Environment(\.scenePhase) private var scenePhase
    @StateObject private var viewModel = KudozViewModel()

    @State private var currentTab: KudozTab = .home

    // Profile Dialogs
    @State private var showProfileSheet = false
    @State private var editingProfile: KidProfile?
    @State private var deletingProfile: KidProfile?

    // Entry Sheet & Delete
    @State private var showEntrySheet = false
    @State private var entryInitialPositive = true
    @State private var editingEntry: BehaviorEntry?
    @State private var deletingEntry: BehaviorEntry?

    // Presets
    @State private var showPresetManager = false

    // Parent PIN
    @State private var showSetupPinSheet = false
    @State private var showUnlockSheet = false
    @State private var pendingParentAction: (() -> Void)?

    // Cloud Account
    @State private var showLinkEmailSheet = false
    @State private var authBusy = false
    @State private var authError: String?
    @State private var authInfo: String?
    @State private var showDeleteAccountConfirm = false

    // Export / Import
    @State private var shareItem: ActivityShareItem?
    @State private var showJsonImporter = false

    // Toast Banner
    @State private var toastMessage: String?

    var body: some View {
        ZStack(alignment: .bottom) {
            VStack(spacing: 0) {
                topBar

                TabView(selection: $currentTab) {
                    HomeView(
                        viewModel: viewModel,
                        onAddProfileClick: {
                            requireParentAccess {
                                editingProfile = nil
                                showProfileSheet = true
                            }
                        },
                        onLogBehaviorClick: { isPositive in
                            requireParentAccess {
                                editingEntry = nil
                                entryInitialPositive = isPositive
                                showEntrySheet = true
                            }
                        },
                        onEditEntry: { entry in
                            requireParentAccess {
                                editingEntry = entry
                                entryInitialPositive = entry.isPositive
                                showEntrySheet = true
                            }
                        },
                        onDeleteEntry: { entry in
                            requireParentAccess {
                                deletingEntry = entry
                            }
                        }
                    )
                    .tabItem {
                        Label("Home", systemImage: "house.fill")
                    }
                    .tag(KudozTab.home)

                    MonthlyReportView(
                        viewModel: viewModel,
                        onEditEntry: { entry in
                            requireParentAccess {
                                editingEntry = entry
                                entryInitialPositive = entry.isPositive
                                showEntrySheet = true
                            }
                        },
                        onDeleteEntry: { entry in
                            requireParentAccess {
                                deletingEntry = entry
                            }
                        }
                    )
                    .tabItem {
                        Label("Mission", systemImage: "trophy.fill")
                    }
                    .tag(KudozTab.monthly)

                    ProfilesView(
                        viewModel: viewModel,
                        onAddProfileClick: {
                            requireParentAccess {
                                editingProfile = nil
                                showProfileSheet = true
                            }
                        },
                        onEditProfile: { profile in
                            requireParentAccess {
                                editingProfile = profile
                                showProfileSheet = true
                            }
                        },
                        onDeleteProfile: { profile in
                            requireParentAccess {
                                deletingProfile = profile
                            }
                        },
                        onManagePresetsClick: {
                            requireParentAccess {
                                showPresetManager = true
                            }
                        },
                        onSetupOrChangePinClick: {
                            requireParentAccess {
                                showSetupPinSheet = true
                            }
                        },
                        onDisablePinClick: {
                            requireParentAccess {
                                viewModel.disableParentPin()
                                showToast("Parent PIN lock disabled")
                            }
                        },
                        onToggleLockNowClick: {
                            if viewModel.isParentUnlocked {
                                viewModel.lockParentMode()
                                showToast("Kid View locked 🔒")
                            } else {
                                pendingParentAction = {
                                    showToast("Parent Mode unlocked 🔓")
                                }
                                showUnlockSheet = true
                            }
                        },
                        onToggleBiometrics: { enabled in
                            requireParentAccess {
                                viewModel.setBiometricsEnabled(enabled)
                            }
                        },
                        onLinkEmailClick: {
                            requireParentAccess {
                                authError = nil
                                authInfo = nil
                                showLinkEmailSheet = true
                            }
                        },
                        onSyncNowClick: {
                            requireParentAccess {
                                Task {
                                    let res = await viewModel.pushToCloudNow()
                                    switch res {
                                    case .success(let msg): showToast(msg)
                                    case .failure(let err): showToast("Sync error: \(err.localizedMessageOrFallback)")
                                    }
                                }
                            }
                        },
                        onPullCloudClick: {
                            requireParentAccess {
                                Task {
                                    let res = await viewModel.pullFromCloudNow()
                                    switch res {
                                    case .success(let msg): showToast(msg)
                                    case .failure(let err): showToast("Pull error: \(err.localizedMessageOrFallback)")
                                    }
                                }
                            }
                        },
                        onSignOutClick: {
                            requireParentAccess {
                                viewModel.signOutCloud()
                                showToast("Signed out. Local data remains safely on this device.")
                            }
                        },
                        onDeleteAccountClick: {
                            requireParentAccess {
                                showDeleteAccountConfirm = true
                            }
                        },
                        onExportCsvClick: {
                            requireParentAccess {
                                exportFile(
                                    fileName: "kudoz-export-\(todayTag()).csv",
                                    content: viewModel.buildCsvExport(),
                                    subject: "Kudoz Behavior Export (\(todayTag()))"
                                )
                            }
                        },
                        onExportJsonClick: {
                            requireParentAccess {
                                do {
                                    let json = try viewModel.buildJsonBackup()
                                    exportFile(
                                        fileName: "kudoz-backup-\(todayTag()).json",
                                        content: json,
                                        subject: "Kudoz Full Backup (\(todayTag()))"
                                    )
                                } catch {
                                    showToast("Export failed: \(error.localizedDescription)")
                                }
                            }
                        },
                        onImportJsonClick: {
                            requireParentAccess {
                                showJsonImporter = true
                            }
                        }
                    )
                    .tabItem {
                        Label("Profiles", systemImage: "face.smiling.fill")
                    }
                    .tag(KudozTab.profiles)
                }
                .tint(KudozColors.primary(colorScheme))
            }

            if let toastMessage {
                Text(toastMessage)
                    .font(.system(size: 14, weight: .semibold))
                    .foregroundStyle(.white)
                    .padding(.horizontal, 16)
                    .padding(.vertical, 12)
                    .background(KudozColors.navy.opacity(0.94), in: Capsule())
                    .shadow(radius: 6)
                    .padding(.bottom, 64)
                    .transition(.move(edge: .bottom).combined(with: .opacity))
            }

            // App Switcher Privacy Blur when backgrounded/inactive and Parent PIN is enabled
            if scenePhase != .active && viewModel.isParentPinEnabled {
                Rectangle()
                    .fill(.ultraThinMaterial)
                    .overlay(
                        VStack(spacing: 10) {
                            Text("🌟")
                                .font(.system(size: 48))
                            Text("Kudoz Protected")
                                .font(.system(size: 18, weight: .bold))
                        }
                    )
                    .ignoresSafeArea()
            }
        }
        .onChange(of: scenePhase) { _, newPhase in
            // Auto-lock Parent Mode whenever the app enters background for stronger security
            if newPhase == .background && viewModel.isParentPinEnabled && viewModel.isParentUnlocked {
                viewModel.lockParentMode()
            }
        }
        .sheet(isPresented: $showProfileSheet) {
            ProfileEditorSheet(initialProfile: editingProfile) { name, avatar, colorHex, goal, reward in
                if let existing = editingProfile {
                    var updated = existing
                    updated.name = name
                    updated.avatarEmoji = avatar
                    updated.accentColorHex = colorHex
                    updated.monthlyGoal = goal
                    updated.rewardTitle = reward
                    viewModel.updateProfile(updated)
                    showToast("Updated \(name)'s profile")
                } else {
                    viewModel.addProfile(name: name, avatarEmoji: avatar, accentColorHex: colorHex, monthlyGoal: goal, rewardTitle: reward)
                    showToast("Added profile for \(name)")
                }
                editingProfile = nil
            }
        }
        .sheet(isPresented: $showEntrySheet) {
            if let profile = viewModel.selectedProfile {
                AddEntrySheet(
                    childName: profile.name,
                    initialIsPositive: entryInitialPositive,
                    presets: viewModel.presets,
                    editingEntry: editingEntry
                ) { title, signedPoints, notes, timestamp in
                    if let existing = editingEntry {
                        var updated = existing
                        updated.title = title
                        updated.points = signedPoints
                        updated.notes = notes
                        updated.timestamp = timestamp
                        viewModel.updateEntry(updated)
                        showToast("Entry updated")
                    } else {
                        viewModel.addEntry(title: title, points: signedPoints, notes: notes, timestamp: timestamp)
                        let feedback = signedPoints >= 0
                            ? "Awarded \(title) (+\(signedPoints) ⭐)"
                            : "Logged Zap: \(title) (\(signedPoints) ⚡)"
                        showToast(feedback)
                    }
                    editingEntry = nil
                }
            }
        }
        .sheet(isPresented: $showPresetManager) {
            PresetManagerSheet(
                presets: viewModel.presets,
                onAddPreset: viewModel.addPreset,
                onDeletePreset: viewModel.deletePreset
            )
        }
        .sheet(isPresented: $showSetupPinSheet) {
            SetupParentPinSheet(isChangingExisting: viewModel.isParentPinEnabled) { newPin in
                viewModel.setParentPin(newPin)
                showToast("Parent PIN saved! Tap Parent in the top bar to lock Kid View.")
            }
        }
        .sheet(isPresented: $showUnlockSheet) {
            ParentPinUnlockSheet(
                canUseBiometrics: viewModel.canUseBiometrics && viewModel.isBiometricsEnabled,
                biometricName: viewModel.biometricDisplayName,
                onBiometricUnlock: { await viewModel.unlockWithBiometrics() },
                onVerifyPin: { pin in viewModel.verifyAndUnlockParent(pin) },
                onUnlocked: {
                    let action = pendingParentAction
                    pendingParentAction = nil
                    action?()
                }
            )
        }
        .sheet(isPresented: $showLinkEmailSheet) {
            LinkEmailAccountSheet(
                isBusy: authBusy,
                errorMessage: authError,
                infoMessage: authInfo,
                onCreateAccount: { email, password in
                    authBusy = true
                    authError = nil
                    authInfo = nil
                    Task {
                        let res = await viewModel.signUpAndSync(email: email, password: password)
                        authBusy = false
                        switch res {
                        case .success(let msg):
                            showLinkEmailSheet = false
                            showToast(msg)
                        case .failure(let err):
                            authError = err.localizedMessageOrFallback
                        }
                    }
                },
                onSignIn: { email, password in
                    authBusy = true
                    authError = nil
                    authInfo = nil
                    Task {
                        let res = await viewModel.signInAndSync(email: email, password: password)
                        authBusy = false
                        switch res {
                        case .success(let msg):
                            showLinkEmailSheet = false
                            showToast(msg)
                        case .failure(let err):
                            authError = err.localizedMessageOrFallback
                        }
                    }
                },
                onForgotPassword: { email in
                    authBusy = true
                    authError = nil
                    authInfo = nil
                    Task {
                        let res = await viewModel.sendPasswordReset(email: email)
                        authBusy = false
                        switch res {
                        case .success:
                            authInfo = "Password reset email sent to \(email)."
                        case .failure(let err):
                            authError = err.localizedMessageOrFallback
                        }
                    }
                }
            )
        }
        .sheet(item: $shareItem) { item in
            ShareSheet(items: item.items, subject: item.subject)
        }
        .fileImporter(
            isPresented: $showJsonImporter,
            allowedContentTypes: [.json, .plainText],
            allowsMultipleSelection: false
        ) { result in
            switch result {
            case .success(let urls):
                guard let url = urls.first else { return }
                let accessing = url.startAccessingSecurityScopedResource()
                defer {
                    if accessing { url.stopAccessingSecurityScopedResource() }
                }
                do {
                    let content = try String(contentsOf: url, encoding: .utf8)
                    let importResult = viewModel.importBackupJson(content)
                    switch importResult {
                    case .success(let msg): showToast(msg)
                    case .failure(let err): showToast("Restore failed: \(err.localizedMessageOrFallback)")
                    }
                } catch {
                    showToast("Could not open file: \(error.localizedDescription)")
                }
            case .failure(let err):
                showToast("Could not open file: \(err.localizedDescription)")
            }
        }
        .alert(
            "Delete \(deletingProfile?.name ?? "Profile")?",
            isPresented: Binding(
                get: { deletingProfile != nil },
                set: { if !$0 { deletingProfile = nil } }
            ),
            presenting: deletingProfile
        ) { profile in
            Button("Delete", role: .destructive) {
                viewModel.deleteProfile(profile)
                deletingProfile = nil
                showToast("Deleted \(profile.name)'s profile")
            }
            Button("Cancel", role: .cancel) { deletingProfile = nil }
        } message: { profile in
            Text("This will permanently delete \(profile.name)'s profile and all of their recorded points and monthly history.")
        }
        .alert(
            "Delete Entry?",
            isPresented: Binding(
                get: { deletingEntry != nil },
                set: { if !$0 { deletingEntry = nil } }
            ),
            presenting: deletingEntry
        ) { entry in
            Button("Delete", role: .destructive) {
                viewModel.deleteEntry(entry)
                deletingEntry = nil
                showToast("Entry removed")
            }
            Button("Cancel", role: .cancel) { deletingEntry = nil }
        } message: { entry in
            let amountLabel = entry.points >= 0 ? "+\(entry.points) ⭐" : "\(entry.points) ⚡"
            Text("Remove \"\(entry.title)\" (\(amountLabel))?")
        }
        .alert("Delete Cloud Account?", isPresented: $showDeleteAccountConfirm) {
            Button("Delete", role: .destructive) {
                Task {
                    let res = await viewModel.deleteCloudAccount()
                    switch res {
                    case .success(let msg): showToast(msg)
                    case .failure(let err): showToast("Could not delete account: \(err.localizedMessageOrFallback)")
                    }
                }
            }
            Button("Cancel", role: .cancel) {}
        } message: {
            Text("This permanently deletes your Kudoz cloud account and all synced cloud data. Local data on this device will stay until you uninstall.")
        }
    }

    private var topBar: some View {
        HStack {
            Spacer()
            HStack(spacing: 6) {
                Text("🌟")
                    .font(.system(size: 20))
                Text("Kudoz")
                    .font(.system(size: 20, weight: .heavy))
                    .foregroundStyle(KudozColors.primary(colorScheme))
            }
            Spacer()
        }
        .overlay(alignment: .trailing) {
            if viewModel.isParentPinEnabled {
                let unlocked = viewModel.isParentUnlocked
                Button {
                    if unlocked {
                        viewModel.lockParentMode()
                        showToast("Kid View locked 🔒")
                    } else {
                        pendingParentAction = {
                            showToast("Parent Mode unlocked 🔓")
                        }
                        showUnlockSheet = true
                    }
                } label: {
                    HStack(spacing: 4) {
                        Image(systemName: unlocked ? "lock.open.fill" : "lock.fill")
                            .font(.system(size: 12, weight: .bold))
                        Text(unlocked ? "Parent" : "Kid View")
                            .font(.system(size: 12, weight: .bold))
                    }
                    .foregroundStyle(unlocked ? KudozColors.goodGreen : KudozColors.primary(colorScheme))
                    .padding(.horizontal, 10)
                    .padding(.vertical, 6)
                    .background(
                        unlocked ? KudozColors.goodGreenSurface : KudozColors.primaryContainer(colorScheme),
                        in: RoundedRectangle(cornerRadius: 14, style: .continuous)
                    )
                }
                .padding(.trailing, 14)
            }
        }
        .padding(.vertical, 10)
        .background(KudozColors.background(colorScheme))
    }

    private func requireParentAccess(_ action: @escaping () -> Void) {
        if !viewModel.isParentPinEnabled || viewModel.isParentUnlocked {
            action()
        } else {
            pendingParentAction = action
            showUnlockSheet = true
        }
    }

    private func exportFile(fileName: String, content: String, subject: String) {
        do {
            let url = try DataExporter.writeTemporaryExportFile(fileName: fileName, content: content)
            shareItem = ActivityShareItem(items: [url], subject: subject)
        } catch {
            showToast("Export failed: \(error.localizedDescription)")
        }
    }

    private func todayTag() -> String {
        let f = DateFormatter()
        f.locale = Locale(identifier: "en_US_POSIX")
        f.dateFormat = "yyyy-MM-dd"
        return f.string(from: Date())
    }

    private func showToast(_ message: String) {
        withAnimation(.easeInOut(duration: 0.2)) {
            toastMessage = message
        }
        Task {
            try? await Task.sleep(for: .seconds(3))
            if toastMessage == message {
                withAnimation(.easeInOut(duration: 0.2)) {
                    toastMessage = nil
                }
            }
        }
    }
}

private extension Error {
    var localizedMessageOrFallback: String {
        let msg = localizedDescription.trimmingCharacters(in: .whitespacesAndNewlines)
        return msg.isEmpty ? "Unknown error" : msg
    }
}
