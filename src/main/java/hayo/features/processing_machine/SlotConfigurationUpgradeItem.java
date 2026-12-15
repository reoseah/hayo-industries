package hayo.features.processing_machine;

import hayo.Hayo;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public class SlotConfigurationUpgradeItem extends Item {
    public SlotConfigurationUpgradeItem(Properties properties) {
        super(properties);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, builder, tooltipFlag);
        builder.accept(Component.translatable("hayo.gui.configuration_upgrade.desc0").withStyle(ChatFormatting.DARK_GRAY));

        builder.accept(Component.empty());
        builder.accept(Component.translatable("hayo.gui.upgrade.when_in_a_valid_machine").withStyle(ChatFormatting.GRAY));
        builder.accept(Component.translatable("hayo.gui.configuration_upgrade.desc1").withStyle(ChatFormatting.DARK_AQUA));
        builder.accept(Component.translatable("hayo.gui.configuration_upgrade.desc2").withStyle(ChatFormatting.DARK_AQUA));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        var level = context.getLevel();
        var pos = context.getClickedPos();

        if (level.getBlockEntity(pos) instanceof UpgradableMachineBlockEntity<?, ?> machine) {
            var upgradeSlots = machine.getUpgradeSlots();
            for (int slot = upgradeSlots.start(); slot < upgradeSlots.end(); slot++) {
                var upgradeStack = machine.getItem(slot);
                var configuration = upgradeStack.get(Hayo.Components.SLOT_ACCESS);
                if (configuration != null) {
                    context.getItemInHand().set(Hayo.Components.SLOT_ACCESS, configuration);

                    return InteractionResult.SUCCESS;
                }
            }
        }

        return super.useOn(context);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player.isShiftKeyDown()) {
            var stack = player.getItemInHand(hand);
            if (stack.has(Hayo.Components.SLOT_ACCESS)) {
                stack.remove(Hayo.Components.SLOT_ACCESS);
                return InteractionResult.SUCCESS.heldItemTransformedTo(stack);
            }
        }
        return super.use(level, player, hand);
    }
}
