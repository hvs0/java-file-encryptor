# Java File Encryptor

A small command-line tool that encrypts and decrypts files with a passphrase.

- Cipher: AES-256 in GCM mode (authenticated, so tampering is detected).
- Key derivation: PBKDF2-HMAC-SHA256 with a random 16-byte salt per file.
- Nonce: a random 12-byte value per file.
- Standard library only. No external dependencies.

## Requirements

- JDK 17 or newer

## Build

```sh
mkdir -p out
javac -d out src/*.java
```

## Desktop window

```sh
java -cp out FileEncryptorGui
```

Pick a file, type a passphrase, then choose Encrypt or Decrypt.

## Command line

## Usage

Run from a terminal (the passphrase is read without echoing):

```sh
java -cp out FileEncryptor encrypt secret.txt secret.txt.enc
java -cp out FileEncryptor decrypt secret.txt.enc secret.txt
```

If the passphrase is wrong or the file has been changed, decryption fails and
no output file is written.

## File format

```
salt (16 bytes) | nonce (12 bytes) | ciphertext and GCM tag
```

## License

No license is granted. All rights are reserved by the author.
