package fr.rhodless.bukkit.effect.entity.navigation;

import com.google.common.collect.Maps;

import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.function.Supplier;
 
public class AStarStorage {

    private final Map<VectorNode, Float> closed = Maps.newHashMap();
    private final Map<VectorNode, Float> open = Maps.newHashMap();

    public Queue<VectorNode> queue = new PriorityQueue<>();

    public void close(VectorNode node) {
        open.remove(node);
        closed.put(node, node.getCost());
    }

    public void open(VectorNode node) {
        queue.offer(node);
        open.put(node, node.getCost());
        closed.remove(node);
    }

    public VectorNode getBestNode() {
        return queue.peek();
    }

    public VectorNode removeBestNode() {
        return queue.poll();
    }

    public boolean shouldExamine(VectorNode neighbour) {
        Float openFloat = open.get(neighbour);
        if (openFloat != null && openFloat > neighbour.getCost()) {
            open.remove(neighbour);
            openFloat = null;
        }

        Float closedFloat = closed.get(neighbour);
        if (closedFloat != null && closedFloat > neighbour.getCost()) {
            closed.remove(neighbour);
            closedFloat = null;
        }

        return closedFloat == null && openFloat == null;
    }

    public static final Supplier<AStarStorage> FACTORY = AStarStorage::new;
}
