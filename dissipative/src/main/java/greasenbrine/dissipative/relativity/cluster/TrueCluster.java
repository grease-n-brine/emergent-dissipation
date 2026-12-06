package greasenbrine.dissipative.relativity.cluster;

import greasenbrine.dissipative.relativity.Cluster;
import greasenbrine.dissipative.structures.Entity;

public class TrueCluster extends Cluster {
    private long id;
    private Entity[] entities;

    @Override
    public Entity[] getEntities() {
        return entities;
    }
}
