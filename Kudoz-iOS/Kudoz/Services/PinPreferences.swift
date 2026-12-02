import CommonCrypto
import CryptoKit
import Foundation
import LocalAuthentication
import Security

public enum PinHasher {
    public static let defaultIterations: UInt32 = 120_000

    public static func generateSaltHex(byteCount: Int = 32) -> String {
        var bytes = [UInt8](repeating: 0, count: byteCount)
        let status = SecRandomCopyBytes(kSecRandomDefault, bytes.count, &bytes)
        if status != errSecSuccess {
            for i in bytes.indices {
                bytes[i] = UInt8.random(in: 0...255)
            }
        }
        return bytes.map { String(format: "%02x", $0) }.joined()
    }

    /// Derives a 256-bit key using PBKDF2-HMAC-SHA256 with 120,000 iterations.
    public static func hashPin(_ pin: String, saltHex: String, iterations: UInt32 = defaultIterations) -> String {
        let passwordData = Data(pin.utf8)
        let saltData = Data(saltHex.utf8)
        var derivedKey = [UInt8](repeating: 0, count: 32)

        let status = passwordData.withUnsafeBytes { passwordBytes in
            saltData.withUnsafeBytes { saltBytes in
                CCKeyDerivationPBKDF(
                    CCPBKDFAlgorithm(kCCPBKDF2),
                    passwordBytes.baseAddress?.assumingMemoryBound(to: Int8.self),
                    passwordData.count,
                    saltBytes.baseAddress?.assumingMemoryBound(to: UInt8.self),
                    saltData.count,
                    CCPseudoRandomAlgorithm(kCCPRFHmacAlgSHA256),
                    iterations,
                    &derivedKey,
                    derivedKey.count
                )
            }
        }

        if status == kCCSuccess {
            return derivedKey.map { String(format: "%02x", $0) }.joined()
        }

        // Fallback to HMAC-SHA256 if CommonCrypto ever returns an unexpected error
        let key = SymmetricKey(data: saltData)
        let mac = HMAC<SHA256>.authenticationCode(for: passwordData, using: key)
        return mac.map { String(format: "%02x", $0) }.joined()
    }

    public static func verify(pin: String, saltHex: String, expectedHash: String) -> Bool {
        guard !saltHex.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty,
              !expectedHash.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty else {
            return false
        }
        let actual = hashPin(pin, saltHex: saltHex)
        let actualBytes = Array(actual.utf8)
        let expectedBytes = Array(expectedHash.utf8)
        guard actualBytes.count == expectedBytes.count else { return false }
        var diff: UInt8 = 0
        for (a, b) in zip(actualBytes, expectedBytes) {
            diff |= a ^ b
        }
        return diff == 0
    }
}

public protocol SecureKeyValueStore {
    func string(forKey key: String) -> String?
    func set(_ value: String?, forKey key: String)
}

public final class KeychainSecureStore: SecureKeyValueStore {
    private let service: String

    public init(service: String = "com.kudoz.app.parentpin") {
        self.service = service
    }

    public func string(forKey key: String) -> String? {
        let query: [String: Any] = [
            kSecClass as String: kSecClassGenericPassword,
            kSecAttrService as String: service,
            kSecAttrAccount as String: key,
            kSecReturnData as String: true,
            kSecMatchLimit as String: kSecMatchLimitOne
        ]
        var item: CFTypeRef?
        let status = SecItemCopyMatching(query as CFDictionary, &item)
        guard status == errSecSuccess,
              let data = item as? Data,
              let value = String(data: data, encoding: .utf8) else {
            return nil
        }
        return value
    }

    public func set(_ value: String?, forKey key: String) {
        let baseQuery: [String: Any] = [
            kSecClass as String: kSecClassGenericPassword,
            kSecAttrService as String: service,
            kSecAttrAccount as String: key
        ]

        guard let value, let data = value.data(using: .utf8) else {
            SecItemDelete(baseQuery as CFDictionary)
            return
        }

        let updateAttributes: [String: Any] = [
            kSecValueData as String: data,
            kSecAttrAccessible as String: kSecAttrAccessibleWhenUnlockedThisDeviceOnly
        ]
        let status = SecItemUpdate(baseQuery as CFDictionary, updateAttributes as CFDictionary)
        if status == errSecItemNotFound {
            var addQuery = baseQuery
            addQuery[kSecValueData as String] = data
            addQuery[kSecAttrAccessible as String] = kSecAttrAccessibleWhenUnlockedThisDeviceOnly
            SecItemAdd(addQuery as CFDictionary, nil)
        }
    }
}

public final class InMemorySecureStore: SecureKeyValueStore {
    private var storage: [String: String] = [:]

    public init() {}

    public func string(forKey key: String) -> String? {
        storage[key]
    }

    public func set(_ value: String?, forKey key: String) {
        storage[key] = value
    }
}

public enum PinVerificationResult: Equatable, Sendable {
    case success
    case invalid(attemptsRemaining: Int)
    case lockedOut(secondsRemaining: Int)
}

@MainActor
public final class PinPreferences: ObservableObject {
    private enum Keys {
        static let enabled = "pin_enabled"
        static let salt = "pin_salt"
        static let hash = "pin_hash"
        static let failedAttempts = "pin_failed_attempts"
        static let lockoutUntil = "pin_lockout_until"
        static let biometricsEnabled = "pin_biometrics_enabled"
    }

    private let maxAttemptsBeforeLockout = 5
    private let secureStore: SecureKeyValueStore

    @Published public private(set) var isPinEnabled: Bool = false
    @Published public private(set) var isBiometricsEnabled: Bool = true

    public init(secureStore: SecureKeyValueStore = KeychainSecureStore()) {
        self.secureStore = secureStore
        self.isPinEnabled = readIsPinEnabled()
        self.isBiometricsEnabled = (secureStore.string(forKey: Keys.biometricsEnabled) ?? "true") == "true"
    }

    private func readIsPinEnabled() -> Bool {
        let enabled = secureStore.string(forKey: Keys.enabled) == "true"
        let hash = secureStore.string(forKey: Keys.hash) ?? ""
        return enabled && !hash.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty
    }

    public var lockoutSecondsRemaining: Int {
        guard let raw = secureStore.string(forKey: Keys.lockoutUntil),
              let untilEpoch = TimeInterval(raw) else {
            return 0
        }
        let remaining = Int(ceil(untilEpoch - Date().timeIntervalSince1970))
        return max(remaining, 0)
    }

    public var canUseBiometrics: Bool {
        let context = LAContext()
        var error: NSError?
        return context.canEvaluatePolicy(.deviceOwnerAuthenticationWithBiometrics, error: &error)
    }

    public var biometricDisplayName: String {
        let context = LAContext()
        var error: NSError?
        _ = context.canEvaluatePolicy(.deviceOwnerAuthenticationWithBiometrics, error: &error)
        switch context.biometryType {
        case .faceID:
            return "Face ID"
        case .touchID:
            return "Touch ID"
        case .opticID:
            return "Optic ID"
        default:
            return "Biometrics"
        }
    }

    public func setBiometricsEnabled(_ enabled: Bool) {
        secureStore.set(enabled ? "true" : "false", forKey: Keys.biometricsEnabled)
        isBiometricsEnabled = enabled
    }

    public func setPin(_ pin: String) {
        let salt = PinHasher.generateSaltHex()
        let hash = PinHasher.hashPin(pin, saltHex: salt)
        secureStore.set(salt, forKey: Keys.salt)
        secureStore.set(hash, forKey: Keys.hash)
        secureStore.set("true", forKey: Keys.enabled)
        secureStore.set("0", forKey: Keys.failedAttempts)
        secureStore.set(nil, forKey: Keys.lockoutUntil)
        isPinEnabled = true
    }

    public func verifyPin(_ pin: String) -> PinVerificationResult {
        let remaining = lockoutSecondsRemaining
        if remaining > 0 {
            return .lockedOut(secondsRemaining: remaining)
        }

        let salt = secureStore.string(forKey: Keys.salt) ?? ""
        let hash = secureStore.string(forKey: Keys.hash) ?? ""
        if PinHasher.verify(pin: pin, saltHex: salt, expectedHash: hash) {
            secureStore.set("0", forKey: Keys.failedAttempts)
            secureStore.set(nil, forKey: Keys.lockoutUntil)
            return .success
        }

        let currentFailed = (Int(secureStore.string(forKey: Keys.failedAttempts) ?? "0") ?? 0) + 1
        secureStore.set(String(currentFailed), forKey: Keys.failedAttempts)

        if currentFailed >= maxAttemptsBeforeLockout {
            let overflow = currentFailed - maxAttemptsBeforeLockout
            let cooldownSeconds = min(30 * (1 << min(overflow, 4)), 300)
            let until = Date().timeIntervalSince1970 + TimeInterval(cooldownSeconds)
            secureStore.set(String(until), forKey: Keys.lockoutUntil)
            return .lockedOut(secondsRemaining: cooldownSeconds)
        }

        return .invalid(attemptsRemaining: maxAttemptsBeforeLockout - currentFailed)
    }

    public func disablePin() {
        secureStore.set(nil, forKey: Keys.salt)
        secureStore.set(nil, forKey: Keys.hash)
        secureStore.set("false", forKey: Keys.enabled)
        secureStore.set("0", forKey: Keys.failedAttempts)
        secureStore.set(nil, forKey: Keys.lockoutUntil)
        isPinEnabled = false
    }

    public func authenticateWithBiometrics() async -> Bool {
        guard isPinEnabled, isBiometricsEnabled else { return false }
        let context = LAContext()
        context.localizedCancelTitle = "Use PIN"
        var error: NSError?
        guard context.canEvaluatePolicy(.deviceOwnerAuthenticationWithBiometrics, error: &error) else {
            return false
        }
        do {
            return try await context.evaluatePolicy(
                .deviceOwnerAuthenticationWithBiometrics,
                localizedReason: "Unlock Parent Mode in Kudoz"
            )
        } catch {
            return false
        }
    }
}
