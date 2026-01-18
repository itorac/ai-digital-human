package com.ai.digital.common.utils;

import lombok.extern.slf4j.Slf4j;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

@Slf4j
public class AESUtil {

    private static final String ALGORITHM = "AES/CTR/NoPadding";
    private static final int KEY_SIZE = 256; // 256 bits
    private static final int NONCE_SIZE_BYTES = 12; // 96 bits

    public static void main(String[] args) throws Exception {
        // 假设这里已经有了一个256位的密钥
        byte[] key = generateFixedKey(KEY_SIZE / 8);

        // 生成Nonce
        byte[] nonce = generateNonce(NONCE_SIZE_BYTES);

        // 明文
        byte[] plainText = "Hello, World!".getBytes();
        byte[] encrypted = encrypt(plainText, key, nonce);
        log.info("Encrypted text: " + Base64.getEncoder().encodeToString(encrypted));

        byte[] decrypted = decrypt(encrypted, key, nonce);
        log.info("Decrypted text: " + new String(decrypted));
    }

    private static byte[] generateFixedKey(int keySize) {
        // 这里只是一个示例，实际中应该使用更安全的方式生成密钥
        byte[] fixedKey = "ThisIsAFixedKeyOf256Bits".getBytes();
        if (fixedKey.length < keySize) {
            throw new IllegalArgumentException("Fixed key is too short for the specified key size.");
        }
        return Arrays.copyOf(fixedKey, keySize);
    }

    private static byte[] generateNonce(int nonceSizeBytes) {
        byte[] nonce = new byte[nonceSizeBytes];
        new SecureRandom().nextBytes(nonce);
        return nonce;
    }

    private static byte[] encrypt(byte[] plainText, byte[] key, byte[] nonce) throws Exception {
        SecretKeySpec keySpec = new SecretKeySpec(key, "AES");
        // CTR模式需要一个计数器，通常使用Nonce
        ByteBuffer nonceBuffer = ByteBuffer.allocate(16); // 16 bytes for counter
        nonceBuffer.put(nonce).putLong(0); // 初始化计数器为0

        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, keySpec, new GCMParameterSpec(128, nonce)); // 使用Nonce

        byte[] encrypted = cipher.doFinal(plainText);
        return encrypted;
    }

    private static byte[] decrypt(byte[] cipherText, byte[] key, byte[] nonce) throws Exception {
        SecretKeySpec keySpec = new SecretKeySpec(key, "AES");
        // 解密时也需要使用相同的Nonce
        ByteBuffer nonceBuffer = ByteBuffer.allocate(16); // 16 bytes for counter
        nonceBuffer.put(nonce).putLong(0); // 初始化计数器为0

        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, keySpec, new GCMParameterSpec(128, nonce)); // 使用Nonce

        byte[] decrypted = cipher.doFinal(cipherText);
        return decrypted;
    }
}