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

    public ArrayList<Long> returnProximityEntityIDs(Entity e, double radius) {
        ArrayList<Long> ids = new ArrayList<>();
        
        return ids;
    }

    public long getId() {
        return id;
    }
}
