package greasenbrine.dissipative.relativity.cluster;

import greasenbrine.dissipative.relativity.Cluster;
import greasenbrine.dissipative.structures.Entity;
import java.util.ArrayList; 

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

    public static ArrayList<Long> returnProximityEntityIDs(Entity e, double radius, Entity[] entities) {
        ArrayList<Long> ids = new ArrayList<>();
        double ex = e.getPosition().getX();
        double ey = e.getPosition().getY();
        
        for (Entity entity : entities) {
            if (entity == e) {
                continue;
            }
            double dx = entity.getPosition().getX() - ex;
            double dy = entity.getPosition().getY() - ey;

            if (dx * dx + dy * dy <= radius * radius) {
                ids.add(entity.getId());
            }
        }
        return ids;
    }

    public long getId() {
        return id;
    }
}
