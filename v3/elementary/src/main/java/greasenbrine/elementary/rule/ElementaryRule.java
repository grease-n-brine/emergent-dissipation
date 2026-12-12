package greasenbrine.elementary.rule;

public record ElementaryRule(int number) {
    public ElementaryRule {
        if (number < 0 || number > 255) {
            throw new IllegalArgumentException("Rule number must be between 0 and 255.");
        }
    }

    public boolean next(boolean left, boolean center, boolean right) {
        int neighborhood = (left ? 4 : 0) | (center ? 2 : 0) | (right ? 1 : 0);
        return ((number >> neighborhood) & 1) == 1;
    }
}
