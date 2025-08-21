package fr.akiramc.bukkit.tebex.store;

import fr.akiramc.bukkit.tebex.model.Category;
import fr.akiramc.bukkit.tebex.model.Package;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public interface StoreManager {
    
    CompletableFuture<StoreInfo> getStoreInfo();
    
    CompletableFuture<List<Category>> getCategories();
    
    CompletableFuture<List<Category>> getCategoriesWithPackages();
    
    CompletableFuture<Category> getCategory(long categoryId);
    
    CompletableFuture<Category> getCategoryWithPackages(long categoryId);
    
    CompletableFuture<List<Package>> getPackages();
    
    CompletableFuture<Package> getPackage(long packageId);
    
    CompletableFuture<List<Package>> getPackagesByCategory(long categoryId);
    
    CompletableFuture<Map<String, Object>> getCMSPages();
    
    CompletableFuture<Map<String, Object>> getCMSPage(long pageId);
    
    void clearCache();
    
    void setCacheEnabled(boolean enabled);
    
    boolean isCacheEnabled();
    
    class StoreInfo {
        private long id;
        private String description;
        private String name;
        private String webstoreUrl;
        private String currency;
        private String lang;
        private boolean online;
        private String logo;
        private PlatformInfo platform;
        
        public long getId() {
            return id;
        }
        
        public void setId(long id) {
            this.id = id;
        }
        
        public String getDescription() {
            return description;
        }
        
        public void setDescription(String description) {
            this.description = description;
        }
        
        public String getName() {
            return name;
        }
        
        public void setName(String name) {
            this.name = name;
        }
        
        public String getWebstoreUrl() {
            return webstoreUrl;
        }
        
        public void setWebstoreUrl(String webstoreUrl) {
            this.webstoreUrl = webstoreUrl;
        }
        
        public String getCurrency() {
            return currency;
        }
        
        public void setCurrency(String currency) {
            this.currency = currency;
        }
        
        public String getLang() {
            return lang;
        }
        
        public void setLang(String lang) {
            this.lang = lang;
        }
        
        public boolean isOnline() {
            return online;
        }
        
        public void setOnline(boolean online) {
            this.online = online;
        }
        
        public String getLogo() {
            return logo;
        }
        
        public void setLogo(String logo) {
            this.logo = logo;
        }
        
        public PlatformInfo getPlatform() {
            return platform;
        }
        
        public void setPlatform(PlatformInfo platform) {
            this.platform = platform;
        }
        
        public static class PlatformInfo {
            private String type;
            private String version;
            private String name;
            
            public String getType() {
                return type;
            }
            
            public void setType(String type) {
                this.type = type;
            }
            
            public String getVersion() {
                return version;
            }
            
            public void setVersion(String version) {
                this.version = version;
            }
            
            public String getName() {
                return name;
            }
            
            public void setName(String name) {
                this.name = name;
            }
        }
    }
}