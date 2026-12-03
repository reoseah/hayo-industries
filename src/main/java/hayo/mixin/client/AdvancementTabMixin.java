package hayo.mixin.client;

import hayo.features.advancements.AdvancementAttachments;
import hayo.features.advancements.HayoAdvancementWidget;
import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.advancements.AdvancementTab;
import net.minecraft.client.gui.screens.advancements.AdvancementWidget;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Map;

@Mixin(AdvancementTab.class)
public class AdvancementTabMixin {
    @Shadow
    private @Final Minecraft minecraft;

    @Shadow
    private @Final Map<AdvancementHolder, AdvancementWidget> widgets;

    @Inject(method = "addWidget", at = @At("RETURN"))
    private void addWidget(AdvancementWidget widget, CallbackInfo ci) {
        var id = widget.getAdvancement().id();
        if (id.getNamespace().equals("hayo") && id.getPath().equals("root")) {
            ((HayoAdvancementWidget) widget).hayo$setHayoRoot();
            return;
        }

        var attachment = AdvancementAttachments.entries().get(id);
        if (attachment != null) {
            var additionalParentIds = attachment.additionalParents();
            if (!additionalParentIds.isEmpty()) {
                var tree = this.minecraft.player.connection.getAdvancements().tree();

                var additionalParents = new ArrayList<AdvancementWidget>();
                for (var additionalParentId : additionalParentIds) {
                    var additionalParentNode = tree.get(additionalParentId);
                    if (additionalParentNode == null) {
                        continue; // TODO: validate and log invalid ids earlier
                    }
                    additionalParents.add(this.widgets.get(additionalParentNode.holder()));
                }

                ((HayoAdvancementWidget) widget).hayo$setAdditionalParents(additionalParents);
            }

            var tooltipComponent = attachment.tooltipComponent().orElse(null);
            if (tooltipComponent != null) {
                var clientTooltipComponent = ClientTooltipComponentCallback.EVENT.invoker().getClientComponent(tooltipComponent);

                ((HayoAdvancementWidget) widget).hayo$setTooltipComponent(clientTooltipComponent);
            }
        }

        // FIXME test:
//        if (id.getNamespace().equals("hayo") && id.getPath().equals("circuit")) {
//            ((HayoAdvancementWidget) widget).hayo$setTooltipComponent(new ClientBundleTooltip(new BundleContents(List.of(
//                    new ItemStackTemplate(Items.IRON_INGOT),
//                    new ItemStackTemplate(Items.DIAMOND)
//            ))));
//        }
    }
}
