package hayo.features.advancements;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;

public record CraftingTooltipComponent(Identifier id) implements HayoTooltipComponent {
    public static final MapCodec<CraftingTooltipComponent> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(Identifier.CODEC.fieldOf("recipe_id").forGetter(CraftingTooltipComponent::id))
            .apply(instance, CraftingTooltipComponent::new)
    );

    @Override
    public MapCodec<? extends HayoTooltipComponent> codec() {
        return CODEC;
    }
}
