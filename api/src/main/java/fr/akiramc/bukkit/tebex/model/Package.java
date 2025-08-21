package fr.akiramc.bukkit.tebex.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;
import java.util.Map;

public class Package {
    
    @SerializedName("id")
    private long id;
    
    @SerializedName("name")
    private String name;
    
    @SerializedName("description")
    private String description;
    
    @SerializedName("type")
    private String type;
    
    @SerializedName("category")
    private Category category;
    
    @SerializedName("base_price")
    private double basePrice;
    
    @SerializedName("sales_tax")
    private double salesTax;
    
    @SerializedName("total_price")
    private double totalPrice;
    
    @SerializedName("currency")
    private String currency;
    
    @SerializedName("discount")
    private double discount;
    
    @SerializedName("image")
    private String image;
    
    @SerializedName("ribbon_text")
    private String ribbonText;
    
    @SerializedName("create_giftcard")
    private boolean createGiftcard;
    
    @SerializedName("show_until")
    private String showUntil;
    
    @SerializedName("gui_item")
    private String guiItem;
    
    @SerializedName("disabled")
    private boolean disabled;
    
    @SerializedName("disable_quantity")
    private boolean disableQuantity;
    
    @SerializedName("custom_price")
    private boolean customPrice;
    
    @SerializedName("choose_quantity")
    private boolean chooseQuantity;
    
    @SerializedName("limit_expires")
    private boolean limitExpires;
    
    @SerializedName("expires_at")
    private String expiresAt;
    
    @SerializedName("min_quantity")
    private int minQuantity;
    
    @SerializedName("is_subscription")
    private boolean isSubscription;
    
    @SerializedName("subscription_interval")
    private String subscriptionInterval;
    
    @SerializedName("subscription_trial_length")
    private int subscriptionTrialLength;
    
    @SerializedName("sort_order")
    private int sortOrder;
    
    @SerializedName("payments")
    private List<Payment> payments;
    
    @SerializedName("custom")
    private Map<String, Object> custom;
    
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public Category getCategory() {
        return category;
    }
    
    public void setCategory(Category category) {
        this.category = category;
    }
    
    public double getBasePrice() {
        return basePrice;
    }
    
    public void setBasePrice(double basePrice) {
        this.basePrice = basePrice;
    }
    
    public double getSalesTax() {
        return salesTax;
    }
    
    public void setSalesTax(double salesTax) {
        this.salesTax = salesTax;
    }
    
    public double getTotalPrice() {
        return totalPrice;
    }
    
    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }
    
    public String getCurrency() {
        return currency;
    }
    
    public void setCurrency(String currency) {
        this.currency = currency;
    }
    
    public double getDiscount() {
        return discount;
    }
    
    public void setDiscount(double discount) {
        this.discount = discount;
    }
    
    public String getImage() {
        return image;
    }
    
    public void setImage(String image) {
        this.image = image;
    }
    
    public String getRibbonText() {
        return ribbonText;
    }
    
    public void setRibbonText(String ribbonText) {
        this.ribbonText = ribbonText;
    }
    
    public boolean isCreateGiftcard() {
        return createGiftcard;
    }
    
    public void setCreateGiftcard(boolean createGiftcard) {
        this.createGiftcard = createGiftcard;
    }
    
    public String getShowUntil() {
        return showUntil;
    }
    
    public void setShowUntil(String showUntil) {
        this.showUntil = showUntil;
    }
    
    public String getGuiItem() {
        return guiItem;
    }
    
    public void setGuiItem(String guiItem) {
        this.guiItem = guiItem;
    }
    
    public boolean isDisabled() {
        return disabled;
    }
    
    public void setDisabled(boolean disabled) {
        this.disabled = disabled;
    }
    
    public boolean isDisableQuantity() {
        return disableQuantity;
    }
    
    public void setDisableQuantity(boolean disableQuantity) {
        this.disableQuantity = disableQuantity;
    }
    
    public boolean isCustomPrice() {
        return customPrice;
    }
    
    public void setCustomPrice(boolean customPrice) {
        this.customPrice = customPrice;
    }
    
    public boolean isChooseQuantity() {
        return chooseQuantity;
    }
    
    public void setChooseQuantity(boolean chooseQuantity) {
        this.chooseQuantity = chooseQuantity;
    }
    
    public boolean isLimitExpires() {
        return limitExpires;
    }
    
    public void setLimitExpires(boolean limitExpires) {
        this.limitExpires = limitExpires;
    }
    
    public String getExpiresAt() {
        return expiresAt;
    }
    
    public void setExpiresAt(String expiresAt) {
        this.expiresAt = expiresAt;
    }
    
    public int getMinQuantity() {
        return minQuantity;
    }
    
    public void setMinQuantity(int minQuantity) {
        this.minQuantity = minQuantity;
    }
    
    public boolean isSubscription() {
        return isSubscription;
    }
    
    public void setSubscription(boolean subscription) {
        isSubscription = subscription;
    }
    
    public String getSubscriptionInterval() {
        return subscriptionInterval;
    }
    
    public void setSubscriptionInterval(String subscriptionInterval) {
        this.subscriptionInterval = subscriptionInterval;
    }
    
    public int getSubscriptionTrialLength() {
        return subscriptionTrialLength;
    }
    
    public void setSubscriptionTrialLength(int subscriptionTrialLength) {
        this.subscriptionTrialLength = subscriptionTrialLength;
    }
    
    public int getSortOrder() {
        return sortOrder;
    }
    
    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }
    
    public List<Payment> getPayments() {
        return payments;
    }
    
    public void setPayments(List<Payment> payments) {
        this.payments = payments;
    }
    
    public Map<String, Object> getCustom() {
        return custom;
    }
    
    public void setCustom(Map<String, Object> custom) {
        this.custom = custom;
    }
    
    public static class Payment {
        @SerializedName("price")
        private double price;
        
        @SerializedName("currency")
        private String currency;
        
        public double getPrice() {
            return price;
        }
        
        public void setPrice(double price) {
            this.price = price;
        }
        
        public String getCurrency() {
            return currency;
        }
        
        public void setCurrency(String currency) {
            this.currency = currency;
        }
    }
}