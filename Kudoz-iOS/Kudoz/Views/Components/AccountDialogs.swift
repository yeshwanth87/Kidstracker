import SwiftUI

struct LinkEmailAccountSheet: View {
    @Environment(\.dismiss) private var dismiss
    @Environment(\.colorScheme) private var colorScheme

    let isBusy: Bool
    let errorMessage: String?
    let infoMessage: String?
    let onCreateAccount: (_ email: String, _ password: String) -> Void
    let onSignIn: (_ email: String, _ password: String) -> Void
    let onForgotPassword: (_ email: String) -> Void

    @State private var isCreateMode = true
    @State private var email = ""
    @State private var password = ""
    @State private var showPassword = false

    private var trimmedEmail: String {
        email.trimmingCharacters(in: .whitespacesAndNewlines)
    }

    private var emailValid: Bool {
        trimmedEmail.contains("@") && trimmedEmail.contains(".")
    }

    private var passwordValid: Bool {
        password.count >= 6
    }

    private var canSubmit: Bool {
        emailValid && passwordValid && !isBusy
    }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 14) {
                    HStack(spacing: 8) {
                        modeChip(title: "Create Account", selected: isCreateMode) {
                            isCreateMode = true
                        }
                        modeChip(title: "Sign In", selected: !isCreateMode) {
                            isCreateMode = false
                        }
                    }

                    Text(
                        isCreateMode
                            ? "Back up your kids' Stars, Zaps & notes securely and sync across parents' devices."
                            : "Sign in with your linked parent email to restore and sync your family's data."
                    )
                    .font(.system(size: 14))
                    .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))

                    VStack(alignment: .leading, spacing: 6) {
                        Text("Parent Email")
                            .font(.system(size: 13, weight: .semibold))
                            .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                        TextField("parent@example.com", text: $email)
                            .keyboardType(.emailAddress)
                            .textInputAutocapitalization(.never)
                            .autocorrectionDisabled()
                            .textContentType(.emailAddress)
                            .disabled(isBusy)
                            .padding(12)
                            .background(
                                RoundedRectangle(cornerRadius: 14, style: .continuous)
                                    .stroke(KudozColors.onSurfaceMuted(colorScheme).opacity(0.35), lineWidth: 1)
                            )
                    }

                    VStack(alignment: .leading, spacing: 6) {
                        Text("Password")
                            .font(.system(size: 13, weight: .semibold))
                            .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                        HStack {
                            Group {
                                if showPassword {
                                    TextField("Minimum 6 characters", text: $password)
                                } else {
                                    SecureField("Minimum 6 characters", text: $password)
                                }
                            }
                            .textInputAutocapitalization(.never)
                            .autocorrectionDisabled()
                            .textContentType(isCreateMode ? .newPassword : .password)
                            .disabled(isBusy)

                            Button {
                                showPassword.toggle()
                            } label: {
                                Image(systemName: showPassword ? "eye.slash" : "eye")
                                    .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                            }
                        }
                        .padding(12)
                        .background(
                            RoundedRectangle(cornerRadius: 14, style: .continuous)
                                .stroke(KudozColors.onSurfaceMuted(colorScheme).opacity(0.35), lineWidth: 1)
                        )
                        Text("Minimum 6 characters")
                            .font(.system(size: 12))
                            .foregroundStyle(KudozColors.onSurfaceMuted(colorScheme))
                    }

                    if !isCreateMode {
                        Button("Forgot password? Send reset email") {
                            if emailValid {
                                onForgotPassword(trimmedEmail)
                            }
                        }
                        .font(.system(size: 14, weight: .semibold))
                        .disabled(!emailValid || isBusy)
                    }

                    if let errorMessage {
                        Text(errorMessage)
                            .font(.system(size: 14, weight: .medium))
                            .foregroundStyle(KudozColors.unwantedRed)
                    }

                    if let infoMessage {
                        Text(infoMessage)
                            .font(.system(size: 14, weight: .medium))
                            .foregroundStyle(KudozColors.primary(colorScheme))
                    }

                    Button {
                        if isCreateMode {
                            onCreateAccount(trimmedEmail, password)
                        } else {
                            onSignIn(trimmedEmail, password)
                        }
                    } label: {
                        HStack(spacing: 8) {
                            if isBusy {
                                ProgressView()
                                    .tint(.white)
                                Text("Please wait...")
                            } else {
                                Text(isCreateMode ? "Link & Sync" : "Sign In & Sync")
                            }
                        }
                        .font(.system(size: 16, weight: .bold))
                        .foregroundStyle(.white)
                        .frame(maxWidth: .infinity)
                        .frame(height: 50)
                        .background(
                            canSubmit ? KudozColors.primary(colorScheme) : KudozColors.primary(colorScheme).opacity(0.45),
                            in: RoundedRectangle(cornerRadius: 14, style: .continuous)
                        )
                    }
                    .disabled(!canSubmit)
                    .padding(.top, 4)
                }
                .padding(20)
            }
            .navigationTitle(isCreateMode ? "Link Parent Email" : "Sign In to Kudoz")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") { dismiss() }
                        .disabled(isBusy)
                }
            }
        }
    }

    private func modeChip(title: String, selected: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(title)
                .font(.system(size: 14, weight: .semibold))
                .foregroundStyle(selected ? .white : KudozColors.onSurface(colorScheme))
                .frame(maxWidth: .infinity)
                .padding(.vertical, 8)
                .background(
                    selected ? KudozColors.primary(colorScheme) : KudozColors.surfaceVariant(colorScheme),
                    in: RoundedRectangle(cornerRadius: 12, style: .continuous)
                )
        }
        .buttonStyle(.plain)
        .disabled(isBusy)
    }
}
