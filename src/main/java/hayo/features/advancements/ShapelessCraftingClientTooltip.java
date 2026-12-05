package hayo.features.advancements;

import hayo.common.HayoSprites;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.util.Mth;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;

public record ShapelessCraftingClientTooltip(
        ShapelessCraftingRecipeDisplay display) implements ClientTooltipComponent {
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
        int x1 = x;
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HayoSprites.RECIPE_TOOLTIP_BORDER, x1, y + 1, w, h - 2);

        // center contents, `w` passed from advancement mixin is the tooltip width, not our width
        x1 += (w - MIN_WIDTH) / 2;
        for (int column1 = 0; column1 < 3; column1++) {
            for (int row1 = 0; row1 < 3; row1++) {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HayoSprites.RECIPE_TOOLTIP_SLOT, x1 + 3 + column1 * 20, y + 4 + row1 * 20, 18, 18);
            }
        }
        //        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HayoSprites.RECIPE_TOOLTIP_DEFAULT_ARROW, x + 67, y + 25, 24, 16);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HayoSprites.RECIPE_TOOLTIP_LARGE_SLOT, x1 + 97, y + 21, 24, 24);

        var context = SlotDisplayContext.fromLevel(Minecraft.getInstance().level);
        int slotTime = Mth.floor(System.currentTimeMillis() / 1500D);

        x += (w - MIN_WIDTH) / 2;
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HayoSprites.RECIPE_TOOLTIP_REACTING_ARROW, x + 67, y + 25, 24, 16);

        for (int index = 0; index < this.display.ingredients().size(); index++) {
            int row = index / 3;
            int column = index % 3;

            var ingredient = this.display.ingredients().get(index);
            var stacks = ingredient.resolveForStacks(context);
            if (!stacks.isEmpty()) {
                var stack = stacks.get(slotTime % stacks.size());

                graphics.fakeItem(stack, x + 4 + column * 20, y + 5 + row * 20, index);
                graphics.itemDecorations(font, stack, x + 4 + column * 20, y + 5 + row * 20);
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
