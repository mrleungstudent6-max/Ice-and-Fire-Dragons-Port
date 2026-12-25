package paulevs.edenring.lib;

/** The part of org.joml.Quaternionf that this mod uses */
public final class Quaternionf {
	public float x, y, z, w = 1;

	public Quaternionf setAngleAxis(float angle, float x, float y, float z) {
		float sin = (float) Math.sin(angle * 0.5F);
		this.x = x * sin;
		this.y = y * sin;
		this.z = z * sin;
		this.w = (float) Math.cos(angle * 0.5F);
		return this;
	}

	public Quaternionf rotationY(float angle) {
		return setAngleAxis(angle, 0, 1, 0);
	}

	/** This rotation after one around x */
	public Quaternionf rotateX(float angle) {
		float sin = (float) Math.sin(angle * 0.5F), cos = (float) Math.cos(angle * 0.5F);
		float nx = w * sin + x * cos, ny = y * cos + z * sin, nz = z * cos - y * sin, nw = w * cos - x * sin;
		x = nx;
		y = ny;
		z = nz;
		w = nw;
		return this;
	}
}
