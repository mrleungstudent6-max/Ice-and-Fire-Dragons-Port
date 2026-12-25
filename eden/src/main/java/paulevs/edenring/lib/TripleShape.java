package paulevs.edenring.lib;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.properties.EnumProperty;

public enum TripleShape implements StringRepresentable {
	TOP("top"),
	MIDDLE("middle"),
	BOTTOM("bottom");

	public static final EnumProperty<TripleShape> PROPERTY = EnumProperty.create("shape", TripleShape.class);
	private final String name;

	TripleShape(String name) {
		this.name = name;
	}

	@Override
	public String getSerializedName() {
		return name;
	}

	@Override
	public String toString() {
		return name;
	}
}
