package hayo.features.processing_machine;

import net.minecraft.util.StringRepresentable;

public enum SlotAccess implements StringRepresentable {
    NONE("none"),
    INPUT("input"),
    OUTPUT("output"),
    OTHER("other"),
    INPUT_OUTPUT("input_output"),
    ALL("all");

    public static final StringRepresentable.EnumCodec<SlotAccess> CODEC = StringRepresentable.fromEnum(SlotAccess::values);

    public final String name;

    SlotAccess(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    public static SlotAccess ofOrdinal(int index) {
        return values()[index % values().length];
    }

    public SlotAccess next() {
        return switch (this) {
            case NONE -> INPUT;
            case INPUT -> OUTPUT;
            case OUTPUT -> OTHER;
            case OTHER -> INPUT_OUTPUT;
            case INPUT_OUTPUT -> ALL;
            case ALL -> NONE;
        };
    }

    public SlotAccess previous() {
        return switch (this) {
            case NONE -> ALL;
            case INPUT -> NONE;
            case OUTPUT -> INPUT;
            case OTHER -> OUTPUT;
            case INPUT_OUTPUT -> OTHER;
            case ALL -> INPUT_OUTPUT;
        };
    }
}
