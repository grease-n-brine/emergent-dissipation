package greasenbrine.shared.structures;

public interface Entity {
    default void update() {
    }

    default Position getPosition() {
        return null;
    }

    default long getId() {
        return -1L;
    }
}
