package greasenbrine.dissipative.relativity.cluster;

import greasenbrine.dissipative.relativity.Cluster;
import greasenbrine.dissipative.structures.Entity;
import java.util.Set;

public class TrueCluster extends Cluster {
    private long id;
    private Set<Entity> entities;

    @Override
    public Entity[] getEntities() {
        return entities.toArray(new Entity[0]);
    }
}
