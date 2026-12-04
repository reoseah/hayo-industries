package hayo.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import hayo.features.advancements.HayoAdvancementWidget;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.advancements.AdvancementWidget;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;

@Mixin(AdvancementWidget.class)
public class AdvancementWidgetMixin implements HayoAdvancementWidget {
    @Shadow
    private @Final int x;
    @Shadow
    private @Final int y;
    @Mutable
    @Shadow
    private @Final int width;
    @Shadow
    private @Final Minecraft minecraft;

    @Shadow
    private @Nullable AdvancementWidget parent;
    @Unique
    private boolean isHayoRoot;
    @Unique
    private ArrayList<AdvancementWidget> additionalParents;
    @Unique
    private ClientTooltipComponent tooltipComponent;

    @Override
    public void hayo$setHayoRoot() {
        this.isHayoRoot = true;
    }

    @Override
    public boolean hayo$isHayoRoot() {
        return this.isHayoRoot;
    }

    @Override
    public void hayo$setAdditionalParents(ArrayList<AdvancementWidget> widgets) {
        this.additionalParents = widgets;
    }

    @Override
    public void hayo$addAdditionalParent(AdvancementWidget widget) {
        if (this.additionalParents == null) {
            this.additionalParents = new ArrayList<>(1);
        }
        this.additionalParents.add(widget);
    }

    @Override
    public void hayo$setTooltipComponent(ClientTooltipComponent component) {
        this.tooltipComponent = component;

        int componentWidth = component.getWidth(this.minecraft.font);
        if (this.width < componentWidth + 10) {
            this.width = componentWidth + 10;
            // TODO: maybe reflow the text to new width?
        }
    }

    @WrapOperation(
            method = "extractRenderState",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/advancements/DisplayInfo;hidden()Z")
    )
    public boolean makeRootHiddenForRendering(DisplayInfo instance, Operation<Boolean> original) {
        if (this.isHayoRoot) {
            return true;
        }
        return original.call(instance);
    }

    @WrapOperation(
            method = "extractRenderState",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/advancements/AdvancementProgress;isDone()Z")
    )
    public boolean makeRootNeverDoneForRendering(AdvancementProgress instance, Operation<Boolean> original) {
        if (this.isHayoRoot) {
            return false;
        }
        return original.call(instance);
    }

    @ModifyExpressionValue(
            method = "extractConnectivity",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/gui/screens/advancements/AdvancementWidget;parent:Lnet/minecraft/client/gui/screens/advancements/AdvancementWidget;",
                    opcode = Opcodes.GETFIELD
            )
    )
    private AdvancementWidget removeLines(AdvancementWidget parent) {
        if (parent instanceof HayoAdvancementWidget widget && widget.hayo$isHayoRoot()) {
            // prevent lines to the root, which we hide
            return null;
        }
        if (parent != null && parent.getX() == this.x) {
            // prevent default rendering for widgets in the same column, which we add
            return null;
        }

        return parent;
    }

    @Inject(method = "extractConnectivity", at = @At("HEAD"))
    public void renderLinesToExtraParents(GuiGraphicsExtractor graphics, int xo, int yo, boolean background, CallbackInfo ci) {
        if (this.parent != null && this.parent.getX() == this.x && this.parent instanceof HayoAdvancementWidget widget && !widget.hayo$isHayoRoot()) {
            int depX = xo + this.parent.getX() + 15;
            int depY = yo + this.parent.getY() + 15;
//            int myX = xo + this.x + 15;
            int myY = yo + this.y + 15;

            int color = background ? -16777216 : -1;

            if (background) {
                graphics.verticalLine(depX - 1, myY, depY, color);
                graphics.verticalLine(depX + 1, myY, depY, color);
            } else {
                graphics.verticalLine(depX, myY, depY, color);
            }
        }
        if (this.additionalParents != null) {
            for (var parent : this.additionalParents) {
                int depX = xo + parent.getX() + 13;
                int splitX = xo + parent.getX() + 26 + 4;
                int depY = yo + parent.getY() + 13;
                int myX = xo + this.x + 13;
                int myY = yo + this.y + 13;
                int color = background ? -16777216 : -1;
                if (background) {
                    graphics.horizontalLine(splitX, depX, depY - 1, color);
                    graphics.horizontalLine(splitX + 1, depX, depY, color);
                    graphics.horizontalLine(splitX, depX, depY + 1, color);
                    graphics.horizontalLine(myX, splitX - 1, myY - 1, color);
                    graphics.horizontalLine(myX, splitX - 1, myY, color);
                    graphics.horizontalLine(myX, splitX - 1, myY + 1, color);
                    graphics.verticalLine(splitX - 1, myY, depY, color);
                    graphics.verticalLine(splitX + 1, myY, depY, color);
                } else {
                    graphics.horizontalLine(splitX, depX, depY, color);
                    graphics.horizontalLine(myX, splitX, myY, color);
                    graphics.verticalLine(splitX, myY, depY, color);
                }
            }
        }
    }

    @Inject(method = "extractHover", at = @At("HEAD"), cancellable = true)
    public void preventRootHoverRendering(
            GuiGraphicsExtractor graphics, int xo, int yo, float fade, int screenxo, int screenyo, int screenWidth, CallbackInfo ci
    ) {
        if (this.isHayoRoot) {
            ci.cancel();
        }
    }

    @Inject(method = "isMouseOver", at = @At("HEAD"), cancellable = true)
    public void preventRootHoverEffects(int xo, int yo, int mouseX, int mouseY, CallbackInfoReturnable<Boolean> cir) {
        if (this.isHayoRoot) {
            cir.setReturnValue(false);
        }
    }

    @ModifyVariable(
            method = "extractHover(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIFIII)V",
            at = @At("STORE"),
            name = "descriptionTextHeight"
    )
    private int modifyDescriptionTextHeight(int descriptionTextHeight) {
        int tooltipHeight = this.tooltipComponent != null ? this.tooltipComponent.getHeight(this.minecraft.font) : 0;
        return descriptionTextHeight + tooltipHeight;
    }

    @Inject(
            method = "extractHover(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIFIII)V",
            at = @At("TAIL")
    )
    public void renderTooltipComponent(
            GuiGraphicsExtractor graphics,
            int xo,
            int yo,
            float fade,
            int screenxo,
            int screenyo,
            int screenWidth,
            CallbackInfo ci,
            @Local(name = "descriptionTextHeight") int descriptionTextHeight,
            @Local(name = "descriptionLeft") int descriptionLeft,
            @Local(name = "titleBarBottom") int titleBarBottom,
            @Local(name = "titleTop") int titleTop,
            @Local(name = "topSide") boolean topSide
    ) {
        if (this.tooltipComponent != null) {
            var font = this.minecraft.font;
            int height = this.tooltipComponent.getHeight(font);

            int x = descriptionLeft;
            int y = (topSide ? (titleTop + 1 - height) : (titleBarBottom + descriptionTextHeight - height));
            this.tooltipComponent.extractImage(font, x, y, this.width - 10, height, graphics);
            this.tooltipComponent.extractText(graphics, font, x, y);
        }
    }
}
