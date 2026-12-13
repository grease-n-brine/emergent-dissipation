package greasenbrine.life.rule;

import java.util.Locale;
import java.util.Objects;

public record LifeRule(int birthMask, int survivalMask) {
    public static final LifeRule CONWAY = parse("B3/S23");

    public LifeRule {
        if (birthMask < 0 || birthMask > 0x1FF
                || survivalMask < 0 || survivalMask > 0x1FF) {
            throw new IllegalArgumentException(
                    "Neighbor masks may only cover counts 0 to 8.");
        }
    }

    public boolean next(boolean alive, int neighbors) {
        int mask = alive ? survivalMask : birthMask;
        return (mask & (1 << neighbors)) != 0;
    }

    public String toNotation() {
        return "B" + toDigits(birthMask) + "/S" + toDigits(survivalMask);
    }

    public static LifeRule parse(String notation) {
        Objects.requireNonNull(notation, "notation");
        String[] parts = notation.trim().toUpperCase(Locale.ROOT).split("/");
        if (parts.length != 2
                || !parts[0].startsWith("B")
                || !parts[1].startsWith("S")) {
            throw new IllegalArgumentException(
                    "Rule must be written like B3/S23: " + notation);
        }
        return new LifeRule(
                toMask(parts[0].substring(1)),
                toMask(parts[1].substring(1)));
    }

    private static int toMask(String digits) {
        int mask = 0;
        for (char digit : digits.toCharArray()) {
            if (digit < '0' || digit > '8') {
                throw new IllegalArgumentException(
                        "Neighbor counts must be between 0 and 8: " + digits);
            }
            mask |= 1 << (digit - '0');
        }
        return mask;
    }

    private static String toDigits(int mask) {
        StringBuilder digits = new StringBuilder();
        for (int count = 0; count <= 8; count++) {
            if ((mask & (1 << count)) != 0) {
                digits.append(count);
            }
        }
        return digits.toString();
    }
}
