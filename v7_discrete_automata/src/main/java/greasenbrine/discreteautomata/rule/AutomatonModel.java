package greasenbrine.discreteautomata.rule;

public enum AutomatonModel {
    CONWAY("Conway's Game of Life", "B3/S23"), 
    HIGH_LIFE("HighLife", "B36/S23"),
    DAY_AND_NIGHT("Day and Night", "B3678/S34678"),
    SEEDS("Seeds", "B2/S"),
    REPLICATOR("Replicator", "B1357/S1357"),
    MORLEY("Morley", "B368/S245");
    private final String displayName;
    private final LocalRule rule;
    

    AutomatonModel(String displayName, String notation) {
        this.displayName = displayName;
        this.rule = parse(notation);
    }

    public String getDisplayName() {
        return displayName;
    }

    public LocalRule getRule() {
        return rule;
    }

    public LocalRule parse(String notation) {
        String[] parts = notation.split("/");
        return new LocalRule(parts[0].substring(1), parts[1].substring(1));
    }

    @Override
    public String toString() {
        return displayName + " (" + rule.toNotation() + ")";
    }
}