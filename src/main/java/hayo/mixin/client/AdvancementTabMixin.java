package hayo.mixin.client;

import hayo.Hayo;
import hayo.features.advancements.HayoAdvancementManager;
import hayo.features.advancements.HayoAdvancementWidget;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.advancements.AdvancementTab;
import net.minecraft.client.gui.screens.advancements.AdvancementTabType;
import net.minecraft.client.gui.screens.advancements.AdvancementWidget;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStackTemplate;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(AdvancementTab.class)
public class AdvancementTabMixin {
    @Shadow
    private @Final Minecraft minecraft;

    @Shadow
    private @Final Map<AdvancementHolder, AdvancementWidget> widgets;

    @Inject(method = "<init>", at = @At("CTOR_HEAD"))
    public void repositionHayoNodes(Minecraft minecraft, AdvancementsScreen screen, AdvancementTabType type, int index, AdvancementWidget root, ItemStackTemplate icon, Component title, Identifier background, CallbackInfo ci) {
        if (root.getAdvancement().id().equals(Hayo.modId("root"))) {
            HayoAdvancementManager.repositionNodes(minecraft.player.connection.getAdvancements().tree().nodes);
        }
    }

    @Inject(method = "addWidget", at = @At("RETURN"))
    private void addWidget(AdvancementWidget widget, CallbackInfo ci) {
        var id = widget.getAdvancement().id();
        if (id.equals(Hayo.modId("root"))) {
            ((HayoAdvancementWidget) widget).hayo$setHayoRoot();
            return;
        }

        HayoAdvancementManager.handleNewWidget(id, (HayoAdvancementWidget) widget, this.widgets, this.minecraft);
    }
}
