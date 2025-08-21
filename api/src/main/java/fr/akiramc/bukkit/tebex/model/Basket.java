package fr.akiramc.bukkit.tebex.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;
import java.util.Map;

public class Basket {
    
    @SerializedName("ident")
    private String ident;
    
    @SerializedName("complete")
    private boolean complete;
    
    @SerializedName("id")
    private long id;
    
    @SerializedName("country")
    private String country;
    
    @SerializedName("ip")
    private String ip;
    
    @SerializedName("username_id")
    private String usernameId;
    
    @SerializedName("username")
    private String username;
    
    @SerializedName("cancel_url")
    private String cancelUrl;
    
    @SerializedName("complete_url")
    private String completeUrl;
    
    @SerializedName("complete_auto_redirect")
    private boolean completeAutoRedirect;
    
    @SerializedName("base_price")
    private double basePrice;
    
    @SerializedName("sales_tax")
    private double salesTax;
    
    @SerializedName("total_price")
    private double totalPrice;
    
    @SerializedName("currency")
    private String currency;
    
    @SerializedName("packages")
    private List<BasketPackage> packages;
    
    @SerializedName("coupons")
    private List<Coupon> coupons;
    
    @SerializedName("giftcards")
    private List<GiftCard> giftCards;
    
    @SerializedName("creator_code")
    private String creatorCode;
    
    @SerializedName("links")
    private BasketLinks links;
    
    @SerializedName("custom")
    private Map<String, Object> custom;
    
    public String getIdent() {
        return ident;
    }
    
    public void setIdent(String ident) {
        this.ident = ident;
    }
    
    public boolean isComplete() {
        return complete;
    }
    
    public void setComplete(boolean complete) {
        this.complete = complete;
    }
    
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public String getCountry() {
        return country;
    }
    
    public void setCountry(String country) {
        this.country = country;
    }
    
    public String getIp() {
        return ip;
    }
    
    public void setIp(String ip) {
        this.ip = ip;
    }
    
    public String getUsernameId() {
        return usernameId;
    }
    
    public void setUsernameId(String usernameId) {
        this.usernameId = usernameId;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getCancelUrl() {
        return cancelUrl;
    }
    
    public void setCancelUrl(String cancelUrl) {
        this.cancelUrl = cancelUrl;
    }
    
    public String getCompleteUrl() {
        return completeUrl;
    }
    
    public void setCompleteUrl(String completeUrl) {
        this.completeUrl = completeUrl;
    }
    
    public boolean isCompleteAutoRedirect() {
        return completeAutoRedirect;
    }
    
    public void setCompleteAutoRedirect(boolean completeAutoRedirect) {
        this.completeAutoRedirect = completeAutoRedirect;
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
    
    public List<BasketPackage> getPackages() {
        return packages;
    }
    
    public void setPackages(List<BasketPackage> packages) {
        this.packages = packages;
    }
    
    public List<Coupon> getCoupons() {
        return coupons;
    }
    
    public void setCoupons(List<Coupon> coupons) {
        this.coupons = coupons;
    }
    
    public List<GiftCard> getGiftCards() {
        return giftCards;
    }
    
    public void setGiftCards(List<GiftCard> giftCards) {
        this.giftCards = giftCards;
    }
    
    public String getCreatorCode() {
        return creatorCode;
    }
    
    public void setCreatorCode(String creatorCode) {
        this.creatorCode = creatorCode;
    }
    
    public BasketLinks getLinks() {
        return links;
    }
    
    public void setLinks(BasketLinks links) {
        this.links = links;
    }
    
    public Map<String, Object> getCustom() {
        return custom;
    }
    
    public void setCustom(Map<String, Object> custom) {
        this.custom = custom;
    }
    
    public static class BasketLinks {
        @SerializedName("checkout")
        private String checkout;
        
        public String getCheckout() {
            return checkout;
        }
        
        public void setCheckout(String checkout) {
            this.checkout = checkout;
        }
    }
}