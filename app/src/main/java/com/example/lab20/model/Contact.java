package com.example.lab20.model;

import com.google.gson.annotations.SerializedName;

public class Contact {
    private int id;
    private String name;
    private String phone;
    private String source;
    
    @SerializedName("created_at")
    private String createdAt;

    // IMPORTANT: Constructeur vide pour que Retrofit (GSON) puisse créer l'objet
    public Contact() {
    }

    public Contact(String name, String phone) {
        this.name = name;
        this.phone = phone;
        this.source = "mobile";
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getSource() { return source; }
    public String getCreatedAt() { return createdAt; }

    // Setters (nécessaires pour la désérialisation)
    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setSource(String source) { this.source = source; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
