# Conway's Game of Life

> **Project Status: ACTIVE.** Reference implementation for the v3 cellular automata line.

A Java implementation of Conway's Game of Life on a finite grid, with a Swing view you can draw on, any rule written in B/S notation, and a handful of classic starting patterns.

The default experiment fills a 160 by 100 wrapped grid with a random soup at 30% density and runs the standard B3/S23 rule. As it runs, the soup burns down into the familiar mix of still lifes, blinkers, and the occasional glider.

## Quick Start

From the repository root:

```sh
rm -rf /tmp/v3-life-classes
mkdir -p /tmp/v3-life-classes
javac -d /tmp/v3-life-classes $(find shared/src/main/java v3/life/src/main/java -name '*.java')
java -cp /tmp/v3-life-classes:v3/life/src/main/resources greasenbrine.life.Life
```

With Maven instead:

```sh
mvn -q compile
java -cp shared/target/classes:v3/life/target/classes greasenbrine.life.Life
```

Click or drag on the grid to toggle cells. **Pause**, **Step**, **Reset**, and **Clear** sit along the bottom. The launch command needs a graphical session.

## The Rule

Every cell is alive or dead and looks at its eight neighbors (the Moore neighborhood). Let $n_t(x)$ be the number of live neighbors of cell $x$ at generation $t$. Conway's rule is:

$$
X_{t+1}(x)=
\begin{cases}
1 & \text{if } n_t(x)=3\\
1 & \text{if } X_t(x)=1 \text{ and } n_t(x)=2\\
0 & \text{otherwise}
\end{cases}
$$

A dead cell with exactly three live neighbors is born. A live cell with two or three survives. Everything else is dead in the next generation.

That rule is usually written **B3/S23**: born on 3, survives on 2 or 3. The notation generalizes to any "life-like" rule, and this implementation accepts all of them.

The one detail that trips people up is that every cell updates **at the same time**. The next generation is computed entirely from the current one. If you update cells in place, the cells you have already changed leak into the neighbor counts of the cells you have not reached yet, and gliders fall apart.

## Building It Step by Step

### 1. Project Layout

```text
v3/life
├── pom.xml
└── src/main
    ├── java/greasenbrine/life
    │   ├── Life.java
    │   ├── config/ExperimentConfig.java
    │   ├── rule/LifeRule.java
    │   ├── simulation/world/BoundaryPolicy2D.java
    │   ├── simulation/world/LifeWorld2D.java
    │   ├── structures/pattern/Pattern.java
    │   └── ui/simulation
    │       ├── GridPanel.java
    │       └── SimulationFrame.java
    └── resources/config/V3-Life.ini
```

The split follows the rest of the repository. `rule` knows how one cell changes. `simulation/world` knows how the whole grid changes. `ui` only draws and forwards clicks. None of the simulation code imports Swing, so you can run it headless for measurements.

### 2. The Maven Module

The module inherits from the root build and depends on the shared structures for `StateSpace`, the small interface every world in the repository implements.

```xml
<parent>
    <groupId>greasenbrine.emergent</groupId>
    <artifactId>emergent-dissipation</artifactId>
    <version>0.1.0-SNAPSHOT</version>
    <relativePath>../../pom.xml</relativePath>
</parent>

<artifactId>emergent-life-v3</artifactId>
<name>Emergent Life v3</name>
<packaging>jar</packaging>

<dependencies>
    <dependency>
        <groupId>greasenbrine.emergent</groupId>
        <artifactId>emergent-shared</artifactId>
        <version>${project.version}</version>
    </dependency>
</dependencies>
```

The root `pom.xml` lists it under `<modules>` as `v3/life`.

### 3. Encoding the Rule

A neighbor count is always between 0 and 8, so a set of counts fits in nine bits. Bit `k` is set when count `k` is in the set. B3/S23 becomes a birth mask with bit 3 set (`0b000001000`) and a survival mask with bits 2 and 3 set (`0b000001100`). Checking a rule is then a single shift and AND, with no lists or branches in the hot loop.

```java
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
```

Parsing turns `"B3/S23"` into those masks. Each digit after `B` or `S` sets one bit:

```java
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
```

`toNotation()` runs the same idea backwards so the window title can show which rule is loaded. An empty side is legal: `B2/S` parses to a survival mask of zero, which is the rule known as Seeds.

### 4. The World and Its Two Buffers

The grid is a flat `boolean[]` indexed by `y * width + x`. A flat array keeps neighboring rows next to each other in memory and avoids allocating a row object per line.

The world keeps **two** arrays. `step()` reads only from `current` and writes only to `next`, then swaps the references. Swapping instead of copying means no allocation per generation, and it guarantees the simultaneous update the rule demands.

```java
public void step() {
    for (int y = 0; y < height; y++) {
        for (int x = 0; x < width; x++) {
            int index = index(x, y);
            next[index] = rule.next(current[index], countNeighbors(x, y));
        }
    }
    boolean[] previous = current;
    current = next;
    next = previous;
    generation++;
}
```

The old `current` becomes the scratch buffer for the next step. Every cell of it gets overwritten on the next call, so there is nothing to clear.

### 5. Counting Neighbors at the Edge

Interior cells are easy. Edge cells need a decision about what lies past the border, and that decision changes the dynamics more than you might expect. The world supports two policies:

```java
public enum BoundaryPolicy2D {
    WRAP,
    FIXED
}
```

`WRAP` glues opposite edges together, so the grid is a torus and a glider that leaves on the right comes back on the left. `FIXED` treats everything outside the grid as permanently dead.

```java
private int countNeighbors(int x, int y) {
    int neighbors = 0;
    for (int dy = -1; dy <= 1; dy++) {
        for (int dx = -1; dx <= 1; dx++) {
            if ((dx != 0 || dy != 0) && isAliveAt(x + dx, y + dy)) {
                neighbors++;
            }
        }
    }
    return neighbors;
}

private boolean isAliveAt(int x, int y) {
    if (boundaryPolicy == BoundaryPolicy2D.WRAP) {
        return current[index(Math.floorMod(x, width), Math.floorMod(y, height))];
    }
    return contains(x, y) && current[index(x, y)];
}
```

Use `Math.floorMod` rather than `%`. In Java, `-1 % 160` is `-1`, while `Math.floorMod(-1, 160)` is `159`, which is the cell you actually want. `contains` comes from the shared `StateSpace` interface and checks every coordinate against the grid extent.

### 6. Seeding the Grid

A random soup is the quickest way to see the rule do something. Seeding the generator from the configuration makes every run repeatable:

```java
public void randomize(long seed, double density) {
    SplittableRandom random = new SplittableRandom(seed);
    for (int index = 0; index < current.length; index++) {
        current[index] = random.nextDouble() < density;
    }
    generation = 0;
}
```

Hand-built patterns are more interesting once you know what to look for. Each pattern is stored the way people share them online, as rows of text with `O` for live cells and `.` for dead ones:

```java
public static final Pattern GLIDER = new Pattern("glider", List.of(
        ".O.",
        "..O",
        "OOO"));

public static final Pattern R_PENTOMINO = new Pattern("r-pentomino", List.of(
        ".OO",
        "OO.",
        ".O."));
```

The `Pattern` record also includes `ACORN` and `GOSPER_GLIDER_GUN`, and `Pattern.named(...)` looks one up by the name used in the configuration file. `stamp` copies a pattern into the grid at an offset, wrapping coordinates so a pattern placed near an edge never throws:

```java
public void stamp(Pattern pattern, int left, int top) {
    for (int row = 0; row < pattern.getHeight(); row++) {
        for (int column = 0; column < pattern.getWidth(); column++) {
            if (pattern.isAlive(column, row)) {
                int x = Math.floorMod(left + column, width);
                int y = Math.floorMod(top + row, height);
                current[index(x, y)] = true;
            }
        }
    }
}
```

### 7. Configuration

Every experiment in the repository reads its settings from an `.ini` file named after the version and model. This one is `V3-Life.ini`:

```ini
[experiment]
name=V3-Life
random_seed=7302026

[world]
width=160
height=100
boundary=WRAP
rule=B3/S23

[seed]
pattern=random
density=0.30

[display]
cell_size=6
tick_millis=60
```

`ExperimentConfig` loads it with `java.util.Properties`. Section headers like `[world]` are only there for people; `Properties` reads them as harmless keys with empty values. If a `config/V3-Life.ini` exists in the directory you launch from, that file wins over the packaged one, so you can try settings without rebuilding:

```java
public ExperimentConfig() {
    properties = new Properties();

    Path overridePath = Paths.get(System.getProperty("user.dir"), "config", FILE_NAME);
    if (Files.isRegularFile(overridePath)) {
        load(overridePath);
    } else {
        loadResource("/config/" + FILE_NAME);
    }

    applyDefaults();
}
```

`applyDefaults` fills in any key you leave out, and each getter falls back to a sensible value instead of failing on a typo:

```java
public BoundaryPolicy2D getBoundaryPolicy() {
    try {
        return BoundaryPolicy2D.valueOf(
                properties.getProperty("boundary").trim().toUpperCase(Locale.ROOT));
    } catch (IllegalArgumentException exception) {
        return BoundaryPolicy2D.WRAP;
    }
}
```

### 8. Drawing the Grid

`GridPanel` paints live cells as filled squares and draws faint grid lines when cells are large enough to see them. It reads from the world and never changes simulation state on its own.

```java
@Override
protected void paintComponent(Graphics graphics) {
    super.paintComponent(graphics);
    Graphics2D g = (Graphics2D) graphics.create();

    g.setColor(ALIVE_COLOR);
    for (int y = 0; y < world.getHeight(); y++) {
        for (int x = 0; x < world.getWidth(); x++) {
            if (world.isAlive(x, y)) {
                g.fillRect(x * cellSize, y * cellSize, cellSize, cellSize);
            }
        }
    }

    if (cellSize >= 5) {
        g.setColor(GRID_COLOR);
        int right = world.getWidth() * cellSize;
        int bottom = world.getHeight() * cellSize;
        for (int x = 0; x <= world.getWidth(); x++) {
            g.drawLine(x * cellSize, 0, x * cellSize, bottom);
        }
        for (int y = 0; y <= world.getHeight(); y++) {
            g.drawLine(0, y * cellSize, right, y * cellSize);
        }
    }

    g.dispose();
}
```

Drawing works like a paint tool. The first click decides whether this stroke adds or removes cells, and dragging keeps doing the same thing. Without that, dragging across a mix of live and dead cells would flip them back and forth.

```java
@Override
public void mousePressed(MouseEvent event) {
    int x = event.getX() / cellSize;
    int y = event.getY() / cellSize;
    if (world.contains(x, y)) {
        paintAlive = !world.isAlive(x, y);
        world.setAlive(x, y, paintAlive);
        repaint();
    }
}
```

### 9. The Window and the Clock

`SimulationFrame` builds the world from the configuration, seeds it, and drives it with a `javax.swing.Timer`:

```java
timer = new Timer(config.getTickMillis(), event -> advance());
timer.setCoalesce(true);
```

A Swing timer fires on the event dispatch thread, the same thread that paints and handles clicks. That is why the world needs no locks: a step, a repaint, and a mouse edit can never run at the same time. `setCoalesce(true)` drops queued ticks if a step runs long, so a slow machine falls behind gracefully instead of piling up work.

```java
private void advance() {
    world.step();
    refresh();
}

private void seed() {
    world.clear();
    if (config.getPattern().equalsIgnoreCase("random")) {
        world.randomize(config.getRandomSeed(), config.getDensity());
        return;
    }
    Pattern pattern = Pattern.named(config.getPattern());
    world.stamp(
            pattern,
            (world.getWidth() - pattern.getWidth()) / 2,
            (world.getHeight() - pattern.getHeight()) / 2);
}
```

### 10. The Entry Point

Swing components must be created on the event dispatch thread, so `main` hands off immediately:

```java
public class Life {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SimulationFrame frame = new SimulationFrame();
            frame.start();
        });
    }
}
```

## Checking Your Implementation

A few behaviors are easy to verify and catch most bugs:

- A **glider** returns to its own shape after 4 generations, shifted one cell down and one cell right.
- The **Gosper glider gun** starts with 36 live cells and has 41 after 30 generations: the gun has returned to its original shape and released one 5-cell glider. Use `boundary=FIXED` and a grid wide enough that the gliders do not wrap back into the gun.
- The **R-pentomino** has five cells and settles at generation 1103 with 116 live cells, provided the grid is large enough that nothing touches the edge. On the default 160 by 100 grid it hits the boundary long before that.

If the glider falls apart, the update is almost certainly happening in place instead of through the second buffer.

## Things to Try

| Setting | What to look for |
|---|---|
| `pattern=gosper-glider-gun` | A stream of gliders. With `WRAP`, they eventually circle around and hit the gun. |
| `pattern=acorn` | Seven cells that take thousands of generations to settle. |
| `rule=B36/S23` | HighLife. Almost identical to Life, but it has a small pattern that copies itself. |
| `rule=B2/S` | Seeds. Nothing survives, yet the grid rarely goes quiet. |
| `rule=B3678/S34678` | Day & Night. Live and dead regions behave symmetrically. |
| `boundary=FIXED` | Gliders die against the wall instead of wrapping. |

## Variable Reference

| Variable | Default | Role |
|---|---:|---|
| `name` | `V3-Life` | Window title. |
| `random_seed` | `7302026` | Seeds the random soup. |
| `width` | `160` | Grid columns. |
| `height` | `100` | Grid rows. |
| `boundary` | `WRAP` | `WRAP` for a torus, `FIXED` for dead cells past the edge. |
| `rule` | `B3/S23` | Any life-like rule in B/S notation. |
| `pattern` | `random` | `random`, `glider`, `r-pentomino`, `acorn`, or `gosper-glider-gun`. |
| `density` | `0.30` | Fraction of live cells in a random soup. |
| `cell_size` | `6` | Pixels per cell. |
| `tick_millis` | `60` | Delay between generations. |
