package greasenbrine.conwayengine.simulation.world;

public enum Symbol {
    DEAD("+"),
    ALIVE("o");

    private final String symbol;

    Symbol(String symbol) {
        this.symbol = symbol;
    }

    public String getSymbol() {
        return symbol;
    }
}
