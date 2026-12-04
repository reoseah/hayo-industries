package hayo.features.advancements;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import org.joml.Vector2f;

import java.util.List;
import java.util.Optional;

public record HayoAdvancementData(boolean alwaysVisible, List<Identifier> additionalParents, Optional<Vector2f> position,
                                  Optional<HayoTooltipComponent> tooltipComponent) {
    private static final MapCodec<Vector2f> POSITION_CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(
                    Codec.FLOAT.fieldOf("x").forGetter(Vector2f::x),
                    Codec.FLOAT.fieldOf("y").forGetter(Vector2f::y)
            )
            .apply(instance, Vector2f::new)
    );
    public static final MapCodec<HayoAdvancementData> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(
                    Codec.BOOL.fieldOf("hayo:always_visible").orElse(false).forGetter(HayoAdvancementData::alwaysVisible),
                    Identifier.CODEC.listOf().fieldOf("hayo:additional_parents").orElse(List.of()).forGetter(HayoAdvancementData::additionalParents),
                    POSITION_CODEC.codec().optionalFieldOf("hayo:position").forGetter(HayoAdvancementData::position),
                    HayoTooltipComponent.DISPATCH_CODEC.codec().optionalFieldOf("hayo:tooltip_component").forGetter(HayoAdvancementData::tooltipComponent)
            )
            .apply(instance, HayoAdvancementData::new)
    );

    private static final StreamCodec<RegistryFriendlyByteBuf, Vector2f> POSITION_STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT,
            Vector2f::x,
            ByteBufCodecs.FLOAT,
            Vector2f::y,
            Vector2f::new
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, HayoAdvancementData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL,
            HayoAdvancementData::alwaysVisible,
            Identifier.STREAM_CODEC.apply(ByteBufCodecs.list()),
            HayoAdvancementData::additionalParents,
            ByteBufCodecs.optional(POSITION_STREAM_CODEC),
            HayoAdvancementData::position,
            ByteBufCodecs.optional(ByteBufCodecs.fromCodec(HayoTooltipComponent.DISPATCH_CODEC.codec())),
            HayoAdvancementData::tooltipComponent,
            HayoAdvancementData::new
    );

    public boolean isEmpty() {
        return this.additionalParents.isEmpty() && this.position.isEmpty() && this.tooltipComponent.isEmpty();
    }
}
