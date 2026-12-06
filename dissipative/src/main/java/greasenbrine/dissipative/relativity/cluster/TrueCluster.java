package greasenbrine.dissipative.relativity.cluster;

import greasenbrine.dissipative.relativity.Cluster;
import greasenbrine.dissipative.structures.Entity;
import java.util.Map;
import java.util.HashMap;

public class TrueCluster extends Cluster {
    private long id;
    private Map<Long, Entity> members;

    public TrueCluster(long id) {
        this.id = id;
        members = new HashMap<>();
    }

    @Override
    public Entity[] getEntities() {
        return (Entity[]) members.values().toArray(new Entity[0]);
    }
    public void addMember(Entity e) {
        members.put(e.getId(), e);
    }

    public void removeMember(long id) {
        members.remove(id);
    }

    public long getId() {
        return id;
    }

    public boolean isMember(long id) {
        return members.containsKey(id);
    }
}
