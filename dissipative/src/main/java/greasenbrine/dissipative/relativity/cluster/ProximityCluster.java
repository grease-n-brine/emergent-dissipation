package greasenbrine.dissipative.relativity.cluster;

import greasenbrine.dissipative.relativity.Cluster;
import greasenbrine.dissipative.structures.Entity;

public class ProximityCluster extends Cluster {
    private final long id;
    private Entity[] entities;

    @Override
    public Entity[] getEntities() {
        return entities;
    }
}
