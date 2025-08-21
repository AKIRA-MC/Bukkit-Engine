package fr.akiramc.bukkit.tebex.client;

public class TebexException extends RuntimeException {
    
    public TebexException(String message) {
        super(message);
    }
    
    public TebexException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public TebexException(Throwable cause) {
        super(cause);
    }
}