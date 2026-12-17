# Java File Encryptor

A desktop tool that encrypts and decrypts files with a passphrase. It uses AES-256 in GCM mode, so tampering is detected, and PBKDF2-HMAC-SHA256 to turn the passphrase into a key. Each file gets its own random salt and nonce.

## Project structure

```
java-file-encryptor/
├── pom.xml
├── README.md
└── src/main/java/com/hvs0/fileencryptor/
    ├── FileEncryptor.java      # encryption logic and command-line entry point
    └── FileEncryptorGui.java   # Swing window
```

## Requirements

- JDK 17 or newer (JDK 21 was used for testing)
- Maven 3.6 or newer (optional; the build also works with plain `javac`)

## Build

With Maven (produces `target/java-file-encryptor-1.0.0.jar`):

```sh
mvn clean package
```

Without Maven, compile the sources into an `out` folder:

```sh
mkdir -p out
javac -d out src/main/java/com/hvs0/fileencryptor/*.java
```

## Run

With the jar built by Maven:

```sh
java -jar target/java-file-encryptor-1.0.0.jar
```

Or from the compiled `out` folder:

```sh
java -cp out com.hvs0.fileencryptor.FileEncryptorGui
```

Pick a file, type a passphrase, and press **Encrypt** (writes `file.ext.enc`) or **Decrypt** (removes `.enc`). A wrong passphrase or a changed file shows an error and writes nothing.

The same logic can be used from a terminal, where the passphrase is typed without being echoed:

```sh
java -cp out com.hvs0.fileencryptor.FileEncryptor encrypt secret.txt secret.txt.enc
java -cp out com.hvs0.fileencryptor.FileEncryptor decrypt secret.txt.enc secret.txt
```

Encrypted file layout: `salt (16 bytes) | nonce (12 bytes) | ciphertext and GCM tag`.

## Notes

- The main class is `com.hvs0.fileencryptor.FileEncryptorGui`. It is set in `pom.xml` so the jar starts on its own.
- Standard library only. There are no external dependencies.

## License

No license is granted. All rights are reserved by the author.
