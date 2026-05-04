package me.utils;

import javax.crypto.*;
import javax.crypto.spec.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.*;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.KeySpec;

public class Main {
    private static final String PASSWORD = "123";
    private static final byte[] SALT = "fixedsalt123".getBytes(StandardCharsets.UTF_8);
    private static final byte[] IV = new byte[16]; // fixed IV for simplicity

    public static void main(String[] args) {
        int numThreads = 4;
        for (int i = 0; i < numThreads; i++) {
            new Thread(new Worker()).start();
        }
    }

    static class Worker implements Runnable {
        @Override
        public void run() {
            try {
                long start = System.nanoTime();
                String content = readFile();
                for (int i = 0; i < 10; i++) {
                    byte[] encrypted = encrypt(content);
                    System.out.println("Thread " + Thread.currentThread().getId() + " iteration " + i + " encrypted size: " + encrypted.length);
                }
                long end = System.nanoTime();
                System.out.println("Thread " + Thread.currentThread().getId() + " took " + (end - start) / 1_000_000.0 + " ms");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        private String readFile() throws IOException {
            InputStream is = getClass().getClassLoader().getResourceAsStream("book.txt");
            if (is == null) {
                throw new IOException("book.txt not found");
            }
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }

        private byte[] encrypt(String content) throws Exception {
            SecretKey key = deriveKey();
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            IvParameterSpec ivSpec = new IvParameterSpec(IV);
            cipher.init(Cipher.ENCRYPT_MODE, key, ivSpec);
            return cipher.doFinal(content.getBytes(StandardCharsets.UTF_8));
        }

        private SecretKey deriveKey() throws NoSuchAlgorithmException, InvalidKeySpecException {
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            KeySpec spec = new PBEKeySpec(PASSWORD.toCharArray(), SALT, 65536, 256);
            SecretKey tmp = factory.generateSecret(spec);
            return new SecretKeySpec(tmp.getEncoded(), "AES");
        }
    }
}