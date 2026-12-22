package greasenbrine.nonequilibrium.structures.spatial;

import greasenbrine.shared.structures.Position;

public class BiPosition implements Position {
	private double x;
	private double y;

	public BiPosition() {
	}

	public BiPosition(double x, double y) {
		requireFinite(x);
		requireFinite(y);
		this.x = x;
		this.y = y;
	}

	@Override
	public double getX() {
		return x;
	}

	public void setX(double x) {
		requireFinite(x);
		this.x = x;
	}

	@Override
	public double getY() {
		return y;
	}

	public void setY(double y) {
		requireFinite(y);
		this.y = y;
	}

	public void set(double x, double y) {
		requireFinite(x);
		requireFinite(y);
		this.x = x;
		this.y = y;
	}

	@Override
	public double[] getPosition() {
		return new double[]{x, y};
	}

	private static void requireFinite(double coordinate) {
		if (!Double.isFinite(coordinate)) {
			throw new IllegalArgumentException("Coordinates must be finite.");
		}
	}
}