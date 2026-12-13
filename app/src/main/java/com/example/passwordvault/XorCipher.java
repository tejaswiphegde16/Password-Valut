package com.example.passwordvault;

import android.util.Base64;

public class XorCipher implements CipherStrategy {

    @Override
    public String encrypt(String plainText, String key) {
        try {
            if (plainText == null || key == null || key.isEmpty()) {
                return "";
            }

            byte[] inputBytes = plainText.getBytes("UTF-8");
            byte[] keyBytes = key.getBytes("UTF-8");
            byte[] outputBytes = new byte[inputBytes.length];

            for (int i = 0; i < inputBytes.length; i++) {
                outputBytes[i] = (byte) (inputBytes[i] ^ keyBytes[i % keyBytes.length]);
            }

            return Base64.encodeToString(outputBytes, Base64.NO_WRAP);
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    @Override
    public String decrypt(String cipherText, String key) {
        try {
            if (cipherText == null || key == null || key.isEmpty()) {
                return "";
            }

            byte[] cipherBytes = Base64.decode(cipherText, Base64.NO_WRAP);
            byte[] keyBytes = key.getBytes("UTF-8");
            byte[] outputBytes = new byte[cipherBytes.length];

            for (int i = 0; i < cipherBytes.length; i++) {
                outputBytes[i] = (byte) (cipherBytes[i] ^ keyBytes[i % keyBytes.length]);
            }

            return new String(outputBytes, "UTF-8");
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            return "[Invalid Base64 Data]";
        } catch (Exception e) {
            e.printStackTrace();
            return "[Decryption Error]";
        }
    }
}
