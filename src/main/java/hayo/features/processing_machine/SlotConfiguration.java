package hayo.features.processing_machine;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jspecify.annotations.Nullable;

public record SlotConfiguration(SlotAccess front, SlotAccess left, SlotAccess right, SlotAccess back, SlotAccess top,
                                SlotAccess bottom) {
    public static final Codec<SlotConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance
            .group(
                    SlotAccess.CODEC.fieldOf("front").forGetter(SlotConfiguration::front),
                    SlotAccess.CODEC.fieldOf("left").forGetter(SlotConfiguration::left),
                    SlotAccess.CODEC.fieldOf("right").forGetter(SlotConfiguration::right),
                    SlotAccess.CODEC.fieldOf("back").forGetter(SlotConfiguration::back),
                    SlotAccess.CODEC.fieldOf("top").forGetter(SlotConfiguration::top),
                    SlotAccess.CODEC.fieldOf("bottom").forGetter(SlotConfiguration::bottom)
            )
            .apply(instance, SlotConfiguration::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, SlotConfiguration> STREAM_CODEC = StreamCodec.of(
            (output, value) -> {
                output.writeByte(value.front().ordinal());
                output.writeByte(value.left().ordinal());
                output.writeByte(value.right().ordinal());
                output.writeByte(value.back().ordinal());
                output.writeByte(value.top().ordinal());
                output.writeByte(value.bottom().ordinal());
            },
            input -> new SlotConfiguration(
                    SlotAccess.ofOrdinal(input.readByte()),
                    SlotAccess.ofOrdinal(input.readByte()),
                    SlotAccess.ofOrdinal(input.readByte()),
                    SlotAccess.ofOrdinal(input.readByte()),
                    SlotAccess.ofOrdinal(input.readByte()),
                    SlotAccess.ofOrdinal(input.readByte())
            ));

    public static final SlotConfiguration DEFAULT = new SlotConfiguration(
            SlotAccess.OTHER,
            SlotAccess.OTHER,
            SlotAccess.OTHER,
            SlotAccess.OTHER,
            SlotAccess.INPUT,
            SlotAccess.OUTPUT
    );

    public SlotAccess get(RelativeDirection side) {
        return switch (side) {
            case FRONT -> this.front;
            case LEFT -> this.left;
            case RIGHT -> this.right;
            case BACK -> this.back;
            case TOP -> this.top;
            case BOTTOM -> this.bottom;
        };
    }

    public SlotAccess getRotated(Direction facing, @Nullable Direction side) {
        if (side == Direction.UP) {
            return this.top;
        } else if (side == Direction.DOWN) {
            return this.bottom;
        } else if (side == facing) {
            return this.front;
        } else if (side == facing.getClockWise()) {
            return this.left;
        } else if (side == facing.getCounterClockWise()) {
            return this.right;
        } else if (side == facing.getOpposite()) {
            return this.back;
        }
        return SlotAccess.NONE;
    }

    public SlotConfiguration with(RelativeDirection side, SlotAccess access) {
        return switch (side) {
            case FRONT -> new SlotConfiguration(access, this.left, this.right, this.back, this.top, this.bottom);
            case LEFT -> new SlotConfiguration(this.front, access, this.right, this.back, this.top, this.bottom);
            case RIGHT -> new SlotConfiguration(this.front, this.left, access, this.back, this.top, this.bottom);
            case BACK -> new SlotConfiguration(this.front, this.left, this.right, access, this.top, this.bottom);
            case TOP -> new SlotConfiguration(this.front, this.left, this.right, this.back, access, this.bottom);
            case BOTTOM -> new SlotConfiguration(this.front, this.left, this.right, this.back, this.top, access);
        };
    }
}
