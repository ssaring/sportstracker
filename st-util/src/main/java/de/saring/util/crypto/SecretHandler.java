package de.saring.util.crypto;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;

/// Class for lightweight encryption and decryption of secrets (strings) for e.g. storing them somewhere.
/// It does not provide a real secure encryption by using another secret key which needs to be entered by the user on
/// every usage. Instead, it uses some "stable" machine identifier as the encryption key.
/// It's a trade-off between security and usage simplicity. This means, the encrypted secret can't be decrypted by an
/// attacker, when this implementation details and the machine identifier are unknown. When all of them are known by the
/// attacker, it's very easy to decrypt the secret.
public class SecretHandler {
    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int TAG_LENGTH_BIT = 128;
    private static final int IV_LENGTH_BYTE = 12;
    private static final int SALT_LENGTH_BYTE = 16;

    private static String getMachineId() {
        // combine multiple sources for better uniqueness
        // would be better to use the motherboard UUID or CPU ID, but this can't be accessed by plain Java easily
        return System.getProperty("user.name") + ":" + System.getProperty("os.name");
    }

    /// Derive a strong key using PBKDF2.
    private static SecretKey deriveKey(byte[] salt) throws Exception {
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        KeySpec spec = new PBEKeySpec(getMachineId().toCharArray(), salt, 65536, 256);
        return new SecretKeySpec(factory.generateSecret(spec).getEncoded(), "AES");
    }

    /// Encrypts the specified secret and returns the result as Base64 encoded string.
    public static String encrypt(String plainText) throws Exception {
        byte[] salt = new byte[SALT_LENGTH_BYTE];
        byte[] iv = new byte[IV_LENGTH_BYTE];
        SecureRandom random = new SecureRandom();
        random.nextBytes(salt);
        random.nextBytes(iv);

        SecretKey key = deriveKey(salt);
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH_BIT, iv));

        byte[] cipherText = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

        // store as: salt + iv + cipherText
        byte[] combined = new byte[salt.length + iv.length + cipherText.length];
        System.arraycopy(salt, 0, combined, 0, salt.length);
        System.arraycopy(iv, 0, combined, salt.length, iv.length);
        System.arraycopy(cipherText, 0, combined, salt.length + iv.length, cipherText.length);

        return Base64.getEncoder().encodeToString(combined);
    }

    /// Decrypts the specified encrypted Base64-encoded secret and returns it as plain text.
    public static String decrypt(String encryptedBase64) throws Exception {
        byte[] combined = Base64.getDecoder().decode(encryptedBase64);

        byte[] salt = new byte[SALT_LENGTH_BYTE];
        byte[] iv = new byte[IV_LENGTH_BYTE];
        byte[] cipherText = new byte[combined.length - SALT_LENGTH_BYTE - IV_LENGTH_BYTE];

        System.arraycopy(combined, 0, salt, 0, SALT_LENGTH_BYTE);
        System.arraycopy(combined, SALT_LENGTH_BYTE, iv, 0, IV_LENGTH_BYTE);
        System.arraycopy(combined, SALT_LENGTH_BYTE + IV_LENGTH_BYTE, cipherText, 0, cipherText.length);

        SecretKey key = deriveKey(salt);
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH_BIT, iv));

        return new String(cipher.doFinal(cipherText), StandardCharsets.UTF_8);
    }
}