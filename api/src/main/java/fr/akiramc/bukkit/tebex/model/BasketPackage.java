package fr.akiramc.bukkit.tebex.model;

import com.google.gson.annotations.SerializedName;

public class BasketPackage {
    
    @SerializedName("id")
    private long id;
    
    @SerializedName("name")
    private String name;
    
    @SerializedName("quantity")
    private int quantity;
    
    @SerializedName("base_price")
    private double basePrice;
    
    @SerializedName("total_price")
    private double totalPrice;
    
    @SerializedName("in_basket")
    private InBasketPackage inBasket;
    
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
    
    public int getQuantity() {
        return quantity;
    }
    
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
    
    public double getBasePrice() {
        return basePrice;
    }
    
    public void setBasePrice(double basePrice) {
        this.basePrice = basePrice;
    }
    
    public double getTotalPrice() {
        return totalPrice;
    }
    
    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }
    
    public InBasketPackage getInBasket() {
        return inBasket;
    }
    
    public void setInBasket(InBasketPackage inBasket) {
        this.inBasket = inBasket;
    }
    
    public static class InBasketPackage {
        @SerializedName("id")
        private long id;
        
        @SerializedName("basket_id")
        private long basketId;
        
        @SerializedName("package_id")
        private long packageId;
        
        @SerializedName("quantity")
        private int quantity;
        
        @SerializedName("gift_username_id")
        private String giftUsernameId;
        
        @SerializedName("gift_username")
        private String giftUsername;
        
        public long getId() {
            return id;
        }
        
        public void setId(long id) {
            this.id = id;
        }
        
        public long getBasketId() {
            return basketId;
        }
        
        public void setBasketId(long basketId) {
            this.basketId = basketId;
        }
        
        public long getPackageId() {
            return packageId;
        }
        
        public void setPackageId(long packageId) {
            this.packageId = packageId;
        }
        
        public int getQuantity() {
            return quantity;
        }
        
        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }
        
        public String getGiftUsernameId() {
            return giftUsernameId;
        }
        
        public void setGiftUsernameId(String giftUsernameId) {
            this.giftUsernameId = giftUsernameId;
        }
        
        public String getGiftUsername() {
            return giftUsername;
        }
        
        public void setGiftUsername(String giftUsername) {
            this.giftUsername = giftUsername;
        }
    }
}