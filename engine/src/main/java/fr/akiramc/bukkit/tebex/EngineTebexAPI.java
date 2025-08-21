package fr.akiramc.bukkit.tebex;

import fr.akiramc.bukkit.tebex.auth.AuthManager;
import fr.akiramc.bukkit.tebex.basket.BasketManager;
import fr.akiramc.bukkit.tebex.client.TebexHttpClient;
import fr.akiramc.bukkit.tebex.discount.DiscountManager;
import fr.akiramc.bukkit.tebex.store.StoreManager;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Logger;

public class EngineTebexAPI implements TebexAPI {
    
    private static final Logger LOGGER = Logger.getLogger(EngineTebexAPI.class.getName());
    
    private String webstoreToken;
    private TebexConfig config;
    private TebexHttpClient httpClient;
    private ExecutorService executorService;
    
    private EngineBasketManager basketManager;
    private EngineStoreManager storeManager;
    private EngineAuthManager authManager;
    private EngineDiscountManager discountManager;
    
    private boolean initialized = false;
    
    public EngineTebexAPI() {
        this.config = new TebexConfig();
        this.executorService = Executors.newCachedThreadPool(r -> {
            Thread thread = new Thread(r);
            thread.setName("Tebex-API-Thread");
            thread.setDaemon(true);
            return thread;
        });
    }
    
    @Override
    public void initialize(String webstoreToken) {
        initialize(webstoreToken, new TebexConfig());
    }
    
    @Override
    public void initialize(String webstoreToken, TebexConfig config) {
        if (initialized) {
            throw new IllegalStateException("Tebex API already initialized");
        }
        
        this.webstoreToken = webstoreToken;
        this.config = config;
        this.httpClient = new TebexHttpClient(webstoreToken, config, executorService);
        
        this.basketManager = new EngineBasketManager(httpClient);
        this.storeManager = new EngineStoreManager(httpClient);
        this.authManager = new EngineAuthManager(httpClient);
        this.discountManager = new EngineDiscountManager(httpClient);
        
        this.initialized = true;
        
        if (config.isDebug()) {
            LOGGER.info("Tebex API initialized with token: " + webstoreToken.substring(0, 10) + "...");
        }
    }
    
    @Override
    public BasketManager getBasketManager() {
        ensureInitialized();
        return basketManager;
    }
    
    @Override
    public StoreManager getStoreManager() {
        ensureInitialized();
        return storeManager;
    }
    
    @Override
    public AuthManager getAuthManager() {
        ensureInitialized();
        return authManager;
    }
    
    @Override
    public DiscountManager getDiscountManager() {
        ensureInitialized();
        return discountManager;
    }
    
    @Override
    public String getWebstoreToken() {
        return webstoreToken;
    }
    
    @Override
    public TebexConfig getConfig() {
        return config;
    }
    
    @Override
    public CompletableFuture<Boolean> validateConnection() {
        ensureInitialized();
        return storeManager.getStoreInfo()
                .thenApply(info -> true)
                .exceptionally(throwable -> {
                    LOGGER.severe("Failed to validate Tebex connection: " + throwable.getMessage());
                    return false;
                });
    }
    
    @Override
    public void shutdown() {
        if (!initialized) {
            return;
        }
        
        executorService.shutdown();
        initialized = false;
        
        if (config.isDebug()) {
            LOGGER.info("Tebex API shutdown complete");
        }
    }
    
    private void ensureInitialized() {
        if (!initialized) {
            throw new IllegalStateException("Tebex API not initialized. Call initialize() first.");
        }
    }
}