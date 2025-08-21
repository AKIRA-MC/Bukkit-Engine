package fr.akiramc.bukkit.tebex;

public class TebexConfig {
    
    private String baseUrl = "https://headless.tebex.io/api";
    private int connectionTimeout = 10000;
    private int readTimeout = 30000;
    private boolean debug = false;
    private int maxRetries = 3;
    private long retryDelay = 1000;
    
    public TebexConfig() {
    }
    
    public String getBaseUrl() {
        return baseUrl;
    }
    
    public TebexConfig setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
        return this;
    }
    
    public int getConnectionTimeout() {
        return connectionTimeout;
    }
    
    public TebexConfig setConnectionTimeout(int connectionTimeout) {
        this.connectionTimeout = connectionTimeout;
        return this;
    }
    
    public int getReadTimeout() {
        return readTimeout;
    }
    
    public TebexConfig setReadTimeout(int readTimeout) {
        this.readTimeout = readTimeout;
        return this;
    }
    
    public boolean isDebug() {
        return debug;
    }
    
    public TebexConfig setDebug(boolean debug) {
        this.debug = debug;
        return this;
    }
    
    public int getMaxRetries() {
        return maxRetries;
    }
    
    public TebexConfig setMaxRetries(int maxRetries) {
        this.maxRetries = maxRetries;
        return this;
    }
    
    public long getRetryDelay() {
        return retryDelay;
    }
    
    public TebexConfig setRetryDelay(long retryDelay) {
        this.retryDelay = retryDelay;
        return this;
    }
}