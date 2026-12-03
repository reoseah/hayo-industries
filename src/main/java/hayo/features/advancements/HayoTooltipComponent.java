package hayo.features.advancements;

import com.mojang.serialization.MapCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

public interface HayoTooltipComponent extends TooltipComponent {
    ExtraCodecs.LateBoundIdMapper<Identifier, MapCodec<? extends HayoTooltipComponent>> REGISTRY = new ExtraCodecs.LateBoundIdMapper<>();
    MapCodec<HayoTooltipComponent> DISPATCH_CODEC = REGISTRY.codec(Identifier.CODEC).dispatchMap("type", HayoTooltipComponent::codec, codec -> codec);

    MapCodec<? extends HayoTooltipComponent> codec();
}
