package greasenbrine.staterule.simulation.scenario;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.SplittableRandom;

import greasenbrine.staterule.config.ExperimentConfig;
import greasenbrine.staterule.motion.MovementDirection2D;
import greasenbrine.staterule.rule.Rule;
import greasenbrine.staterule.simulation.world.DiscreteWorld2D;
import greasenbrine.staterule.structures.agent.Agent;
import greasenbrine.staterule.structures.agent.AgentKind;

public enum Scenario {
    SINGLE_ANT,
    ANT_PAIR,
    MIRROR_PAIR,
    ANT_AND_BUILDER,
    COLONY,
    MIXED_COLONY,
    TURMITE;

    public static Scenario named(String name) {
        Objects.requireNonNull(name, "name");
        return valueOf(name.trim().toUpperCase(Locale.ROOT).replace('-', '_'));
    }

    public Map<Long, AgentKind> populate(DiscreteWorld2D world, ExperimentConfig config) {
        Objects.requireNonNull(world, "world");
        Objects.requireNonNull(config, "config");
        Map<Long, AgentKind> kinds = new LinkedHashMap<>();
        int width = world.getColumnCount();
        int height = world.getRowCount();
        int centerX = width / 2;
        int centerY = height / 2;
        int partnerX = Math.floorMod(centerX + config.getPairDx(), width);
        int partnerY = Math.floorMod(centerY + config.getPairDy(), height);

        switch (this) {
            case SINGLE_ANT -> place(world, kinds, config, AgentKind.LANGTON,
                    centerX, centerY, MovementDirection2D.NORTH);
            case ANT_PAIR -> {
                place(world, kinds, config, AgentKind.LANGTON,
                        centerX, centerY, config.getHeadingA());
                place(world, kinds, config, AgentKind.LANGTON,
                        partnerX, partnerY, config.getHeadingB());
            }
            case MIRROR_PAIR -> {
                place(world, kinds, config, AgentKind.LANGTON,
                        centerX, centerY, config.getHeadingA());
                place(world, kinds, config, AgentKind.MIRRORED_LANGTON,
                        partnerX, partnerY, config.getHeadingB());
            }
            case ANT_AND_BUILDER -> {
                place(world, kinds, config, AgentKind.LANGTON,
                        centerX, centerY, config.getHeadingA());
                place(world, kinds, config, AgentKind.BUILDER,
                        partnerX, partnerY, config.getHeadingB());
            }
            case COLONY -> scatter(world, kinds, config, config.getAgentCount(), 0, 0);
            case MIXED_COLONY -> scatter(world, kinds, config, config.getAgentCount(),
                    config.getBuilderCount(), config.getEraserCount());
            case TURMITE -> place(world, kinds, config, AgentKind.TURMITE,
                    centerX, centerY, MovementDirection2D.NORTH);
        }
        return kinds;
    }

    private static void scatter(
            DiscreteWorld2D world,
            Map<Long, AgentKind> kinds,
            ExperimentConfig config,
            int agents,
            int builders,
            int erasers) {
        SplittableRandom random = new SplittableRandom(config.getRandomSeed());
        MovementDirection2D[] directions = MovementDirection2D.values();
        for (int index = 0; index < agents; index++) {
            AgentKind kind = index < builders
                    ? AgentKind.BUILDER
                    : index < builders + erasers ? AgentKind.ERASER : AgentKind.LANGTON;
            int x = random.nextInt(world.getColumnCount());
            int y = random.nextInt(world.getRowCount());
            place(world, kinds, config, kind, x, y, directions[random.nextInt(directions.length)]);
        }
    }

    private static void place(
            DiscreteWorld2D world,
            Map<Long, AgentKind> kinds,
            ExperimentConfig config,
            AgentKind kind,
            int x,
            int y,
            MovementDirection2D direction) {
        long id = kinds.size() + 1L;
        world.addAgent(new Agent(id, x, y, direction,
                kind.rules(config.getTurns()).toArray(Rule[]::new)));
        kinds.put(id, kind);
    }
}
