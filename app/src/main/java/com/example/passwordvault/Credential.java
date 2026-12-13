package com.example.passwordvault;

public class Credential {
    private int id;
    private String siteName;
    private String username;
    private String encryptedPassword;

    // Constructor for creating a new credential before inserting into SQLite
    public Credential(String siteName, String username, String encryptedPassword) {
        this.siteName = siteName;
        this.username = username;
        this.encryptedPassword = encryptedPassword;
    }

    // Constructor for loading an existing credential from SQLite (includes id)
    public Credential(int id, String siteName, String username, String encryptedPassword) {
        this.id = id;
        this.siteName = siteName;
        this.username = username;
        this.encryptedPassword = encryptedPassword;
    }

    public int getId() {
        return id;
    }

    public String getSiteName() {
        return siteName;
    }

    public String getUsername() {
        return username;
    }

    public String getEncryptedPassword() {
        return encryptedPassword;
    }

    // ArrayAdapter calls toString() to decide what text to show in each ListView row
    @Override
    public String toString() {
        return siteName + " (" + username + ")";
    }
}
