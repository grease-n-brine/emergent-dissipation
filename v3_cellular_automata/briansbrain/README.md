# Brian's Brain

> **Project Status: ACTIVE.** Reference implementation for the v3 cellular automata line.

A Java implementation of Brian's Brain, Brian Silverman's three-state cellular automaton. Cells fire, rest, and become ready again, and the grid fills with small spaceships that tear across it at full speed.

The default experiment fires 10% of the cells on a 160 by 100 wrapped grid. Unlike a Life soup, it does not settle into still lifes: every firing cell is forced to rest on the next step, so nothing can stay lit in place, and most of the activity that lasts is moving.

## Quick Start

From the repository root:

```sh
rm -rf /tmp/v3-briansbrain-classes
mkdir -p /tmp/v3-briansbrain-classes
javac -d /tmp/v3-briansbrain-classes $(find shared/src/main/java v3_cellular_automata/briansbrain/src/main/java -name '*.java')
java -cp /tmp/v3-briansbrain-classes:v3_cellular_automata/briansbrain/src/main/resources greasenbrine.briansbrain.BriansBrain
```

With Maven instead:

```sh
mvn -q compile
java -cp shared/target/classes:v3_cellular_automata/briansbrain/target/classes greasenbrine.briansbrain.BriansBrain
```

Click or drag to fire cells. **Pause**, **Step**, **Reset**, and **Clear** sit along the bottom. The launch command needs a graphical session.

## The Rule

Each cell is in one of three states: **ready**, **firing**, or **refractory**. Each cell looks at its eight neighbors and counts how many are firing.

| Current state | Condition | Next state |
|---|---|---|
| Ready | exactly 2 firing neighbors | Firing |
| Ready | any other count | Ready |
| Firing | always | Refractory |
| Refractory | always | Ready |

Only ready cells look at their neighbors. Firing and refractory cells move on no matter what is around them. In the "Generations" notation used by tools like Golly and MCell, the rule is written `/2/3`: no survival, birth on 2, and 3 states.

The model comes from neurons. A neuron fires, then needs time to recover before it can fire again. That forced rest is what makes Brian's Brain so different from Life: a firing cell can never stay firing, so the rule has no still lifes at all.

## Building It Step by Step

### 1. Project Layout

```text
v3_cellular_automata/briansbrain
├── pom.xml
└── src/main
    ├── java/greasenbrine/briansbrain
    │   ├── BriansBrain.java
    │   ├── config/ExperimentConfig.java
    │   ├── rule/BriansBrainRule.java
    │   ├── simulation/world/BoundaryPolicy2D.java
    │   ├── simulation/world/BrainWorld2D.java
    │   ├── structures/cell/CellState.java
    │   └── ui/simulation
    │       ├── GridPanel.java
    │       └── SimulationFrame.java
    └── resources/config/V3-BriansBrain.ini
```

If you have already built the Life module, most of this will look familiar. The real differences are a third cell state and a rule that is a state machine rather than a count lookup.

### 2. The Maven Module

```xml
<parent>
    <groupId>greasenbrine.emergent</groupId>
    <artifactId>emergent-dissipation</artifactId>
    <version>0.1.0-SNAPSHOT</version>
    <relativePath>../../pom.xml</relativePath>
</parent>

<artifactId>emergent-briansbrain-v3</artifactId>
<name>Emergent BriansBrain v3</name>
<packaging>jar</packaging>

<dependencies>
    <dependency>
        <groupId>greasenbrine.emergent</groupId>
        <artifactId>emergent-shared</artifactId>
        <version>${project.version}</version>
    </dependency>
</dependencies>
```

The root `pom.xml` lists it under `<modules>` as `v3_cellular_automata/briansbrain`.

### 3. Three States

With more than two states, a `boolean` no longer fits. An enum keeps the states readable and lets the compiler check that every case is handled:

```java
public enum CellState {
    READY,
    FIRING,
    REFRACTORY
}
```

### 4. The Rule as a State Machine

The rule reads almost exactly like the table above. A switch expression over an enum must cover every constant, so if you ever add a fourth state, this method stops compiling until you decide what it does:

```java
public static CellState next(CellState state, int firingNeighbors) {
    Objects.requireNonNull(state, "state");
    return switch (state) {
        case READY -> firingNeighbors == FIRING_NEIGHBORS_TO_FIRE
                ? CellState.FIRING
                : CellState.READY;
        case FIRING -> CellState.REFRACTORY;
        case REFRACTORY -> CellState.READY;
    };
}
```

`FIRING_NEIGHBORS_TO_FIRE` is 2. It is a named constant because "exactly two" is the whole personality of the rule. With "two or more", the grid ignites and floods.

### 5. The World

The grid is a flat `CellState[]` with two buffers, the same structure as the Life world. Every cell reads the current generation and writes the next one, then the arrays swap:

```java
public void step() {
    for (int y = 0; y < height; y++) {
        for (int x = 0; x < width; x++) {
            int index = index(x, y);
            next[index] = BriansBrainRule.next(current[index], countFiringNeighbors(x, y));
        }
    }
    CellState[] previous = current;
    current = next;
    next = previous;
    generation++;
}
```

The two buffers matter even more here than in Life. If a cell switched from firing to refractory in place, the neighbor counted after it would miss a firing cell, and the "exactly two" test would fail in ways that are hard to spot.

Unlike a `boolean[]`, a fresh `CellState[]` is full of `null`, so the constructor calls `clear()` to set every cell to `READY` before anything reads it:

```java
public void clear() {
    Arrays.fill(current, CellState.READY);
    generation = 0;
}
```

### 6. Counting Firing Neighbors

Only firing neighbors count. Refractory neighbors are invisible to the rule:

```java
private int countFiringNeighbors(int x, int y) {
    int firing = 0;
    for (int dy = -1; dy <= 1; dy++) {
        for (int dx = -1; dx <= 1; dx++) {
            if ((dx != 0 || dy != 0) && isFiringAt(x + dx, y + dy)) {
                firing++;
            }
        }
    }
    return firing;
}

private boolean isFiringAt(int x, int y) {
    if (boundaryPolicy == BoundaryPolicy2D.WRAP) {
        return current[index(Math.floorMod(x, width), Math.floorMod(y, height))]
                == CellState.FIRING;
    }
    return contains(x, y) && current[index(x, y)] == CellState.FIRING;
}
```

`WRAP` turns the grid into a torus. `FIXED` treats everything beyond the edge as permanently ready, so it never fires.

### 7. Seeding

A random start fires a fraction of the cells and leaves the rest ready:

```java
public void randomize(long seed, double density) {
    SplittableRandom random = new SplittableRandom(seed);
    for (int index = 0; index < current.length; index++) {
        current[index] = random.nextDouble() < density
                ? CellState.FIRING
                : CellState.READY;
    }
    generation = 0;
}
```

Keep the density low. At 10%, about one cell in eight fires on the next step. At 50%, most ready cells see more than two firing neighbors, and the firing fraction drops to about 5% in a single step.

### 8. Configuration

Settings come from `V3-BriansBrain.ini`:

```ini
[experiment]
name=V3-BriansBrain
random_seed=7302026

[world]
width=160
height=100
boundary=WRAP

[seed]
density=0.10

[display]
cell_size=6
tick_millis=60
```

`ExperimentConfig` loads it the same way as the Life module: a `config/V3-BriansBrain.ini` in your working directory overrides the packaged file, missing keys fall back to defaults, and density is clamped to the range 0 to 1:

```java
public double getDensity() {
    try {
        double density = Double.parseDouble(properties.getProperty("density").trim());
        return Math.max(0.0, Math.min(1.0, density));
    } catch (NumberFormatException exception) {
        return 0.10;
    }
}
```

### 9. Drawing

Ready cells are the background. Firing cells are dark, and refractory cells are a lighter blue, so each moving pattern shows its own wake:

```java
for (int y = 0; y < world.getHeight(); y++) {
    for (int x = 0; x < world.getWidth(); x++) {
        CellState state = world.getState(x, y);
        if (state == CellState.READY) {
            continue;
        }
        g.setColor(state == CellState.FIRING ? FIRING_COLOR : REFRACTORY_COLOR);
        g.fillRect(x * cellSize, y * cellSize, cellSize, cellSize);
    }
}
```

The mouse only ever fires cells. Drawing a refractory or ready cell by hand is rarely useful, and keeping one brush makes dragging predictable:

```java
private void fire(MouseEvent event) {
    int x = event.getX() / cellSize;
    int y = event.getY() / cellSize;
    if (world.contains(x, y)) {
        world.setState(x, y, CellState.FIRING);
        repaint();
    }
}
```

### 10. The Window, the Clock, and the Entry Point

`SimulationFrame` builds the world, seeds it, and steps it with a Swing timer. The status line shows how many cells are firing and how many are resting:

```java
private void refresh() {
    status.setText("Generation " + world.getGeneration()
            + "   Firing " + world.count(CellState.FIRING)
            + "   Refractory " + world.count(CellState.REFRACTORY));
    gridPanel.repaint();
}
```

The timer fires on Swing's event dispatch thread, so painting, clicking, and stepping take turns and the world needs no locks. The entry point hands off to that thread immediately:

```java
public class BriansBrain {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SimulationFrame frame = new SimulationFrame();
            frame.start();
        });
    }
}
```

## Checking Your Implementation

The smallest spaceship is four cells: two firing cells side by side, with two refractory cells directly behind them.

```text
generation 0     generation 1     generation 2
. . . .          . . . .          . F F .
. . . .          . F F .          . R R .
. F F .          . R R .          . . . .
. R R .          . . . .          . . . .
```

Each step, the two ready cells in front of the firing pair see exactly two firing neighbors and fire. The firing pair becomes refractory, and the old refractory pair goes back to ready. The refractory cells are what stop it from firing backward. The shape moves one cell per generation, the fastest any pattern can travel in a rule that only looks at immediate neighbors.

You can launch one by hand. Pause, fire two adjacent cells, and step: the pair sends a spaceship off in each perpendicular direction, with a growing tangle left behind between them.

On the default settings, the firing count should still be in the hundreds after 1000 generations. If activity dies out quickly, check that firing cells become refractory and not ready.

## Things to Try

| Setting | What to look for |
|---|---|
| `density=0.02` | A sparse start. Activity grows from a few small sparks instead of dying out. |
| `density=0.50` | Too many firing neighbors. The firing fraction falls from 50% to about 5% in one step. |
| `boundary=FIXED` | Spaceships fly off the edge and are gone for good. |
| Pause and draw | Two adjacent firing cells launch two spaceships. |

Brian's Brain is a useful contrast to Life for this project. In Life, a pattern can persist by standing still. Here every firing cell pays for its activity with a forced rest, so a pattern cannot last by holding its cells lit, and the long-lived structures are the ones that keep moving into fresh, ready cells.

## Variable Reference

| Variable | Default | Role |
|---|---:|---|
| `name` | `V3-BriansBrain` | Window title. |
| `random_seed` | `7302026` | Seeds the random start. |
| `width` | `160` | Grid columns. |
| `height` | `100` | Grid rows. |
| `boundary` | `WRAP` | `WRAP` for a torus, `FIXED` for ready cells past the edge. |
| `density` | `0.10` | Fraction of cells firing at the start. |
| `cell_size` | `6` | Pixels per cell. |
| `tick_millis` | `60` | Delay between generations. |
