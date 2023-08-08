package fr.rhodless.bukkit.menu.impl.guild;

import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.button.DisplayButton;
import fr.rhodless.bukkit.menu.impl.ProfileMenu;
import fr.rhodless.bukkit.menu.pagination.reduced.ReducedPaginatedMenu;
import fr.rhodless.bukkit.util.item.Heads;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.shared.API;
import fr.rhodless.shared.guild.Guild;
import fr.rhodless.shared.guild.GuildMember;
import fr.rhodless.shared.profile.Profile;
import fr.rhodless.shared.util.NumberUtils;
import fr.rhodless.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.stream.Collectors;

public class GuildInfoMenu extends ReducedPaginatedMenu {
    private final Guild guild;
    private final Map<UUID, String> usernames;

    public GuildInfoMenu(Guild guild) {
        this.guild = guild;

        if (guild != null) {
            this.usernames = API.getProfileHandler().getUsernames(guild.getMembers().stream().map(GuildMember::getUniqueId).collect(Collectors.toSet()));
        } else {
            this.usernames = new HashMap<>();
        }
    }

    @Override
    public String getPrePaginatedTitle(Player p0) {
        return "Guilde";
    }

    @Override
    public int getGlassColor() {
        return 3;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null || guild == null) {
            return buttons;
        }

        Collection<GuildMember> officers = new ArrayList<>(Collections.singletonList(guild.getLeader()));
        officers.addAll(guild.getOfficers());

        buttons.put(0, new DisplayButton(new ItemBuilder(Material.GOLD_CHESTPLATE).setName("§e§lOfficiers").setLore(
                "§7Les officiers sont les membres de la",
                "§7guilde qui ont le plus de pouvoir après",
                "§7le chef de guilde."
        ).toItemStack()));
        buttons.put(5, new DisplayButton(new ItemBuilder(Material.IRON_CHESTPLATE).setName("§f§lMembres").setLore(
                "§7Les membres sont les joueurs qui",
                "§7font partie de la guilde."
        ).toItemStack()));

        int i = 1;
        for (int j = 1; j < 5; j++) {
            buttons.put(j, Button.placeholder(new ItemStack(Material.AIR)));
        }
        for (GuildMember officer : officers) {
            buttons.put(i++, new GuildMemberButton(usernames.get(officer.getUniqueId()), officer));
        }

        int j = 6;
        for (GuildMember member : guild.getMembers()) {
            if (officers.contains(member)) {
                continue;
            }

            buttons.put(j++, new GuildMemberButton(usernames.get(member.getUniqueId()), member));
        }

        return buttons;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());

        buttons.put(2, new ProfileMenu.ProfileButton(profile, false));
        buttons.put(3, new ProfileMenu.FriendsButton(profile, false));
        buttons.put(4, new ProfileMenu.GuildButton(profile, true));
        buttons.put(5, new ProfileMenu.BlockedPlayersButton(profile, false));
        buttons.put(6, new DisplayButton(new ItemBuilder(Heads.SOON.toItemStack()).setName("§8§lProchainement").setLore(
                "§fCette fonctionnalité n'est toujours pas",
                "§fdisponible, mais elle le sera bientôt."
        ).toItemStack()));

        if (guild == null) {
            buttons.put(22, new EmptyButton());
        } else {
            buttons.put(18, new GuildInfoButton());
        }

        return buttons;
    }

    private static class EmptyButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.BARRIER).setName("§c§lAucune Guilde").setLore(
                    "§cIl semblerait qu'il n'y ai aucune",
                    "§cguilde à afficher"
            ).toItemStack();
        }
    }

    @RequiredArgsConstructor
    private class GuildMemberButton extends Button {
        private final String name;
        private final GuildMember member;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.SKULL_ITEM).setName("§e§l" + name).setDurability(SkullType.PLAYER.ordinal()).setSkullOwner(name).setLore(
                    " ",
                    "§8┃ §7Informations :",
                    " §8» §7Rôle : §a" + member.getRole().getName(),
                    " §8» §7Tag : §a" + (member.getTag().equals("") ? "§cAucun" : member.getTag()),
                    " §8» §7Join : §a" + TimeUtil.formatDate(member.getJoinTime()),
                    " ",
                    "§6§l» §eGuilde : §c" + guild.getName()
            ).toItemStack();
        }
    }

    private class GuildInfoButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.INFO.toItemStack()).setName("§e§l" + guild.getName()).setLore(
                    " ",
                    "§8┃ §7Informations :",
                    " §8» §7Membres : §a" + guild.getMembers().size() + "§8/§a10",
                    " §8» §7Leader : §e" + usernames.get(guild.getLeader().getUniqueId()),
                    " §8» §7Création : §b" + TimeUtil.formatDate(guild.getCreationDate()),
                    " §8» §7Experience : §d" + NumberUtils.coolFormat(guild.getExperience()) + " §5✦",
                    " ",
                    "§6§l» §eGuilde : §c" + guild.getName()
            ).toItemStack();
        }
    }
}
