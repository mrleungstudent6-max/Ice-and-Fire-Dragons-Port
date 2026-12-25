package paulevs.edenring.lib;

/** The part of org.joml.Vector3f that this mod uses: JOML comes with the game from 1.19.3 on */
public final class Vector3f {
	public float x, y, z;

	public Vector3f() {}

	public Vector3f(float x, float y, float z) {
		set(x, y, z);
	}

	public float x() {
		return x;
	}

	public float y() {
		return y;
	}

	public float z() {
		return z;
	}

	public Vector3f set(float x, float y, float z) {
		this.x = x;
		this.y = y;
		this.z = z;
		return this;
	}

	public Vector3f add(float x, float y, float z) {
		return set(this.x + x, this.y + y, this.z + z);
	}

	public Vector3f add(Vector3f v) {
		return add(v.x, v.y, v.z);
	}

	public Vector3f mul(float x, float y, float z) {
		return set(this.x * x, this.y * y, this.z * z);
	}

	public Vector3f mul(float f) {
		return mul(f, f, f);
	}

	public Vector3f normalize() {
		return mul(1.0F / (float) Math.sqrt(x * x + y * y + z * z));
	}

	public Vector3f rotate(Quaternionf q) {
		// v + 2w(u × v) + 2u × (u × v)
		float tx = 2 * (q.y * z - q.z * y);
		float ty = 2 * (q.z * x - q.x * z);
		float tz = 2 * (q.x * y - q.y * x);
		return add(q.w * tx + q.y * tz - q.z * ty, q.w * ty + q.z * tx - q.x * tz, q.w * tz + q.x * ty - q.y * tx);
	}
}
