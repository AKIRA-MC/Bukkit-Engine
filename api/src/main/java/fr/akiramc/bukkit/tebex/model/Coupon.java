package fr.akiramc.bukkit.tebex.model;

import com.google.gson.annotations.SerializedName;

public class Coupon {
    
    @SerializedName("id")
    private long id;
    
    @SerializedName("code")
    private String code;
    
    @SerializedName("discount_type")
    private String discountType;
    
    @SerializedName("discount_amount")
    private double discountAmount;
    
    @SerializedName("discount_percentage")
    private double discountPercentage;
    
    @SerializedName("discount_application_method")
    private int discountApplicationMethod;
    
    @SerializedName("expire_date")
    private String expireDate;
    
    @SerializedName("expire_never")
    private boolean expireNever;
    
    @SerializedName("expire_limit")
    private int expireLimit;
    
    @SerializedName("minimum")
    private double minimum;
    
    @SerializedName("username")
    private String username;
    
    @SerializedName("note")
    private String note;
    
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
    
    public String getDiscountType() {
        return discountType;
    }
    
    public void setDiscountType(String discountType) {
        this.discountType = discountType;
    }
    
    public double getDiscountAmount() {
        return discountAmount;
    }
    
    public void setDiscountAmount(double discountAmount) {
        this.discountAmount = discountAmount;
    }
    
    public double getDiscountPercentage() {
        return discountPercentage;
    }
    
    public void setDiscountPercentage(double discountPercentage) {
        this.discountPercentage = discountPercentage;
    }
    
    public int getDiscountApplicationMethod() {
        return discountApplicationMethod;
    }
    
    public void setDiscountApplicationMethod(int discountApplicationMethod) {
        this.discountApplicationMethod = discountApplicationMethod;
    }
    
    public String getExpireDate() {
        return expireDate;
    }
    
    public void setExpireDate(String expireDate) {
        this.expireDate = expireDate;
    }
    
    public boolean isExpireNever() {
        return expireNever;
    }
    
    public void setExpireNever(boolean expireNever) {
        this.expireNever = expireNever;
    }
    
    public int getExpireLimit() {
        return expireLimit;
    }
    
    public void setExpireLimit(int expireLimit) {
        this.expireLimit = expireLimit;
    }
    
    public double getMinimum() {
        return minimum;
    }
    
    public void setMinimum(double minimum) {
        this.minimum = minimum;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getNote() {
        return note;
    }
    
    public void setNote(String note) {
        this.note = note;
    }
}