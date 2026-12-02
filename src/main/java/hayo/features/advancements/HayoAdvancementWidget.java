package hayo.features.advancements;

import net.minecraft.client.gui.screens.advancements.AdvancementWidget;

import java.util.List;

public interface HayoAdvancementWidget {
    default void hayo$setHayoRoot() {
        throw new AssertionError("Implemented via mixin");
    }

    default boolean hayo$isHayoRoot() {
        throw new AssertionError("Implemented via mixin");
    }

    default void hayo$setAdditionalParents(List<AdvancementWidget> additionalParents) {
        throw new AssertionError("Implemented via mixin");
    }
}
