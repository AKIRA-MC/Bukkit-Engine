package fr.akiramc.bukkit.util.schematics.util;

/**
 * Thrown when there is an exception related to data handling.
 */
@SuppressWarnings("unused")
public class DataException extends Exception {

    public DataException(String msg) {
        super(msg);
    }

    public DataException() {
        super();
    }

}