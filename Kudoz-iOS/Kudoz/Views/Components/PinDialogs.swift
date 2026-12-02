import SwiftUI

struct ParentPinUnlockSheet: View {
    @Environment(\.dismiss) private var dismiss
    @Environment(\.colorScheme) private var colorScheme

    var title: String = "Parent PIN Required"
    var subtitle: String = "Enter your 4-digit Parent PIN to make changes."
    var canUseBiometrics: Bool = false
    var biometricName: String = "Face ID"
    var onBiometricUnlock: (() async -> Bool)? = nil
    let onVerifyPin: (String) -> PinVerificationResult
    let onUnlocked: () -> Void

    @State private var enteredPin = ""
    @State private var errorMessage: String?

    var body: some View {
        NavigationStack {
            PinPadContainerView(
                title: title,
                subtitle: subtitle,
                pinLength: enteredPin.count,
                errorMessage: errorMessage,
                biometricButtonTitle: canUseBiometrics && onBiometricUnlock != nil ? "Unlock with \(biometricName)" : nil,
                onBiometricTap: {
                    guard let onBiometricUnlock else { return }
                    Task {
                        let ok = await onBiometricUnlock()
                        if ok {
                            dismiss()
                            onUnlocked()
                        } else {
                            errorMessage = "\(biometricName) not recognized. Please enter PIN."
                        }
                    }
                },
                onDigit: { digit in
                    guard enteredPin.count < 4 else { return }
                    errorMessage = nil
                    enteredPin += digit
                    if enteredPin.count == 4 {
                        switch onVerifyPin(enteredPin) {
                        case .success:
                            dismiss()
                            onUnlocked()
                        case .invalid(let attemptsRemaining):
                            errorMessage = "Incorrect PIN. \(attemptsRemaining) attempt(s) left."
                            enteredPin = ""
                        case .lockedOut(let secondsRemaining):
                            errorMessage = "Too many attempts. Try again in \(secondsRemaining)s."
                            enteredPin = ""
                        }
                    }
                },
                onBackspace: {
                    if !enteredPin.isEmpty {
                        enteredPin.removeLast()
                        errorMessage = nil
                    }
                }
            )
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") { dismiss() }
                }
            }
        }
    }
}

struct SetupParentPinSheet: View {
    @Environment(\.dismiss) private var dismiss

    let isChangingExisting: Bool
    let onPinCreated: (String) -> Void

    @State private var firstPin: String?
    @State private var currentInput = ""
    @State private var errorMessage: String?

    private var isConfirmStep: Bool { firstPin != nil }

    private var title: String {
        if isConfirmStep { return "Confirm Parent PIN" }
        return isChangingExisting ? "Set New Parent PIN" : "Create Parent PIN"
    }

    private var subtitle: String {
        if isConfirmStep {
            return "Re-enter your 4-digit PIN to confirm."
        }
        return "Choose a 4-digit PIN to protect Stars, Zaps, and profiles."
    }

    var body: some View {
        NavigationStack {
            PinPadContainerView(
                title: title,
                subtitle: subtitle,
                pinLength: currentInput.count,
                errorMessage: errorMessage,
                biometricButtonTitle: nil,
                onBiometricTap: nil,
                onDigit: { digit in
                    guard currentInput.count < 4 else { return }
                    errorMessage = nil
                    currentInput += digit
                    if currentInput.count == 4 {
                        if !isConfirmStep {
                            firstPin = currentInput
                            currentInput = ""
                        } else if currentInput == firstPin {
                            onPinCreated(currentInput)
                            dismiss()
                        } else {
                            errorMessage = "PINs did not match. Start again."
                            firstPin = nil
                            currentInput = ""
                        }
                    }
                },
                onBackspace: {
                    if !currentInput.isEmpty {
                        currentInput.removeLast()
                        errorMessage = nil
                    }
                }
            )
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") { dismiss() }
                }
            }
        }
    }
}

private struct PinPadContainerView: View {
    @Environment(\.colorScheme) private var colorScheme

    let title: String
    let subtitle: String
    let pinLength: Int
    let errorMessage: String?
    let biometricButtonTitle: String?
    let onBiometricTap: (() -> Void)?
    let onDigit: (String) -> Void
    let onBackspace: () -> Void

    private let rows = [
        ["1", "2", "3"],
        ["4", "5", "6"],
        ["7", "8", "9"]
    ]

    var body: some View {
        VStack(spacing: 18) {
            Spacer(minLength: 8)

            ZStack {
                Circle()
                    .fill(KudozColors.primaryContainer(colorScheme))
                    .frame(width: 56, height: 56)
                Image(systemName: "lock.fill")
                    .font(.system(size: 24))
                    .foregroundStyle(KudozColors.primary(colorScheme))
            }

            VStack(spacing: 6) {
                Text(title)
                    .font(.system(size: 20, weight: .bold))
                    .foregroundStyle(KudozColors.onSurface(colorScheme))
                    .multilineTextAlignment(.center)
                Text(subtitle)
                    .font(.system(size: 14))
                    .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                    .multilineTextAlignment(.center)
                    .padding(.horizontal, 24)
            }

            // 4 PIN Dots
            HStack(spacing: 16) {
                ForEach(0..<4, id: \.self) { index in
                    let filled = index < pinLength
                    Circle()
                        .fill(filled ? KudozColors.primary(colorScheme) : KudozColors.surfaceVariant(colorScheme))
                        .frame(width: 18, height: 18)
                        .overlay(
                            Circle()
                                .stroke(
                                    filled ? KudozColors.primary(colorScheme) : KudozColors.onSurfaceMuted(colorScheme).opacity(0.45),
                                    lineWidth: 1.5
                                )
                        )
                }
            }
            .padding(.top, 4)

            if let errorMessage {
                Text(errorMessage)
                    .font(.system(size: 13, weight: .semibold))
                    .foregroundStyle(KudozColors.unwantedRed)
                    .multilineTextAlignment(.center)
                    .padding(.horizontal, 20)
            } else {
                Spacer().frame(height: 16)
            }

            // Keypad
            VStack(spacing: 12) {
                ForEach(rows, id: \.self) { row in
                    HStack(spacing: 16) {
                        ForEach(row, id: \.self) { digit in
                            pinDigitButton(digit)
                        }
                    }
                }

                HStack(spacing: 16) {
                    if let biometricButtonTitle, let onBiometricTap {
                        Button(action: onBiometricTap) {
                            Image(systemName: biometricButtonTitle.contains("Face") ? "faceid" : "touchid")
                                .font(.system(size: 22, weight: .medium))
                                .foregroundStyle(KudozColors.primary(colorScheme))
                                .frame(width: 68, height: 68)
                                .background(KudozColors.primaryContainer(colorScheme).opacity(0.6), in: Circle())
                        }
                        .accessibilityLabel(biometricButtonTitle)
                    } else {
                        Spacer().frame(width: 68, height: 68)
                    }

                    pinDigitButton("0")

                    Button(action: onBackspace) {
                        Image(systemName: "delete.left")
                            .font(.system(size: 20, weight: .medium))
                            .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                            .frame(width: 68, height: 68)
                            .contentShape(Circle())
                    }
                    .accessibilityLabel("Backspace")
                }
            }

            if let biometricButtonTitle, let onBiometricTap {
                Button(action: onBiometricTap) {
                    Label(biometricButtonTitle, systemImage: biometricButtonTitle.contains("Face") ? "faceid" : "touchid")
                        .font(.system(size: 14, weight: .semibold))
                        .foregroundStyle(KudozColors.primary(colorScheme))
                }
                .padding(.top, 4)
            }

            Spacer()
        }
        .padding(.horizontal, 20)
    }

    private func pinDigitButton(_ label: String) -> some View {
        Button {
            onDigit(label)
        } label: {
            Text(label)
                .font(.system(size: 24, weight: .bold))
                .foregroundStyle(KudozColors.onSurface(colorScheme))
                .frame(width: 68, height: 68)
                .background(KudozColors.surfaceVariant(colorScheme).opacity(0.85), in: Circle())
        }
        .buttonStyle(.plain)
    }
}
