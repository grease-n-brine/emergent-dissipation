package greasenbrine.affinitybias.structures.entity;

/** Cyclic affinity: same, adjacent, two steps apart, or opposite. */
public enum Family {
    CORAL, 
    GOLD, 
    LEAF, 
    TEAL, 
    BLUE, 
    VIOLET;
    
    private static final double[] INNER = {0.9, 0.35, -0.65, -0.8};
    private static final double[] OUTER = {-0.50, 0.20, -0.35, 0.75};

    public double affinity(Family other, boolean inner) {
        int gap = Math.abs(ordinal() - other.ordinal());
        int separation = Math.min(gap, 6 - gap);
        
        if (inner) {
            return INNER[separation];
        } else {
            return OUTER[separation];
        }
    }
}