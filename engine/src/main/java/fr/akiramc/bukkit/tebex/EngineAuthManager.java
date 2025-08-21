package fr.akiramc.bukkit.tebex;

import fr.akiramc.bukkit.tebex.auth.AuthManager;
import fr.akiramc.bukkit.tebex.client.TebexHttpClient;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class EngineAuthManager implements AuthManager {
    
    private final TebexHttpClient httpClient;
    
    public EngineAuthManager(TebexHttpClient httpClient) {
        this.httpClient = httpClient;
    }
    
    @Override
    public CompletableFuture<AuthResponse> getAuthUrl(String basketIdent) {
        return getAuthUrl(basketIdent, null);
    }
    
    @Override
    public CompletableFuture<AuthResponse> getAuthUrl(String basketIdent, String returnUrl) {
        Map<String, String> params = new HashMap<>();
        if (returnUrl != null) {
            params.put("return_url", returnUrl);
        }
        
        return httpClient.get("/accounts/{token}/baskets/" + basketIdent + "/auth", params, AuthResponse.class);
    }
    
    @Override
    public CompletableFuture<List<TierInfo>> getTiers() {
        return httpClient.get("/accounts/{token}/tiers", TierInfo[].class)
                .thenApply(Arrays::asList);
    }
}