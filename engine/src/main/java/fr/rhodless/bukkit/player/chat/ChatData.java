package fr.rhodless.bukkit.player.chat;

public class ChatData {
    private final LimitZone chatLimitZone;
    private final LimitZone commandsLimitZone;

    public ChatData() {
        chatLimitZone = new LimitZone(50);
        commandsLimitZone = new LimitZone(50);
    }

    public LimitZone getChatLimitZone() {
        return chatLimitZone;
    }

    public LimitZone getCommandsLimitZone() {
        return commandsLimitZone;
    }
}