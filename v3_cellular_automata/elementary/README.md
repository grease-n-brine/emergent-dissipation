# Elementary Cellular Automata

> **Project Status: ACTIVE.** Reference implementation for the v3 cellular automata line.

A Java implementation of Wolfram's 256 elementary cellular automata: one row of cells, three-cell neighborhoods, and a space-time diagram that scrolls down the window as generations pass.

The default experiment runs Rule 110 on a 401-cell wrapped row, starting from a single live cell at the right edge. The pattern grows to the left and develops moving structures against a periodic background. Collisions between those structures are what Matthew Cook used to prove that Rule 110 is capable of universal computation.

## Quick Start

From the repository root:

```sh
rm -rf /tmp/v3-elementary-classes
mkdir -p /tmp/v3-elementary-classes
javac -d /tmp/v3-elementary-classes $(find shared/src/main/java v3_cellular_automata/elementary/src/main/java -name '*.java')
java -cp /tmp/v3-elementary-classes:v3_cellular_automata/elementary/src/main/resources greasenbrine.elementary.Elementary
```

With Maven instead:

```sh
mvn -q compile
java -cp shared/target/classes:v3_cellular_automata/elementary/target/classes greasenbrine.elementary.Elementary
```

**Pause**, **Step**, and **Reset** sit along the bottom. The launch command needs a graphical session.

## The Rule

The world is a single row. Each cell is 0 or 1, and its next value depends on three cells: its left neighbor $a$, itself $b$, and its right neighbor $c$. Three binary cells have $2^3 = 8$ possible arrangements, and a rule is simply a choice of output for each one. With 8 outputs of one bit each, there are $2^8 = 256$ rules.

Wolfram's numbering reads the neighborhood as a binary number $k = 4a + 2b + c$ and packs the eight outputs into one byte:

$$
\text{rule}=\sum_{k=0}^{7} f(k)\,2^{k}
$$

Here is Rule 30 written out. Read the bottom row right to left as binary and you get $00011110_2 = 30$:

| Neighborhood $abc$ | 111 | 110 | 101 | 100 | 011 | 010 | 001 | 000 |
|---|---|---|---|---|---|---|---|---|
| Next state | 0 | 0 | 0 | 1 | 1 | 1 | 1 | 0 |

The numbering does more than label rules. It means the rule number **is** the lookup table: to find the next state for neighborhood $k$, read bit $k$ of the number.

Drawing each generation as a new row underneath the last one turns time into the vertical axis. That picture is the space-time diagram, and it is the standard way to look at these rules.

## Building It Step by Step

### 1. Project Layout

```text
v3_cellular_automata/elementary
├── pom.xml
└── src/main
    ├── java/greasenbrine/elementary
    │   ├── Elementary.java
    │   ├── config/ExperimentConfig.java
    │   ├── rule/ElementaryRule.java
    │   ├── simulation/history/SpaceTimeHistory.java
    │   ├── simulation/world/BoundaryPolicy1D.java
    │   ├── simulation/world/ElementaryWorld1D.java
    │   └── ui/simulation
    │       ├── SimulationFrame.java
    │       └── SpaceTimePanel.java
    └── resources/config/V3-Elementary.ini
```

The world only knows the current row. Keeping past rows is a separate job, so it lives in `simulation/history`.

### 2. The Maven Module

```xml
<parent>
    <groupId>greasenbrine.emergent</groupId>
    <artifactId>emergent-dissipation</artifactId>
    <version>0.1.0-SNAPSHOT</version>
    <relativePath>../../pom.xml</relativePath>
</parent>

<artifactId>emergent-elementary-v3</artifactId>
<name>Emergent Elementary v3</name>
<packaging>jar</packaging>

<dependencies>
    <dependency>
        <groupId>greasenbrine.emergent</groupId>
        <artifactId>emergent-shared</artifactId>
        <version>${project.version}</version>
    </dependency>
</dependencies>
```

The root `pom.xml` lists it under `<modules>` as `v3_cellular_automata/elementary`.

### 3. The Rule Is a Byte

Because the rule number already is the lookup table, the whole rule fits in a few lines. Build $k$ from the three cells, shift the rule number right by $k$, and look at the lowest bit:

```java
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
```

Try it by hand with Rule 30 and the neighborhood `100`. That is $k = 4$, and bit 4 of 30 ($00011110_2$) is 1, so the cell becomes alive, matching the table above.

### 4. The World

The row is a `boolean[]`. As in any cellular automaton, every cell updates at once, so the world keeps two arrays, writes the next generation into the spare one, and swaps:

```java
public void step() {
    for (int x = 0; x < width; x++) {
        next[x] = rule.next(isAliveAt(x - 1), current[x], isAliveAt(x + 1));
    }
    boolean[] previous = current;
    current = next;
    next = previous;
    generation++;
}
```

Updating in place is a classic bug here. If you overwrite `current[x]` before computing `current[x + 1]`, cell `x + 1` sees its left neighbor from the future.

### 5. What Lies Past the Ends

The two end cells each have a missing neighbor. The boundary policy decides what it is:

```java
public enum BoundaryPolicy1D {
    WRAP,
    FIXED
}
```

```java
private boolean isAliveAt(int x) {
    if (boundaryPolicy == BoundaryPolicy1D.WRAP) {
        return current[Math.floorMod(x, width)];
    }
    return x >= 0 && x < width && current[x];
}
```

`WRAP` joins the row into a ring. `FIXED` treats everything off the ends as 0. `Math.floorMod(-1, width)` returns `width - 1`, which `%` would not.

### 6. Starting Conditions

There are two classic starts. A single live cell shows the rule's "signature" cleanly. A random row shows how the rule behaves on typical input.

```java
public void seedSingle(int x) {
    Arrays.fill(current, false);
    current[x] = true;
    generation = 0;
}

public void randomize(long seed, double density) {
    SplittableRandom random = new SplittableRandom(seed);
    for (int x = 0; x < width; x++) {
        current[x] = random.nextDouble() < density;
    }
    generation = 0;
}
```

Where you put the single cell matters. Rule 30 and Rule 90 grow symmetrically outward, so the center works well. Rule 110 only grows to the left, so starting it in the center wastes half the window. The configuration accepts `start=center`, `start=right`, or `start=random`.

### 7. Remembering Past Rows

The space-time diagram needs the last few hundred rows. A ring buffer stores them in a fixed-size array: once it is full, each new row overwrites the oldest one, and nothing ever has to be shifted or reallocated.

```java
public void record(boolean[] row) {
    int slot = (start + size) % rows.length;
    rows[slot] = row;
    if (size < rows.length) {
        size++;
    } else {
        start = (start + 1) % rows.length;
    }
}

public boolean[] get(int age) {
    if (age < 0 || age >= size) {
        throw new IndexOutOfBoundsException("No row recorded at " + age + ".");
    }
    return rows[(start + age) % rows.length];
}
```

`get(0)` is always the oldest row on screen, which is exactly the order the panel draws in. The world hands out copies through `snapshot()`, so the history never aliases the array the world is about to overwrite:

```java
public boolean[] snapshot() {
    return current.clone();
}
```

### 8. Configuration

Settings come from `V3-Elementary.ini`:

```ini
[experiment]
name=V3-Elementary
random_seed=7302026

[world]
width=401
boundary=WRAP
rule=110

[seed]
start=right
density=0.50

[display]
generations=300
cell_size=2
tick_millis=30
```

`ExperimentConfig` loads it the same way as the Life module: an external `config/V3-Elementary.ini` in your working directory overrides the packaged file, missing keys fall back to defaults, and a bad value falls back rather than crashing. The rule number is clamped to 0 to 255:

```java
public int getRule() {
    return Math.max(0, Math.min(255, getInt("rule", 110, 0)));
}
```

`generations` sets the height of the diagram in rows, which is also the capacity of the history buffer.

### 9. Drawing the Space-Time Diagram

Each recorded row becomes one line of pixels. Older rows are higher up, so once the buffer is full the diagram scrolls upward as new generations arrive at the bottom.

```java
@Override
protected void paintComponent(Graphics graphics) {
    super.paintComponent(graphics);
    Graphics2D g = (Graphics2D) graphics.create();
    g.setColor(ALIVE_COLOR);

    for (int age = 0; age < history.size(); age++) {
        boolean[] row = history.get(age);
        for (int x = 0; x < width; x++) {
            if (row[x]) {
                g.fillRect(x * cellSize, age * cellSize, cellSize, cellSize);
            }
        }
    }

    g.dispose();
}
```

### 10. The Window, the Clock, and the Entry Point

`SimulationFrame` builds the world and history from the configuration and drives them with a Swing timer. Each tick advances one generation and records it:

```java
private void advance() {
    world.step();
    history.record(world.snapshot());
    refresh();
}

private void seed() {
    switch (config.getStart()) {
        case "random" -> world.randomize(config.getRandomSeed(), config.getDensity());
        case "right" -> world.seedSingle(world.getWidth() - 1);
        default -> world.seedSingle(world.getWidth() / 2);
    }
    history.clear();
    history.record(world.snapshot());
}
```

The timer runs on Swing's event dispatch thread, so stepping and painting never overlap and nothing needs a lock. The entry point hands off to that thread right away:

```java
public class Elementary {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SimulationFrame frame = new SimulationFrame();
            frame.start();
        });
    }
}
```

## Checking Your Implementation

Start from a single centered cell with `boundary=FIXED` and compare the first rows:

| Generation | Rule 30 | Rule 90 |
|---:|---|---|
| 0 | `...1...` | `...1...` |
| 1 | `..111..` | `..1.1..` |
| 2 | `.11..1.` | `.1...1.` |
| 3 | `11.1111` | `1.1.1.1` |

The center column of Rule 30 begins `1 1 0 1 1 1 0 0 1 1 0 0`. It looks random for as long as anyone has checked, which is why Rule 30 has been used as a random number generator.

If your Rule 30 comes out mirrored, the neighborhood bits are reversed: the **left** neighbor must carry the weight 4.

## Things to Try

| Setting | What to look for |
|---|---|
| `rule=30`, `start=center` | Ordered on the left, disordered on the right. |
| `rule=90`, `start=center` | A Sierpinski triangle. |
| `rule=110`, `start=random` | Localized structures that move and collide against a periodic background. |
| `rule=184`, `start=random` | Traffic flow. On a wrapped row, the number of live cells never changes. |
| `rule=54`, `start=random` | Another rule with long-lived moving structures. |
| `boundary=FIXED` | Compare edge effects with the wrapped ring. |

The 256 rules are not all different. Mirroring a rule left to right, or swapping 0 and 1, produces an equivalent rule, and the 256 numbers reduce to 88 distinct classes. For example, Rule 30 mirrors to Rule 86.

## Variable Reference

| Variable | Default | Role |
|---|---:|---|
| `name` | `V3-Elementary` | Window title. |
| `random_seed` | `7302026` | Seeds the random row. |
| `width` | `401` | Number of cells in the row. |
| `boundary` | `WRAP` | `WRAP` for a ring, `FIXED` for 0 past the ends. |
| `rule` | `110` | Wolfram rule number, 0 to 255. |
| `start` | `right` | `center`, `right`, or `random`. |
| `density` | `0.50` | Fraction of live cells when `start=random`. |
| `generations` | `300` | Rows kept and drawn in the space-time diagram. |
| `cell_size` | `2` | Pixels per cell. |
| `tick_millis` | `30` | Delay between generations. |
