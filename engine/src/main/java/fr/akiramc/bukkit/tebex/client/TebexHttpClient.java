package fr.akiramc.bukkit.tebex.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import fr.akiramc.bukkit.tebex.TebexConfig;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.logging.Level;
import java.util.logging.Logger;

public class TebexHttpClient {
    
    private static final Logger LOGGER = Logger.getLogger(TebexHttpClient.class.getName());
    
    private final String webstoreToken;
    private final TebexConfig config;
    private final ExecutorService executorService;
    private final Gson gson;
    
    public TebexHttpClient(String webstoreToken, TebexConfig config, ExecutorService executorService) {
        this.webstoreToken = webstoreToken;
        this.config = config;
        this.executorService = executorService;
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();
    }
    
    public <T> CompletableFuture<T> get(String endpoint, Class<T> responseClass) {
        return get(endpoint, new HashMap<>(), responseClass);
    }
    
    public <T> CompletableFuture<T> get(String endpoint, Map<String, String> params, Class<T> responseClass) {
        return request("GET", endpoint, params, null, responseClass);
    }
    
    public <T> CompletableFuture<T> post(String endpoint, Object body, Class<T> responseClass) {
        return post(endpoint, new HashMap<>(), body, responseClass);
    }
    
    public <T> CompletableFuture<T> post(String endpoint, Map<String, String> params, Object body, Class<T> responseClass) {
        return request("POST", endpoint, params, body, responseClass);
    }
    
    public <T> CompletableFuture<T> put(String endpoint, Object body, Class<T> responseClass) {
        return put(endpoint, new HashMap<>(), body, responseClass);
    }
    
    public <T> CompletableFuture<T> put(String endpoint, Map<String, String> params, Object body, Class<T> responseClass) {
        return request("PUT", endpoint, params, body, responseClass);
    }
    
    public <T> CompletableFuture<T> patch(String endpoint, Object body, Class<T> responseClass) {
        return patch(endpoint, new HashMap<>(), body, responseClass);
    }
    
    public <T> CompletableFuture<T> patch(String endpoint, Map<String, String> params, Object body, Class<T> responseClass) {
        return request("PATCH", endpoint, params, body, responseClass);
    }
    
    public CompletableFuture<Void> delete(String endpoint) {
        return delete(endpoint, new HashMap<>());
    }
    
    public CompletableFuture<Void> delete(String endpoint, Map<String, String> params) {
        return request("DELETE", endpoint, params, null, Void.class);
    }
    
    private <T> CompletableFuture<T> request(String method, String endpoint, Map<String, String> params, 
                                              Object body, Class<T> responseClass) {
        return CompletableFuture.supplyAsync(() -> {
            int retries = 0;
            Exception lastException = null;
            
            while (retries <= config.getMaxRetries()) {
                try {
                    return executeRequest(method, endpoint, params, body, responseClass);
                } catch (Exception e) {
                    lastException = e;
                    retries++;
                    
                    if (retries <= config.getMaxRetries()) {
                        if (config.isDebug()) {
                            LOGGER.warning("Request failed, retrying... Attempt " + retries + "/" + config.getMaxRetries());
                        }
                        
                        try {
                            Thread.sleep(config.getRetryDelay() * retries);
                        } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                            throw new TebexException("Thread interrupted during retry delay", ie);
                        }
                    }
                }
            }
            
            throw new TebexException("Request failed after " + config.getMaxRetries() + " retries", lastException);
        }, executorService);
    }
    
    private <T> T executeRequest(String method, String endpoint, Map<String, String> params, 
                                  Object body, Class<T> responseClass) throws Exception {
        
        String urlString = buildUrl(endpoint, params);
        
        if (config.isDebug()) {
            LOGGER.info("Executing " + method + " request to: " + urlString);
            if (body != null) {
                LOGGER.info("Request body: " + gson.toJson(body));
            }
        }
        
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        
        try {
            connection.setRequestMethod(method);
            connection.setConnectTimeout(config.getConnectionTimeout());
            connection.setReadTimeout(config.getReadTimeout());
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "Tebex-Java-Client/1.0");
            
            // L'API Headless utilise Basic Auth avec le token comme mot de passe
            String auth = webstoreToken + ":";
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes(StandardCharsets.UTF_8));
            connection.setRequestProperty("Authorization", "Basic " + encodedAuth);
            
            if (body != null) {
                connection.setDoOutput(true);
                String jsonBody = body instanceof String ? (String) body : gson.toJson(body);
                
                try (OutputStream os = connection.getOutputStream()) {
                    byte[] input = jsonBody.getBytes(StandardCharsets.UTF_8);
                    os.write(input, 0, input.length);
                }
            }
            
            int responseCode = connection.getResponseCode();
            
            if (config.isDebug()) {
                LOGGER.info("Response code: " + responseCode);
            }
            
            if (responseCode >= 200 && responseCode < 300) {
                if (responseClass == Void.class || responseClass == void.class) {
                    return null;
                }
                
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                    
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    
                    String responseBody = response.toString();
                    
                    if (config.isDebug()) {
                        LOGGER.info("Response: " + responseBody);
                    }
                    
                    if (responseBody.isEmpty()) {
                        return null;
                    }
                    
                    JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);
                    if (jsonResponse.has("data")) {
                        JsonElement dataElement = jsonResponse.get("data");
                        
                        // Fix pour les tableaux vides dans la réponse
                        if (dataElement.isJsonObject()) {
                            JsonObject dataObject = dataElement.getAsJsonObject();
                            
                            // Si links est un tableau vide, le remplacer par null
                            if (dataObject.has("links")) {
                                JsonElement linksElement = dataObject.get("links");
                                if (linksElement.isJsonArray() && linksElement.getAsJsonArray().size() == 0) {
                                    dataObject.remove("links");
                                }
                            }
                        }
                        
                        return gson.fromJson(dataElement, responseClass);
                    } else {
                        return gson.fromJson(responseBody, responseClass);
                    }
                }
            } else {
                String errorMessage = "HTTP " + responseCode;
                
                InputStream errorStream = connection.getErrorStream();
                if (errorStream == null) {
                    errorStream = connection.getInputStream();
                }
                
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(errorStream, StandardCharsets.UTF_8))) {
                    
                    StringBuilder errorResponse = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        errorResponse.append(line);
                    }
                    
                    String errorBody = errorResponse.toString();
                    
                    if (config.isDebug()) {
                        LOGGER.warning("Error response body: " + errorBody);
                    }
                    
                    if (!errorBody.isEmpty()) {
                        errorMessage += ": " + errorBody;
                        
                        try {
                            JsonObject errorJson = gson.fromJson(errorBody, JsonObject.class);
                            if (errorJson.has("message")) {
                                errorMessage = errorJson.get("message").getAsString();
                            } else if (errorJson.has("error")) {
                                errorMessage = errorJson.get("error").getAsString();
                            }
                        } catch (Exception ignored) {
                        }
                    }
                }
                
                throw new TebexException("Request failed: " + errorMessage);
            }
            
        } finally {
            connection.disconnect();
        }
    }
    
    private String buildUrl(String endpoint, Map<String, String> params) {
        String baseUrl = config.getBaseUrl();
        
        if (!endpoint.startsWith("/")) {
            endpoint = "/" + endpoint;
        }
        
        // L'API Headless utilise le token dans l'URL
        String fullEndpoint = endpoint.replace("{token}", webstoreToken);
        
        StringBuilder urlBuilder = new StringBuilder(baseUrl).append(fullEndpoint);
        
        if (!params.isEmpty()) {
            urlBuilder.append("?");
            params.forEach((key, value) -> {
                urlBuilder.append(key).append("=").append(value).append("&");
            });
            urlBuilder.setLength(urlBuilder.length() - 1);
        }
        
        return urlBuilder.toString();
    }
}