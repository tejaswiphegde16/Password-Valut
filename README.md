# Offline Password Vault (Custom Encryption)

An offline Android Password Vault application built in **Java** using standard Android SDK components—designed to demonstrate core **Object-Oriented Programming (OOP)** principles without third-party libraries.

## Features
- **Master PIN Protection:** Prompts to create a Master PIN on first launch and verifies it on subsequent launches using `SharedPreferences`.
- **Custom Encryption:** Encrypts passwords using a reversible byte-level XOR cipher (`XorCipher`) combined with `android.util.Base64` encoding so ciphertexts are safely stored as text.
- **Offline SQLite Storage:** Persists encrypted credentials locally in `vault.db` via `SQLiteOpenHelper` (`CREATE TABLE`, `INSERT`, `SELECT`, `DELETE`).
- **Simple Vault UI:** Displays saved sites in a `ListView` (`ArrayAdapter`), lets users add new entries via `AlertDialog`, and decrypts/displays or deletes a credential when tapped.

## OOP Architecture (5 Java Files)
```text
app/src/main/
├── java/com/example/passwordvault/
│   ├── Credential.java        # Encapsulation (private fields, constructors, getters, toString)
│   ├── CipherStrategy.java    # Abstraction & Polymorphism (encrypt/decrypt interface)
│   ├── XorCipher.java         # Concrete Strategy (XOR + Base64 with try-catch handling)
│   ├── DatabaseHelper.java    # Inheritance (extends SQLiteOpenHelper for CRUD)
│   └── MainActivity.java      # UI Controller (AppCompatActivity, ListView, AlertDialog)
└── res/layout/
    ├── activity_main.xml
    └── dialog_add_credential.xml
```

## Tech Stack
- **Language:** Java
- **IDE:** Android Studio
- **UI:** `AppCompatActivity`, `ListView`, `ArrayAdapter`, `AlertDialog`, `LinearLayout`
- **Storage:** `SQLiteOpenHelper` (`ContentValues`, `Cursor`), `SharedPreferences`
- **Zero Third-Party Libraries**

## How to Run in Android Studio
1. Open **Android Studio** → **New Project** → **Empty Views Activity** (Language: **Java**, Package name: `com.example.passwordvault`).
2. Copy the 5 `.java` files into `app/src/main/java/com/example/passwordvault/` and the 2 `.xml` layout files into `app/src/main/res/layout/`.
3. Select an Android Emulator or physical device (with USB Debugging enabled) and click **Run** (`Shift + F10`).

## Academic Context
- **Course:** OOPs with Java Laboratory (`1BAIL306`)
- **Department:** Artificial Intelligence & Machine Learning, DSCE, Bengaluru

> **Note:** XOR + Base64 is used here strictly for educational OOP demonstration. Production apps should use **AES-GCM** (`javax.crypto.Cipher`) with keys stored in the **Android Keystore**.
