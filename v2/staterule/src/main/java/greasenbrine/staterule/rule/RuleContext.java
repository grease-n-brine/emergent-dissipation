package greasenbrine.staterule.rule;

import greasenbrine.shared.structures.Position;
import greasenbrine.staterule.structures.cell.CellState;

public interface RuleContext {
    boolean hasStateAt(Position position, CellState state);
}
