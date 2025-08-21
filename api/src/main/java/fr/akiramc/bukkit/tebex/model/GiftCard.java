package fr.akiramc.bukkit.tebex.model;

import com.google.gson.annotations.SerializedName;

public class GiftCard {
    
    @SerializedName("id")
    private long id;
    
    @SerializedName("code")
    private String code;
    
    @SerializedName("balance")
    private double balance;
    
    @SerializedName("starting_balance")
    private double startingBalance;
    
    @SerializedName("currency")
    private String currency;
    
    @SerializedName("note")
    private String note;
    
    @SerializedName("void")
    private boolean voided;
    
    @SerializedName("expires_at")
    private String expiresAt;
    
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public String getCode() {
        return code;
    }
    
    public void setCode(String code) {
        this.code = code;
    }
    
    public double getBalance() {
        return balance;
    }
    
    public void setBalance(double balance) {
        this.balance = balance;
    }
    
    public double getStartingBalance() {
        return startingBalance;
    }
    
    public void setStartingBalance(double startingBalance) {
        this.startingBalance = startingBalance;
    }
    
    public String getCurrency() {
        return currency;
    }
    
    public void setCurrency(String currency) {
        this.currency = currency;
    }
    
    public String getNote() {
        return note;
    }
    
    public void setNote(String note) {
        this.note = note;
    }
    
    public boolean isVoided() {
        return voided;
    }
    
    public void setVoided(boolean voided) {
        this.voided = voided;
    }
    
    public String getExpiresAt() {
        return expiresAt;
    }
    
    public void setExpiresAt(String expiresAt) {
        this.expiresAt = expiresAt;
    }
}