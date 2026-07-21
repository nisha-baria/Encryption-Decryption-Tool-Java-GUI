package com.secureapp.crypto;

import com.secureapp.exception.CryptoException;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

public class CryptoUtils {

    private static final int SALT_LEN_BYTES = 16;
    private static final int IV_LEN_BYTES = 12;
    private static final int TAG_LEN_BITS = 128;
    private static final int PBKDF2_ITERATIONS = 120_000;
    private static final int KEY_LEN_BITS = 256;

    private static final byte[] MAGIC_HEADER = new byte[]{'E', 'N', 'C', 'R'};
    private static final byte FORMAT_VERSION = 1;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    public static SecretKey deriveKey(char[] password, byte[] salt) throws CryptoException {
        try {
            PBEKeySpec spec = new PBEKeySpec(password, salt, PBKDF2_ITERATIONS, KEY_LEN_BITS);
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] keyBytes = factory.generateSecret(spec).getEncoded();
            spec.clearPassword();
            return new SecretKeySpec(keyBytes, "AES");
        } catch (Exception e) {
            throw new CryptoException("Failed to derive key from password.", e);
        }
    }

    public static byte[] encryptData(byte[] plaintextBytes, char[] password) throws CryptoException {
        try {
            byte[] salt = new byte[SALT_LEN_BYTES];
            byte[] iv = new byte[IV_LEN_BYTES];
            SECURE_RANDOM.nextBytes(salt);
            SECURE_RANDOM.nextBytes(iv);

            SecretKey key = deriveKey(password, salt);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_LEN_BITS, iv));
            byte[] cipherBytes = cipher.doFinal(plaintextBytes);

            ByteBuffer buffer = ByteBuffer.allocate(
                MAGIC_HEADER.length + 1 + 1 + 1 + salt.length + iv.length + cipherBytes.length
            );
            buffer.put(MAGIC_HEADER);
            buffer.put(FORMAT_VERSION);
            buffer.put((byte) salt.length);
            buffer.put((byte) iv.length);
            buffer.put(salt);
            buffer.put(iv);
            buffer.put(cipherBytes);

            return buffer.array();
        } catch (GeneralSecurityException e) {
            throw new CryptoException("Encryption failed: " + e.getMessage(), e);
        }
    }

    public static byte[] decryptData(byte[] packedData, char[] password) throws CryptoException {
        try {
            if (packedData.length < MAGIC_HEADER.length + 3 + SALT_LEN_BYTES + IV_LEN_BYTES) {
                throw new CryptoException("Invalid payload structure or file too short.");
            }

            ByteBuffer buffer = ByteBuffer.wrap(packedData);
            byte[] magic = new byte[4];
            buffer.get(magic);

            if (!Arrays.equals(magic, MAGIC_HEADER)) {
                throw new CryptoException("Invalid file format header. Data may not be encrypted by this tool.");
            }

            byte version = buffer.get();
            if (version != FORMAT_VERSION) {
                throw new CryptoException("Unsupported payload format version: " + version);
            }

            int saltLen = Byte.toUnsignedInt(buffer.get());
            int ivLen = Byte.toUnsignedInt(buffer.get());

            byte[] salt = new byte[saltLen];
            buffer.get(salt);

            byte[] iv = new byte[ivLen];
            buffer.get(iv);

            byte[] cipherBytes = new byte[buffer.remaining()];
            buffer.get(cipherBytes);

            SecretKey key = deriveKey(password, salt);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_LEN_BITS, iv));

            return cipher.doFinal(cipherBytes);
        } catch (GeneralSecurityException e) {
            throw new CryptoException("Authentication failed: Incorrect password or corrupted data.", e);
        }
    }

    public static String encryptTextToBase64(String plaintext, char[] password) throws CryptoException {
        byte[] plainBytes = plaintext.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        byte[] encryptedBytes = encryptData(plainBytes, password);
        return Base64.getEncoder().encodeToString(encryptedBytes);
    }

    public static String decryptBase64ToText(String base64Ciphertext, char[] password) throws CryptoException {
        try {
            byte[] packedData = Base64.getDecoder().decode(base64Ciphertext.trim());
            byte[] plainBytes = decryptData(packedData, password);
            return new String(plainBytes, java.nio.charset.StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            throw new CryptoException("Input string is not valid Base64 encoded format.");
        }
    }
}