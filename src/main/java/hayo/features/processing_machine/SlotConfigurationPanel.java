package hayo.features.processing_machine;

import hayo.Hayo;
import hayo.shared.HayoSprites;
import hayo.shared.IntRange;
import hayo.shared.SkipMixinsAtReturnException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarrationTrigger;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.data.AtlasIds;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;
import java.util.stream.Stream;

@Environment(EnvType.CLIENT)
public class SlotConfigurationPanel implements ScreenEvents.AfterExtract, Renderable, GuiEventListener, NarratableEntry {
    public static final int COLLAPSED_WIDTH = 26, COLLAPSED_HEIGHT = 24;
    public static final int EXPANDED_WIDTH = 98, EXPANDED_HEIGHT = 96;
    public static final int EXPAND_SPEED = 8;

    protected final AbstractContainerMenu menu;
    protected final Screen screen;
    protected final IntRange upgradeSlots;
    private final int buttonIndicesOffset;
    private int x;
    private int y;

    private boolean visible = false;
    private SlotConfiguration state;
    private boolean open = false;
    private int width = COLLAPSED_WIDTH;
    private int height = COLLAPSED_HEIGHT;

    public SlotConfigurationPanel(AbstractContainerScreen<?> screen, IntRange upgradeSlots, int buttonIndicesOffset) {
        this.menu = screen.getMenu();
        this.screen = screen;
        this.upgradeSlots = upgradeSlots;
        this.buttonIndicesOffset = buttonIndicesOffset;
    }

    public void init(int x, int y) {
        this.x = x;
        this.y = y;
        // drawing things in this event, and registering like this, to ensure we just render above any recipe viewers and alike
        // (instead of having to deal with multiple APIs, and I don't like how these "exclusion zones" tend to look like,
        // with item movement/animation being particularly distracting)
        Minecraft.getInstance().schedule(() -> ScreenEvents.afterExtract(this.screen).register(this));
    }

    public void tick() {
        if (this.open && this.width < EXPANDED_WIDTH) {
            this.width = Math.min(EXPANDED_WIDTH, this.width + EXPAND_SPEED);
        } else if (!this.open && this.width > COLLAPSED_WIDTH) {
            this.width = Math.max(COLLAPSED_WIDTH, this.width - EXPAND_SPEED);
        }
        if (this.open && this.height < EXPANDED_HEIGHT) {
            this.height = Math.min(EXPANDED_HEIGHT, this.height + EXPAND_SPEED);
        } else if (!this.open && this.height > COLLAPSED_HEIGHT) {
            this.height = Math.max(COLLAPSED_HEIGHT, this.height - EXPAND_SPEED);
        }

        ItemStack upgrade = null;
        for (int i = this.upgradeSlots.start(); i < this.upgradeSlots.end(); i++) {
            var stack = this.menu.getItems().get(i);
            if (stack.is(Hayo.Items.CONFIGURATION_UPGRADE)) {
                upgrade = stack;
                break;
            }
        }
        boolean hasUpgrade = upgrade != null;
        if (this.visible != hasUpgrade) {
            this.visible = hasUpgrade;
            if (!hasUpgrade) {
                this.open = false;
                this.state = null;
                this.width = COLLAPSED_WIDTH;
                this.height = COLLAPSED_HEIGHT;
            }
        }
        if (hasUpgrade) {
            this.state = upgrade.getOrDefault(Hayo.Components.SLOT_ACCESS, SlotConfiguration.DEFAULT);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        if (!this.visible) {
            return;
        }

        if (this.isMouseOver(graphics.mouseX(), graphics.mouseY())) {
            // prevent recipe viewers from rendering item tooltips
            graphics.setTooltipForNextFrame(
                    this.screen.getFont(),
                    Stream.of(Component.empty()).map(Component::getVisualOrderText).toList(),
                    Optional.empty(),
                    DefaultTooltipPositioner.INSTANCE,
                    Integer.MIN_VALUE,
                    Integer.MIN_VALUE,
                    false,
                    null);
        }
    }

    @Override
    public void afterExtract(Screen screen, GuiGraphicsExtractor graphics) {
        if (!this.visible) {
            return;
        }

        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();

        graphics.blitSprite(GuiPipeline.TEXTURED, HayoSprites.PANEL_RIGHT_BACKGROUND, this.x, this.y, this.width, this.height, 0xFF228866);
        graphics.fakeItem(new ItemStack(Hayo.Items.CONFIGURATION_UPGRADE), this.x + 4, this.y + 4);

        if (this.width == EXPANDED_WIDTH && this.height == EXPANDED_HEIGHT) {
            graphics.text(this.screen.getFont(), Component.translatable("hayo.gui.configuration"), this.x + 23, this.y + 9, 0xFF0b2d22, false);

            graphics.blitSprite(GuiPipeline.TEXTURED, HayoSprites.PANEL_INSET, this.x + 9, this.y + 26, 79, 60, 0xFF228866);

            var blockAtlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS);
            // FIXME: change depending on the machine
            var frontSprite = blockAtlas.getSprite(Hayo.id("block/electric_furnace_front"));
            var sideSprite = blockAtlas.getSprite(Hayo.id("block/machine_side"));
            var topSprite = blockAtlas.getSprite(Hayo.id("block/machine"));
            var bottomSprite = blockAtlas.getSprite(Hayo.id("block/refined_iron_block"));

            graphics.blitSprite(GuiPipeline.TEXTURED, topSprite, this.x + 31, this.y + 29, 16, 16);
            graphics.blitSprite(GuiPipeline.TEXTURED, sideSprite, this.x + 12, this.y + 48, 16, 16);
            graphics.blitSprite(GuiPipeline.TEXTURED, frontSprite, this.x + 31, this.y + 48, 16, 16);
            graphics.blitSprite(GuiPipeline.TEXTURED, sideSprite, this.x + 50, this.y + 48, 16, 16);
            graphics.blitSprite(GuiPipeline.TEXTURED, sideSprite, this.x + 69, this.y + 48, 16, 16);
            graphics.blitSprite(GuiPipeline.TEXTURED, bottomSprite, this.x + 31, this.y + 67, 16, 16);

            for (var side : RelativeDirection.values()) {
                var pos = this.getSidePos(side);
                var access = this.state.get(side);

                blitAccessTexture(access, graphics, pos.x(), pos.y());
            }

            var targetedSide = this.getTargetedSide(mouseX, mouseY);
            if (targetedSide != null) {
                var access = this.state.get(targetedSide);

                graphics.tooltip(
                        this.screen.getFont(),
                        Stream.of(
                                Component.translatable("hayo.gui.slot_access." + access.name)
                        ).map(Component::getVisualOrderText).map(ClientTooltipComponent::create).toList(),
                        mouseX,
                        mouseY,
                        DefaultTooltipPositioner.INSTANCE,
                        null,
                        1
                );
            }
        } else if (this.width == COLLAPSED_WIDTH && this.height == COLLAPSED_HEIGHT) {
            if (this.isMouseOver(mouseX, mouseY)) {
                graphics.tooltip(
                        this.screen.getFont(),
                        Stream.of(Component.translatable("hayo.gui.configuration")).map(Component::getVisualOrderText).map(ClientTooltipComponent::create).toList(),
                        mouseX,
                        mouseY,
                        DefaultTooltipPositioner.INSTANCE,
                        null,
                        0
                );
            }
        }
    }

    public static void blitAccessTexture(SlotAccess access, GuiGraphicsExtractor graphics, int x, int y) {
        var sprite = switch (access) {
            case INPUT -> HayoSprites.SLOT_ACCESS_INPUT;
            case OUTPUT -> HayoSprites.SLOT_ACCESS_OUTPUT;
            case OTHER -> HayoSprites.SLOT_ACCESS_OTHER;
            case INPUT_OUTPUT -> HayoSprites.SLOT_ACCESS_INPUT_OUTPUT;
            case ALL -> HayoSprites.SLOT_ACCESS_ALL;
            case NONE -> null;
        };
        if (sprite == null) {
            return;
        }
        graphics.blitSprite(GuiPipeline.TEXTURED, sprite, x, y, 16, 16);
    }

    @Override
    public void setFocused(boolean focused) {

    }

    @Override
    public boolean isFocused() {
        return false;
    }

    @Override
    public NarrationPriority narrationPriority(NarrationTrigger trigger) {
        return NarrationPriority.NONE;
    }

    @Override
    public void updateNarration(NarrationElementOutput output) {

    }

    @Override
    public ScreenRectangle getRectangle() {
        return this.visible ? new ScreenRectangle(this.x, this.y, this.width, this.height) : ScreenRectangle.empty();
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return this.visible && this.getRectangle().containsPoint((int) mouseX, (int) mouseY);
    }

    public ScreenPosition getSidePos(RelativeDirection side) {
        return switch (side) {
            case TOP -> new ScreenPosition(this.x + 31, this.y + 29);
            case LEFT -> new ScreenPosition(this.x + 12, this.y + 48);
            case FRONT -> new ScreenPosition(this.x + 31, this.y + 48);
            case RIGHT -> new ScreenPosition(this.x + 50, this.y + 48);
            case BACK -> new ScreenPosition(this.x + 69, this.y + 48);
            case BOTTOM -> new ScreenPosition(this.x + 31, this.y + 67);
        };
    }

    public RelativeDirection getTargetedSide(int mouseX, int mouseY) {
        if (this.y + 29 <= mouseY && mouseY <= this.y + 45) {
            if (this.x + 31 <= mouseX && mouseX < this.x + 47) {
                return RelativeDirection.TOP;
            }
        } else if (this.y + 48 <= mouseY && mouseY < this.y + 64) {
            if (this.x + 12 <= mouseX && mouseX < this.x + 28) {
                return RelativeDirection.LEFT;
            } else if (this.x + 31 <= mouseX && mouseX < this.x + 47) {
                return RelativeDirection.FRONT;
            } else if (this.x + 50 <= mouseX && mouseX < this.x + 66) {
                return RelativeDirection.RIGHT;
            } else if (this.x + 69 <= mouseX && mouseX < this.x + 85) {
                return RelativeDirection.BACK;
            }
        } else if (this.y + 64 <= mouseY && mouseY <= this.y + 80) {
            if (this.x + 31 <= mouseX && mouseX < this.x + 47) {
                return RelativeDirection.BOTTOM;
            }
        }
        return null;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (!this.visible) {
            return false;
        }
        var targettedSide = this.getTargetedSide((int) event.x(), (int) event.y());
        if (targettedSide != null) {
            int idx = this.buttonIndicesOffset + targettedSide.ordinal();
            if (event.button() == 3) {
                idx += 6;
            }
            Minecraft.getInstance().gameMode.handleInventoryButtonClick(this.menu.containerId, idx);

            throw new SkipMixinsAtReturnException();
        }

        this.open = !this.open;
        // throw exception so the mouse click is not handled again by recipe viewers
        // (some of them ignore the return value of Screen#mouseClicked for some reason)
        throw new SkipMixinsAtReturnException();
    }
}
