package greasenbrine.discreteautomata.rule;

public class LocalRule {
    private final String[] birth;
    private final String[] survival;

    public LocalRule(String birth, String survival) {
        this.birth = birth.split("");
        this.survival = survival.split("");
    }

    public boolean next(boolean alive, int neighbors) {
        String[] relevant = alive ? survival : this.birth;

        for (String s : relevant) {
            if (s.equals(Integer.toString(neighbors))) {
                return true;
            }
        }
        return false;
    }

    public String toNotation() {
        return "B" + String.join("", birth) + "/S" + String.join("", survival);
    }
}