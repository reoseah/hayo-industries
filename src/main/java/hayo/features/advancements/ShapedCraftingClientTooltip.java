package hayo.features.advancements;

import hayo.common.HayoSprites;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.util.Mth;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;

public record ShapedCraftingClientTooltip(
        ShapedCraftingRecipeDisplay display) implements ClientTooltipComponent {
    public static final int MIN_WIDTH = 124;

    @Override
    public int getHeight(Font font) {
        return 64 + 2;
    }

    @Override
    public int getWidth(Font font) {
        return MIN_WIDTH;
    }

    public void extractImage(Font font, int x, int y, int w, int h, GuiGraphicsExtractor graphics) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HayoSprites.RECIPE_TOOLTIP_BORDER, x, y + 1, w, h - 2);

        // center contents, `w` passed from advancement mixin is the tooltip width, not our width
        x += (w - MIN_WIDTH) / 2;
        for (int column1 = 0; column1 < 3; column1++) {
            for (int row1 = 0; row1 < 3; row1++) {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HayoSprites.RECIPE_TOOLTIP_SLOT, x + 3 + column1 * 20, y + 4 + row1 * 20, 18, 18);
            }
        }
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HayoSprites.RECIPE_TOOLTIP_LARGE_SLOT, x + 97, y + 21, 24, 24);

        var context = SlotDisplayContext.fromLevel(Minecraft.getInstance().level);
        int slotTime = Mth.floor(System.currentTimeMillis() / 1500D);

        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HayoSprites.RECIPE_TOOLTIP_DEFAULT_ARROW, x + 67, y + 25, 24, 16);

        for (int column = 0; column < this.display.width(); column++) {
            for (int row = 0; row < this.display.height(); row++) {
                int index = row * this.display.width() + column;

                var ingredient = this.display.ingredients().get(index);
                var stacks = ingredient.resolveForStacks(context);
                if (!stacks.isEmpty()) {
                    var stack = stacks.get(slotTime % stacks.size());

                    graphics.fakeItem(stack, x + 4 + column * 20, y + 5 + row * 20, index);
                    graphics.itemDecorations(font, stack, x + 4 + column * 20, y + 5 + row * 20);
                }
            }
        }

        var result = this.display.result();
        var stacks = result.resolveForStacks(context);
        if (!stacks.isEmpty()) {
            var stack = stacks.get(slotTime % stacks.size());

            graphics.fakeItem(stack, x + 101, y + 25);
            graphics.itemDecorations(font, stack, x + 101, y + 25);
        }
    }
}
