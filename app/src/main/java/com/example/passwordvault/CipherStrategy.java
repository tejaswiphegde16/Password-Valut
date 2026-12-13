package com.example.passwordvault;

public interface CipherStrategy {
    String encrypt(String plainText, String key);
    String decrypt(String cipherText, String key);
}
