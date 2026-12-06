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
        
        return ids;
    }

    public long getId() {
        return id;
    }
}
