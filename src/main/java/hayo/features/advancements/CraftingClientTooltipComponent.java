package hayo.features.advancements;

import hayo.common.HayoSprites;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.util.Mth;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import org.jspecify.annotations.Nullable;

public abstract class CraftingClientTooltipComponent implements ClientTooltipComponent {
    public static final int MIN_WIDTH = 124;

    public static CraftingClientTooltipComponent of(@Nullable RecipeHolder<CraftingRecipe> holder) {
        if (holder != null) {
            var recipe = holder.value();

            var displays = recipe.display();
            if (!displays.isEmpty()) {
                var first = displays.getFirst();
                if (first instanceof ShapedCraftingRecipeDisplay shapedDisplay) {
                    return new CraftingClientTooltipComponent.Shaped(shapedDisplay);
                } // TODO: shapeless
            }
        }
        return null; // TODO: fallback
    }

    @Override
    public int getHeight(Font font) {
        return 64 + 2;
    }

    @Override
    public int getWidth(Font font) {
        return MIN_WIDTH;
    }

    @Override
    public void extractImage(Font font, int x, int y, int w, int h, GuiGraphicsExtractor graphics) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HayoSprites.RECIPE_TOOLTIP_BORDER, x, y + 1, w, h - 2);

        // center contents, `w` passed from advancement mixin is the tooltip width, not our width
        x += (w - MIN_WIDTH) / 2;
        for (int column = 0; column < 3; column++) {
            for (int row = 0; row < 3; row++) {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HayoSprites.RECIPE_TOOLTIP_SLOT, x + 3 + column * 20, y + 4 + row * 20, 18, 18);
            }
        }
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HayoSprites.RECIPE_TOOLTIP_DEFAULT_ARROW, x + 67, y + 25, 24, 16);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HayoSprites.RECIPE_TOOLTIP_LARGE_SLOT, x + 97, y + 21, 24, 24);
    }

    public static class Shaped extends CraftingClientTooltipComponent {
        private final ShapedCraftingRecipeDisplay display;

        public Shaped(ShapedCraftingRecipeDisplay display) {
            this.display = display;
        }

        @Override
        public void extractImage(Font font, int x, int y, int w, int h, GuiGraphicsExtractor graphics) {
            super.extractImage(font, x, y, w, h, graphics);

            var context = SlotDisplayContext.fromLevel(Minecraft.getInstance().level);
            int slotTime = Mth.floor(System.currentTimeMillis() / 1500F);

            x += (w - MIN_WIDTH) / 2;
            for (int column = 0; column < this.display.width(); column++) {
                for (int row = 0; row < this.display.height(); row++) {
                    int index = row * this.display.width() + column;

                    var ingredient = this.display.ingredients().get(index);
                    var stacks = ingredient.resolveForStacks(context);
                    var stack = stacks.get(slotTime % stacks.size());

                    graphics.fakeItem(stack, x + 4 + column * 20, y + 5 + row * 20, index);
                    graphics.itemDecorations(font, stack, x + 4 + column * 20, y + 5 + row * 20);
                }
            }

            var result = this.display.result();
            var stacks = result.resolveForStacks(context);
            var stack = stacks.get(slotTime % stacks.size());

            graphics.fakeItem(stack, x + 101, y + 25);
            graphics.itemDecorations(font, stack, x + 101, y + 25);
        }
    }
}
