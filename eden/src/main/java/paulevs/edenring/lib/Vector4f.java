package paulevs.edenring.lib;

/** The part of org.joml.Vector4f that this mod uses */
public record Vector4f(float x, float y, float z, float w) {
	public Vector4f(float[] v) {
		this(v[0], v[1], v[2], v[3]);
	}
}
