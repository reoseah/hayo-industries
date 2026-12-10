package hayo.features.processing_machine;

import net.minecraft.util.StringRepresentable;

public enum RelativeDirection implements StringRepresentable {
    FRONT("front"),
    LEFT("left"),
    RIGHT("right"),
    BACK("back"),
    TOP("top"),
    BOTTOM("bottom");

    public final String name;

    RelativeDirection(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}
