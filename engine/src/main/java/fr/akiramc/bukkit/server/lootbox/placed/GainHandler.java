package fr.akiramc.bukkit.server.lootbox.placed;

import com.github.retrooper.packetevents.protocol.chat.ChatTypes;
import com.github.retrooper.packetevents.protocol.chat.message.ChatMessageLegacy;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerChatMessage;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.server.lootbox.gain.LootBoxGain;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

class GainHandler {

    private static final LegacyComponentSerializer LEGACY_SERIALIZER = LegacyComponentSerializer.legacySection();
    private static final Component BARS = LEGACY_SERIALIZER.deserialize("§f§m+-------§d§m-------§5§m--------------§d§m-------§f§m-------+");

    private final Player player;
    private final List<LootBoxGain> gains;

    private boolean built = false;
    private Component message = Component.empty();

    public GainHandler(Player player, List<LootBoxGain> gains) {
        this.player = player;
        this.gains = gains;
    }

    public void send() {
        //BukkitAPI.sendMessage(this.player, this.message);

        BukkitAPI.sendPacket(player, new WrapperPlayServerChatMessage(new ChatMessageLegacy(this.message, ChatTypes.CHAT)));

    }

    public void give() {

        if (this.built)
            return;

        this.built = true;

        List<Component> names = new ArrayList<>(this.gains.size());
        if (!gains.isEmpty()) {
            Profile profile = API.getProfileHandler().loadProfile(player.getUniqueId());

            for (LootBoxGain gain : gains) {

                Component name = LEGACY_SERIALIZER.deserialize("  §7■ §f" + gain.getName());
                if (!gain.give(profile)) {
                    name = LEGACY_SERIALIZER.deserialize("  §7■ §c§m" + gain.getFallBackName());
                    LootBoxGain fallBack = gain.fallBack(player);
                    if (fallBack != null && fallBack.give(profile))
                        name = name.appendSpace().append(LEGACY_SERIALIZER.deserialize("§7§o(§f§l" + fallBack.getName() + "§7§o)"));
                }

                names.add(name);
            }
            API.getProfileHandler().saveProfile(profile);
        } else {
            names.add(LEGACY_SERIALIZER.deserialize("  §7■ §cAucun gain n'a été obtenu"));
        }

        Component gains = Component.join(JoinConfiguration.newlines(), names);

        this.message = Component.text()
                .append(BARS)
                .appendNewline()
                .appendNewline()
                .append(LEGACY_SERIALIZER.deserialize(" §8» §d§lGains de LootBox"))
                .appendNewline()
                .append(gains)
                .appendNewline()
                .appendNewline()
                .append(BARS)
                .build();

    }

}
