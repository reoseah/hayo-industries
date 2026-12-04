package hayo.features.advancements;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;

public record RecipeTooltip(Identifier id) implements HayoTooltipComponent {
    public static final MapCodec<RecipeTooltip> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(Identifier.CODEC.fieldOf("recipe_id").forGetter(RecipeTooltip::id))
            .apply(instance, RecipeTooltip::new)
    );

    @Override
    public MapCodec<? extends HayoTooltipComponent> codec() {
        return CODEC;
    }
}
