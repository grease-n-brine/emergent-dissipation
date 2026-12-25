package greasenbrine.affinitybias.structures.entity;

/** Cyclic affinity: same, adjacent, two steps apart, or opposite. */
public enum Family {
    CORAL, 
    GOLD, 
    LEAF, 
    TEAL, 
    BLUE, 
    VIOLET;
    
    public int separation(Family other) {
        int gap = Math.abs(ordinal() - other.ordinal());
        return Math.min(gap, 6 - gap);
    }
}