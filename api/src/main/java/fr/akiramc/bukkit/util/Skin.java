package fr.akiramc.bukkit.util;

/**
 * Represents a skin value and signature.
 */
public class Skin {
    private final String value;
    private final String signature;

    public Skin(String value, String signature) {
        this.value = value;
        this.signature = signature;
    }

    public String getValue() {
        return value;
    }

    public String getSignature() {
        return signature;
    }
}
