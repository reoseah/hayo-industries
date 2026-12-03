package hayo.features.advancements;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;

public record CraftingRecipeComponent(Identifier id) implements HayoTooltipComponent {
    public static final MapCodec<CraftingRecipeComponent> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(Identifier.CODEC.fieldOf("recipe_id").forGetter(CraftingRecipeComponent::id))
            .apply(instance, CraftingRecipeComponent::new)
    );

    @Override
    public MapCodec<? extends HayoTooltipComponent> codec() {
        return CODEC;
    }
}
