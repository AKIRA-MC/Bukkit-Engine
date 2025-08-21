package fr.akiramc.bukkit.tebex.auth;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface AuthManager {
    
    CompletableFuture<AuthResponse> getAuthUrl(String basketIdent);
    
    CompletableFuture<AuthResponse> getAuthUrl(String basketIdent, String returnUrl);
    
    CompletableFuture<List<TierInfo>> getTiers();
    
    class AuthResponse {
        private String url;
        private List<AccountType> types;
        
        public String getUrl() {
            return url;
        }
        
        public void setUrl(String url) {
            this.url = url;
        }
        
        public List<AccountType> getTypes() {
            return types;
        }
        
        public void setTypes(List<AccountType> types) {
            this.types = types;
        }
        
        public static class AccountType {
            private String name;
            private String description;
            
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
        }
    }
    
    class TierInfo {
        private long id;
        private String name;
        private double totalSpend;
        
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
        
        public double getTotalSpend() {
            return totalSpend;
        }
        
        public void setTotalSpend(double totalSpend) {
            this.totalSpend = totalSpend;
        }
    }
}