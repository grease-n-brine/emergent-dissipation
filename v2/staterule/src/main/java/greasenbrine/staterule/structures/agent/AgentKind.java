package greasenbrine.staterule.structures.agent;

import java.util.List;

import greasenbrine.staterule.rule.Rule;
import greasenbrine.staterule.rule.RuleLibrary;

public enum AgentKind {
    LANGTON,
    MIRRORED_LANGTON,
    BUILDER,
    ERASER,
    TURMITE;

    public List<Rule> rules(String turmiteTurns) {
        return switch (this) {
            case LANGTON -> RuleLibrary.langton();
            case MIRRORED_LANGTON -> RuleLibrary.mirroredLangton();
            case BUILDER -> RuleLibrary.builder();
            case ERASER -> RuleLibrary.eraser();
            case TURMITE -> RuleLibrary.turmite(turmiteTurns);
        };
    }
}
