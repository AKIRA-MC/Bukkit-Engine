package fr.akiramc.bukkit.hologram.line;

import com.google.common.base.Strings;

/**
 * Represents a divider line in a hologram
 */
public class DividerLine extends TextLine {
    /**
     * @param length The length of the divider line
     */
    public DividerLine(int length) {
        super(generateDivider(length));
    }

    /**
     * Create a new divider line with a default length of 14
     *
     * @return DividerLine
     */
    public static DividerLine createDefault() {
        return new DividerLine(14);
    }

    /**
     * Generate a divider line
     *
     * @param length The length of the divider line
     * @return The divider line
     */
    private static String generateDivider(int length) {
        StringBuilder builder = new StringBuilder("§8§m-|");
        builder.append(Strings.repeat("-", Math.max(0, length)));
        builder.append("|§8-");
        return builder.toString();
    }

    /**
     * Set the length of the divider line
     *
     * @param length The length of the divider line
     */
    public void setLength(int length) {
        super.setText(generateDivider(length));
    }

    /**
     * Set the text of the line
     *
     * @param text The text of the line
     */
    @Override
    public void setText(String text) {
        throw new UnsupportedOperationException("Divider line text cannot be set");
    }
}
