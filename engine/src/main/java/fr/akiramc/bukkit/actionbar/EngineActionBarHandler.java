package fr.akiramc.bukkit.actionbar;

import fr.akiramc.bukkit.BukkitEngine;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

public class EngineActionBarHandler implements ActionBarHandler {
    private final BukkitEngine bukkitEngine;

    private final Map<UUID, Queue<ActionBarValue>> actionBarValues = new ConcurrentHashMap<>();

    public EngineActionBarHandler(BukkitEngine bukkitEngine) {
        this.bukkitEngine = bukkitEngine;
    }

    @Override
    public void addActionBarValue(Player player, ActionBarValue actionBarValue) {
        UUID uniqueId = player.getUniqueId();
        if (actionBarValues.containsKey(uniqueId)) {
            Queue<ActionBarValue> values = this.actionBarValues.get(uniqueId);

            values.removeIf(actionBarValue1 -> actionBarValue1.getId().equals(actionBarValue.getId()));
            values.add(actionBarValue);

            actionBarValues.put(uniqueId, values);
        } else {
            actionBarValues.put(uniqueId, new ConcurrentLinkedQueue<>(Collections.singletonList(actionBarValue)));
        }
    }

    @Override
    public void removeActionBarValue(Player player, String id) {
        if (actionBarValues.containsKey(player.getUniqueId())) {
            actionBarValues.get(player.getUniqueId()).removeIf(actionBarValue -> id.equals(actionBarValue.getId()));
        }
    }

    @Override
    public Collection<ActionBarValue> getActionBarValues(Player player) {
        UUID uniqueId = player.getUniqueId();
        if (!actionBarValues.containsKey(uniqueId)) {
            return Collections.emptySet();
        }
        return Collections.unmodifiableCollection(actionBarValues.get(uniqueId));
    }

    @Override
    public String getFinalRender(Player player) {
        if (!actionBarValues.containsKey(player.getUniqueId())) {
            return "";
        }

        List<ActionBarValue> actionBarSorted = new ArrayList<>(this.actionBarValues.get(player.getUniqueId()));
        actionBarSorted.sort(Comparator.comparing(ActionBarValue::getName));

        if (actionBarSorted.isEmpty()) {
            return "";
        }

        StringBuilder stringBuilder = new StringBuilder("§8» ");
        for (ActionBarValue actionBarValue : actionBarSorted) {
            if (!actionBarValue.isPermanent() && System.currentTimeMillis() - actionBarValue.getTime() > 3 * 1000) {
                removeActionBarValue(player, actionBarValue.getId());
                continue;
            }

            if (stringBuilder.toString().length() > 4) {
                stringBuilder.append(" §8┃ ");
            }
            stringBuilder.append("§f");
            if (!actionBarValue.getName().isEmpty()) {
                stringBuilder.append(actionBarValue.getName()).append(": ");
            }
            stringBuilder.append("§f");
            stringBuilder.append(actionBarValue.getValue());
        }

        stringBuilder.append(" §8«");
        return stringBuilder.toString();
    }

    @Override
    public void startActionBarTask() {
        new ActionBarTask(bukkitEngine, this);
    }
}
