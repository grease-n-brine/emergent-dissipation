package greasenbrine.discreteautomata.rule;

public enum AutomatonModel {
    CONWAY("Conway's Game of Life", "B3/S23"), 
    HIGH_LIFE("HighLife", "B36/S23"),
    DAY_AND_NIGHT("Day and Night", "B3678/S34678"),
    SEEDS("Seeds", "B2/S"),
    REPLICATOR("Replicator", "B1357/S1357"),
    MORLEY("Morley", "B368/S245");
    private final String displayName;
    private final LifeLikeRule rule;
    

    AutomatonModel(String displayName, String notation) {
        this.displayName = displayName;
        this.rule = LifeLikeRule.parse(notation);
    }

    public String getDisplayName() {
        return displayName;
    }

    public LifeLikeRule getRule() {
        return rule;
    }

    @Override
    public String toString() {
        return displayName + " (" + rule.toNotation() + ")";
    }
}