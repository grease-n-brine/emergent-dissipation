package greasenbrine.life.structures.pattern;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

public record Pattern(String name, List<String> rows) {
    public static final Pattern GLIDER = new Pattern("glider", List.of(
            ".O.",
            "..O",
            "OOO"));

    public static final Pattern R_PENTOMINO = new Pattern("r-pentomino", List.of(
            ".OO",
            "OO.",
            ".O."));

    public static final Pattern ACORN = new Pattern("acorn", List.of(
            ".O.....",
            "...O...",
            "OO..OOO"));

    public static final Pattern GOSPER_GLIDER_GUN = new Pattern("gosper-glider-gun", List.of(
            "........................O...........",
            "......................O.O...........",
            "............OO......OO............OO",
            "...........O...O....OO............OO",
            "OO........O.....O...OO..............",
            "OO........O...O.OO....O.O...........",
            "..........O.....O.......O...........",
            "...........O...O....................",
            "............OO......................"));

    public Pattern {
        Objects.requireNonNull(name, "name");
        rows = List.copyOf(rows);
    }

    public static Pattern named(String name) {
        return switch (name.trim().toLowerCase(Locale.ROOT)) {
            case "glider" -> GLIDER;
            case "r-pentomino" -> R_PENTOMINO;
            case "acorn" -> ACORN;
            case "gosper-glider-gun" -> GOSPER_GLIDER_GUN;
            default -> throw new IllegalArgumentException("Unknown pattern: " + name);
        };
    }

    public int getWidth() {
        int width = 0;
        for (String row : rows) {
            width = Math.max(width, row.length());
        }
        return width;
    }

    public int getHeight() {
        return rows.size();
    }

    public boolean isAlive(int column, int row) {
        String line = rows.get(row);
        return column < line.length() && line.charAt(column) == 'O';
    }
}
