package greasenbrine.discreteautomata.rule;

public record LocalRule(String birth, String survival) {
    public boolean next(boolean alive, int neighbors) {
        return (alive ? survival : birth).contains(Integer.toString(neighbors));
    }

    public String toNotation() {
        return "B" + birth + "/S" + survival;
    }

    public static LocalRule parse(String notation) {
        String[] parts = notation.split("/");
        return new LocalRule(parts[0].substring(1), parts[1].substring(1));
    }
}