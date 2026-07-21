# 🛡️ Encryption Decryption Tool Using Java GUI

A modern, enterprise-grade Java desktop application that provides localized, hardware-independent data protection. It allows users to safely encrypt and decrypt sensitive text payloads and binary files using **AES-256-GCM** authenticated encryption and **PBKDF2** password-based key derivation.

## 📌 Project Overview & Problem Statement

* **The Problem:** Sensitive data—such as API keys, credentials, financial documents, and private notes—is vulnerable to unauthorized access, accidental exposure, and tampering when stored in plaintext or transferred over insecure channels.
* **The Solution:** This desktop utility transforms plain data into unreadable ciphertext using strong, password-derived cryptographic keys. By utilizing Galois/Counter Mode (GCM), it guarantees both **data confidentiality** and **integrity detection** without relying on external cloud services.

## ⚙️ Cryptographic Specifications & Architecture

| Parameter | Specification / Primitive |
| :--- | :--- |
| **Symmetric Cipher** | **AES** (Advanced Encryption Standard) |
| **Cipher Mode** | **GCM** (Galois/Counter Mode - AEAD) |
| **Key Size** | **256 bits** |
| **Key Derivation Function (KDF)** | **PBKDF2WithHmacSHA256** |
| **KDF Iterations** | **120,000 iterations** |
| **Salt Generation** | **16 bytes** (Cryptographically random via `SecureRandom`) |
| **Initialization Vector (IV)** | **12 bytes** (Unique per encryption event) |
| **Auth Tag Length** | **128 bits** |
| **Text Output Encoding** | **Base64** (ASCII printable format) |

### 🧩 Binary Package Structure
All generated ciphertexts and encrypted files follow a custom, safe binary layout:

```text
+-------------------+-----------------+------------------+----------------+------------------+----------------+-----------------------+
| Magic Header      | Version Byte    | Salt Length Byte | IV Length Byte | Salt Bytes       | IV Bytes       | Encrypted Ciphertext  |
| "ENCR" (4 Bytes)  | 0x01 (1 Byte)   | 0x10 (1 Byte)    | 0x0C (1 Byte)  | (16 Bytes)       | (12 Bytes)     | + Auth Tag (16 Bytes) |
+-------------------+-----------------+------------------+----------------+------------------+----------------+-----------------------+
```

## ✨ Key Features

* 🔒 **AES-256-GCM Authenticated Encryption:** Ensures data secrecy while verifying that the content has not been modified or tampered with.
* 🔑 **Resilient Key Derivation (PBKDF2):** Protects short user passwords against GPU/dictionary brute-force attacks.
* 📋 **Text Payload Processing:** Easily encrypt text to Base64 output or decode Base64 back to plaintext.
* 📁 **Binary File Encryption:** Safe stream handling for all file formats (`.txt`, `.pdf`, `.png`, `.zip`, etc.).
* 👁️ **Password Visibility Toggle:** Show or hide entered secret passwords easily.
* ⚡ **Non-Blocking Multithreaded UI:** Runs heavy file I/O operations inside asynchronous `SwingWorker` threads to keep the UI responsive.
* 🛡️ **Tamper & Error Detection:** Displays clear error messages on incorrect passwords or modified ciphertexts using `AEADBadTagException`.

## 📁 Repository Directory Structure

```text
Encryption-Decryption-Tool-Java-GUI/
│
├── src/main/java/com/secureapp/
│   ├── crypto/
│   │   └── CryptoUtils.java          # AES-GCM & PBKDF2 logic
│   ├── service/
│   │   └── FileEncryptionService.java# Java NIO file handling
│   ├── utility/
│   │   └── InputValidator.java       # Safety checks & input sanitization
│   ├── exception/
│   │   └── CryptoException.java      # Custom domain exceptions
│   ├── gui/
│   │   └── MainWindow.java           # Swing UI components & Event handling
│   └── Main.java                     # Application Entry Point
│
├── sample_files/                     # Sample inputs for testing
├── encrypted_files/                  # Encrypted outputs for testing
├── outputs/                          # Execution logs and verification
├── screenshots/                      # Screenshots for documentation
├── docs/                             # Technical architecture markdown
├── README.md                         # Portfolio documentation
├── pom.xml                           # Maven build file
└── .gitignore                        # Git exclusion rules

## 🚀 How to Run the Application

### Prerequisites
* **Java Development Kit (JDK):** Version 17 or higher.

### Command Line Execution (PowerShell / Terminal)
```powershell
# 1. Compile all source files into a 'bin' directory
javac -d bin src\main\java\com\secureapp\*.java src\main\java\com\secureapp\crypto\*.java src\main\java\com\secureapp\exception\*.java src\main\java\com\secureapp\gui\*.java src\main\java\com\secureapp\service\*.java src\main\java\com\secureapp\utility\*.java

# 2. Launch the Application
java -cp bin com.secureapp.Main
