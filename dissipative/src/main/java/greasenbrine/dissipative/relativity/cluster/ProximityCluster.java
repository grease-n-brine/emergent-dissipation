package greasenbrine.dissipative.relativity.cluster;

import greasenbrine.dissipative.relativity.Cluster;
import greasenbrine.dissipative.structures.Entity;
import greasenbrine.dissipative.structures.entity.Node;
import java.util.ArrayList;
import java.util.List;

public class ProximityCluster extends Cluster {
    private final long id;
    private Entity[] entities;

    public ProximityCluster(long id) {
        this.id = id;
    }   

    @Override
    public Entity[] getEntities() {
        return entities;
    }

    public void setEntities(Entity[] entities) {
        this.entities = entities;
    }

    public long[] returnProximityEntityIDs(Entity e, double radius) {
        if (!(e instanceof Node targetNode) || entities == null || radius < 0) {
            return new long[0];
        }

        if (targetNode.getPosition() == null) {
            return new long[0];
        }

        double targetX = targetNode.getPosition().getX();
        double targetY = targetNode.getPosition().getY();
        double radiusSquared = radius * radius;

        List<Long> matches = new ArrayList<>();
        for (Entity entity : entities) {
            if (!(entity instanceof Node node) || node == targetNode
                    || node.getPosition() == null) {
                continue;
            }

            double dx = node.getPosition().getX() - targetX;
            double dy = node.getPosition().getY() - targetY;
            double distanceSquared = dx * dx + dy * dy;
            if (distanceSquared <= radiusSquared) {
                matches.add(node.getId());
            }
        }

        long[] ids = new long[matches.size()];
        for (int i = 0; i < matches.size(); i++) {
            ids[i] = matches.get(i);
        }

        return ids;
    }

    public long getId() {
        return id;
    }
}
