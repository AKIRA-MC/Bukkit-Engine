package fr.akiramc.bukkit.tebex.discount;

import fr.akiramc.bukkit.tebex.model.Basket;
import fr.akiramc.bukkit.tebex.model.Coupon;
import fr.akiramc.bukkit.tebex.model.GiftCard;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface DiscountManager {
    
    CompletableFuture<Basket> applyCoupon(String basketIdent, String couponCode);
    
    CompletableFuture<Void> removeCoupon(String basketIdent, long couponId);
    
    CompletableFuture<List<Coupon>> getBasketCoupons(String basketIdent);
    
    CompletableFuture<Basket> applyGiftCard(String basketIdent, String cardCode);
    
    CompletableFuture<Void> removeGiftCard(String basketIdent, long cardId);
    
    CompletableFuture<List<GiftCard>> getBasketGiftCards(String basketIdent);
    
    CompletableFuture<Basket> applyCreatorCode(String basketIdent, String creatorCode);
    
    CompletableFuture<Void> removeCreatorCode(String basketIdent);
    
    CompletableFuture<Boolean> validateCoupon(String couponCode);
    
    CompletableFuture<Boolean> validateGiftCard(String cardCode);
    
    CompletableFuture<Boolean> validateCreatorCode(String creatorCode);
}