package hayo.features.advancements;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;

public record SmeltingTooltipComponent(Identifier id) implements HayoTooltipComponent {
    public static final MapCodec<SmeltingTooltipComponent> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(Identifier.CODEC.fieldOf("recipe_id").forGetter(SmeltingTooltipComponent::id))
            .apply(instance, SmeltingTooltipComponent::new)
    );

    @Override
    public MapCodec<? extends HayoTooltipComponent> codec() {
        return CODEC;
    }
}
