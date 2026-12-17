package com.hvs0.fileencryptor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Encrypts and decrypts files with AES-256 in GCM mode.
 *
 * <p>The key is derived from a passphrase with PBKDF2-HMAC-SHA256. Each file
 * stores its own random salt and nonce, so the same passphrase never produces
 * the same ciphertext twice. The output layout is:
 * {@code salt (16 bytes) | nonce (12 bytes) | ciphertext + GCM tag}.
 */
public final class FileEncryptor {

    private static final int SALT_LENGTH = 16;
    private static final int NONCE_LENGTH = 12;
    private static final int KEY_BITS = 256;
    private static final int TAG_BITS = 128;
    private static final int PBKDF2_ITERATIONS = 310_000;

    private static final SecureRandom RANDOM = new SecureRandom();

    private FileEncryptor() {
    }

    /**
     * Encrypts {@code input} into {@code output} using the given passphrase.
     */
    public static void encrypt(Path input, Path output, char[] passphrase)
            throws IOException, GeneralSecurityException {
        byte[] plain = Files.readAllBytes(input);
        byte[] salt = randomBytes(SALT_LENGTH);
        byte[] nonce = randomBytes(NONCE_LENGTH);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, deriveKey(passphrase, salt),
                new GCMParameterSpec(TAG_BITS, nonce));
        byte[] body = cipher.doFinal(plain);

        byte[] out = new byte[SALT_LENGTH + NONCE_LENGTH + body.length];
        System.arraycopy(salt, 0, out, 0, SALT_LENGTH);
        System.arraycopy(nonce, 0, out, SALT_LENGTH, NONCE_LENGTH);
        System.arraycopy(body, 0, out, SALT_LENGTH + NONCE_LENGTH, body.length);
        Files.write(output, out);
    }

    /**
     * Decrypts {@code input} into {@code output}. Throws
     * {@link java.security.GeneralSecurityException} if the passphrase is wrong
     * or the file was modified.
     */
    public static void decrypt(Path input, Path output, char[] passphrase)
            throws IOException, GeneralSecurityException {
        byte[] data = Files.readAllBytes(input);
        if (data.length < SALT_LENGTH + NONCE_LENGTH + TAG_BITS / 8) {
            throw new GeneralSecurityException("File is too short to be encrypted data");
        }
        byte[] salt = Arrays.copyOfRange(data, 0, SALT_LENGTH);
        byte[] nonce = Arrays.copyOfRange(data, SALT_LENGTH, SALT_LENGTH + NONCE_LENGTH);
        byte[] body = Arrays.copyOfRange(data, SALT_LENGTH + NONCE_LENGTH, data.length);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, deriveKey(passphrase, salt),
                new GCMParameterSpec(TAG_BITS, nonce));
        Files.write(output, cipher.doFinal(body));
    }

    private static SecretKeySpec deriveKey(char[] passphrase, byte[] salt)
            throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(passphrase, salt, PBKDF2_ITERATIONS, KEY_BITS);
        try {
            byte[] keyBytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
            return new SecretKeySpec(keyBytes, "AES");
        } finally {
            spec.clearPassword();
        }
    }

    private static byte[] randomBytes(int length) {
        byte[] bytes = new byte[length];
        RANDOM.nextBytes(bytes);
        return bytes;
    }

    /**
     * Command-line entry point.
     *
     * <pre>
     * java FileEncryptor encrypt &lt;input&gt; &lt;output&gt;
     * java FileEncryptor decrypt &lt;input&gt; &lt;output&gt;
     * </pre>
     * The passphrase is read from the console so it is not stored in shell history.
     */
    public static void main(String[] args) throws Exception {
        if (args.length != 3 || !(args[0].equals("encrypt") || args[0].equals("decrypt"))) {
            System.err.println("Usage: java FileEncryptor encrypt|decrypt <input> <output>");
            System.exit(1);
        }
        java.io.Console console = System.console();
        if (console == null) {
            System.err.println("Run this program from a terminal so the passphrase can be typed safely.");
            System.exit(1);
        }
        char[] passphrase = console.readPassword("Passphrase: ");
        Path in = Path.of(args[1]);
        Path out = Path.of(args[2]);
        try {
            if (args[0].equals("encrypt")) {
                encrypt(in, out, passphrase);
                System.out.println("Encrypted " + in + " -> " + out);
            } else {
                decrypt(in, out, passphrase);
                System.out.println("Decrypted " + in + " -> " + out);
            }
        } catch (GeneralSecurityException e) {
            System.err.println("Failed: " + e.getMessage());
            System.exit(2);
        } finally {
            Arrays.fill(passphrase, '\0');
        }
    }
}
