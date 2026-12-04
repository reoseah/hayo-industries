package hayo.features.advancements;

import net.minecraft.client.gui.screens.advancements.AdvancementWidget;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;

import java.util.ArrayList;

public interface HayoAdvancementWidget {
    default void hayo$setHayoRoot() {
        throw new AssertionError("Implemented via mixin");
    }

    default boolean hayo$isHayoRoot() {
        throw new AssertionError("Implemented via mixin");
    }

    default void hayo$setAdditionalParents(ArrayList<AdvancementWidget> additionalParents) {
        throw new AssertionError("Implemented via mixin");
    }

    default void hayo$addAdditionalParent(AdvancementWidget additionalParent) {
        throw new AssertionError("Implemented via mixin");
    }

    default void hayo$setTooltipComponent(ClientTooltipComponent component) {
        throw new AssertionError("Implemented via mixin");
    }
}
