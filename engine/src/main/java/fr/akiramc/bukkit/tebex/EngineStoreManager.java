package fr.akiramc.bukkit.tebex;

import fr.akiramc.bukkit.tebex.client.TebexHttpClient;
import fr.akiramc.bukkit.tebex.model.Category;
import fr.akiramc.bukkit.tebex.model.Package;
import fr.akiramc.bukkit.tebex.store.StoreManager;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

public class EngineStoreManager implements StoreManager {
    
    private final TebexHttpClient httpClient;
    private final Map<String, Object> cache = new ConcurrentHashMap<>();
    private boolean cacheEnabled = true;
    
    public EngineStoreManager(TebexHttpClient httpClient) {
        this.httpClient = httpClient;
    }
    
    @Override
    public CompletableFuture<StoreInfo> getStoreInfo() {
        String cacheKey = "store_info";
        
        if (cacheEnabled && cache.containsKey(cacheKey)) {
            return CompletableFuture.completedFuture((StoreInfo) cache.get(cacheKey));
        }
        
        return httpClient.get("/accounts/{token}", StoreInfo.class)
                .thenApply(info -> {
                    if (cacheEnabled) {
                        cache.put(cacheKey, info);
                    }
                    return info;
                });
    }
    
    @Override
    public CompletableFuture<List<Category>> getCategories() {
        String cacheKey = "categories";
        
        if (cacheEnabled && cache.containsKey(cacheKey)) {
            return CompletableFuture.completedFuture((List<Category>) cache.get(cacheKey));
        }
        
        return httpClient.get("/accounts/{token}/categories", Category[].class)
                .thenApply(array -> {
                    List<Category> categories = Arrays.asList(array);
                    if (cacheEnabled) {
                        cache.put(cacheKey, categories);
                    }
                    return categories;
                });
    }
    
    @Override
    public CompletableFuture<List<Category>> getCategoriesWithPackages() {
        String cacheKey = "categories_with_packages";
        
        if (cacheEnabled && cache.containsKey(cacheKey)) {
            return CompletableFuture.completedFuture((List<Category>) cache.get(cacheKey));
        }
        
        Map<String, String> params = new HashMap<>();
        params.put("includePackages", "1");
        
        return httpClient.get("/accounts/{token}/categories", params, Category[].class)
                .thenApply(array -> {
                    List<Category> categories = Arrays.asList(array);
                    if (cacheEnabled) {
                        cache.put(cacheKey, categories);
                    }
                    return categories;
                });
    }
    
    @Override
    public CompletableFuture<Category> getCategory(long categoryId) {
        String cacheKey = "category_" + categoryId;
        
        if (cacheEnabled && cache.containsKey(cacheKey)) {
            return CompletableFuture.completedFuture((Category) cache.get(cacheKey));
        }
        
        return httpClient.get("/accounts/{token}/categories/" + categoryId, Category.class)
                .thenApply(category -> {
                    if (cacheEnabled) {
                        cache.put(cacheKey, category);
                    }
                    return category;
                });
    }
    
    @Override
    public CompletableFuture<Category> getCategoryWithPackages(long categoryId) {
        String cacheKey = "category_with_packages_" + categoryId;
        
        if (cacheEnabled && cache.containsKey(cacheKey)) {
            return CompletableFuture.completedFuture((Category) cache.get(cacheKey));
        }
        
        Map<String, String> params = new HashMap<>();
        params.put("includePackages", "1");
        
        return httpClient.get("/accounts/{token}/categories/" + categoryId, params, Category.class)
                .thenApply(category -> {
                    if (cacheEnabled) {
                        cache.put(cacheKey, category);
                    }
                    return category;
                });
    }
    
    @Override
    public CompletableFuture<List<Package>> getPackages() {
        String cacheKey = "packages";
        
        if (cacheEnabled && cache.containsKey(cacheKey)) {
            return CompletableFuture.completedFuture((List<Package>) cache.get(cacheKey));
        }
        
        return httpClient.get("/accounts/{token}/packages", Package[].class)
                .thenApply(array -> {
                    List<Package> packages = Arrays.asList(array);
                    if (cacheEnabled) {
                        cache.put(cacheKey, packages);
                    }
                    return packages;
                });
    }
    
    @Override
    public CompletableFuture<Package> getPackage(long packageId) {
        String cacheKey = "package_" + packageId;
        
        if (cacheEnabled && cache.containsKey(cacheKey)) {
            return CompletableFuture.completedFuture((Package) cache.get(cacheKey));
        }
        
        return httpClient.get("/accounts/{token}/packages/" + packageId, Package.class)
                .thenApply(pkg -> {
                    if (cacheEnabled) {
                        cache.put(cacheKey, pkg);
                    }
                    return pkg;
                });
    }
    
    @Override
    public CompletableFuture<List<Package>> getPackagesByCategory(long categoryId) {
        return getCategoryWithPackages(categoryId)
                .thenApply(category -> {
                    if (category.getPackages() != null) {
                        return category.getPackages();
                    }
                    return new ArrayList<>();
                });
    }
    
    @Override
    public CompletableFuture<Map<String, Object>> getCMSPages() {
        String cacheKey = "cms_pages";
        
        if (cacheEnabled && cache.containsKey(cacheKey)) {
            return CompletableFuture.completedFuture((Map<String, Object>) cache.get(cacheKey));
        }
        
        return httpClient.get("/accounts/{token}/cms-pages", Map.class)
                .thenApply(pages -> {
                    if (cacheEnabled) {
                        cache.put(cacheKey, pages);
                    }
                    return pages;
                });
    }
    
    @Override
    public CompletableFuture<Map<String, Object>> getCMSPage(long pageId) {
        String cacheKey = "cms_page_" + pageId;
        
        if (cacheEnabled && cache.containsKey(cacheKey)) {
            return CompletableFuture.completedFuture((Map<String, Object>) cache.get(cacheKey));
        }
        
        return httpClient.get("/accounts/{token}/cms-pages/" + pageId, Map.class)
                .thenApply(page -> {
                    if (cacheEnabled) {
                        cache.put(cacheKey, page);
                    }
                    return page;
                });
    }
    
    @Override
    public void clearCache() {
        cache.clear();
    }
    
    @Override
    public void setCacheEnabled(boolean enabled) {
        this.cacheEnabled = enabled;
        if (!enabled) {
            clearCache();
        }
    }
    
    @Override
    public boolean isCacheEnabled() {
        return cacheEnabled;
    }
}