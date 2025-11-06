package com.boutique.util;

import java.util.prefs.Preferences;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

public class LoginPreferences {
    private static final String PREF_USERNAME = "saved_username";
    private static final String PREF_PASSWORD = "saved_password";
    private static final String PREF_KEY = "encryption_key";
    private static final String ALGORITHM = "AES";
    
    private Preferences prefs;
    
    public LoginPreferences() {
        prefs = Preferences.userNodeForPackage(LoginPreferences.class);
    }
    
    public void saveCredentials(String username, String password) {
        try {
            // Get or create encryption key
            SecretKey key = getOrCreateKey();
            
            // Encrypt password
            String encryptedPassword = encrypt(password, key);
            
            // Save credentials
            prefs.put(PREF_USERNAME, username);
            prefs.put(PREF_PASSWORD, encryptedPassword);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public String[] getSavedCredentials() {
        try {
            String username = prefs.get(PREF_USERNAME, null);
            String encryptedPassword = prefs.get(PREF_PASSWORD, null);
            
            if (username != null && encryptedPassword != null) {
                SecretKey key = getOrCreateKey();
                String password = decrypt(encryptedPassword, key);
                return new String[]{username, password};
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public void clearCredentials() {
        prefs.remove(PREF_USERNAME);
        prefs.remove(PREF_PASSWORD);
    }
    
    private SecretKey getOrCreateKey() throws Exception {
        String keyString = prefs.get(PREF_KEY, null);
        
        if (keyString == null) {
            // Generate new key
            KeyGenerator keyGen = KeyGenerator.getInstance(ALGORITHM);
            keyGen.init(128);
            SecretKey key = keyGen.generateKey();
            
            // Save key
            keyString = Base64.getEncoder().encodeToString(key.getEncoded());
            prefs.put(PREF_KEY, keyString);
            
            return key;
        } else {
            // Load existing key
            byte[] keyBytes = Base64.getDecoder().decode(keyString);
            return new SecretKeySpec(keyBytes, ALGORITHM);
        }
    }
    
    private String encrypt(String plainText, SecretKey key) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, key);
        byte[] encryptedBytes = cipher.doFinal(plainText.getBytes());
        return Base64.getEncoder().encodeToString(encryptedBytes);
    }
    
    private String decrypt(String encryptedText, SecretKey key) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, key);
        byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(encryptedText));
        return new String(decryptedBytes);
    }
}