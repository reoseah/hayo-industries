package hayo.features.advancements;

import hayo.common.HayoSprites;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.util.Mth;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.display.FurnaceRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;

public class SmeltingClientTooltipComponent implements ClientTooltipComponent {
    public static final int MIN_WIDTH = 84;

    private final FurnaceRecipeDisplay display;

    public SmeltingClientTooltipComponent(FurnaceRecipeDisplay display) {
        this.display = display;
    }

    public static SmeltingClientTooltipComponent of(RecipeHolder<SmeltingRecipe> holder) {
        if (holder != null) {
            var recipe = holder.value();
            var displays = recipe.display();
            if (!displays.isEmpty()) {
                var first = displays.getFirst();
                if (first instanceof FurnaceRecipeDisplay furnaceDisplay) {
                    return new SmeltingClientTooltipComponent(furnaceDisplay);
                }
            }
        }
        return null;
    }

    @Override
    public int getHeight(Font font) {
        return 42;
    }

    @Override
    public int getWidth(Font font) {
        return MIN_WIDTH;
    }

    @Override
    public void extractImage(Font font, int x, int y, int w, int h, GuiGraphicsExtractor graphics) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HayoSprites.RECIPE_TOOLTIP_BORDER, x, y + 1, w, h - 2);

        x += (w - MIN_WIDTH) / 2;
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HayoSprites.RECIPE_TOOLTIP_SLOT, x + 3, y + 4, 18, 18);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HayoSprites.RECIPE_TOOLTIP_DEFAULT_ARROW, x + 27, y + 14, 24, 16);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HayoSprites.RECIPE_TOOLTIP_LARGE_SLOT, x + 57, y + 9, 24, 24);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HayoSprites.RECIPE_TOOLTIP_FUEL, x + 5, y + 24, 14, 14);

        var context = SlotDisplayContext.fromLevel(Minecraft.getInstance().level);
        int slotTime = Mth.floor(System.currentTimeMillis() / 1500F);

        {
            var ingredient = this.display.ingredient();
            var stacks = ingredient.resolveForStacks(context);
            var stack = stacks.get(slotTime % stacks.size());

            graphics.fakeItem(stack, x + 4, y + 5);
            graphics.itemDecorations(font, stack, x + 4, y + 5);
        }
        {
            var result = this.display.result();
            var stacks = result.resolveForStacks(context);
            var stack = stacks.get(slotTime % stacks.size());

            graphics.fakeItem(stack, x + 61, y + 13);
            graphics.itemDecorations(font, stack, x + 61, y + 13);
        }
    }
}
