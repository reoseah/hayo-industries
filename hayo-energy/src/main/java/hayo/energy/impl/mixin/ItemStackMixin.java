package hayo.energy.impl.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import hayo.energy.item.EnergyComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TooltipDisplay;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin implements DataComponentHolder {
    @Inject(
            method = "addAttributeTooltips",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;forEachModifier(Lnet/minecraft/world/entity/EquipmentSlotGroup;Lorg/apache/commons/lang3/function/TriConsumer;)V",
                    shift = At.Shift.AFTER
            )
    )
    private void insertAttributeLikeTooltips(
            Consumer<Component> consumer,
            TooltipDisplay display,
            @Nullable Player player,
            CallbackInfo ci,
            @Local(name = "slot") EquipmentSlotGroup slot,
            @Local(name = "first") MutableBoolean first
    ) {
        var electricArmor = this.get(EnergyComponents.ELECTRIC_ARMOR);

        if (electricArmor != null && slot.slots().size() == 1 && slot.slots().contains(electricArmor.slot())) {
            if (first.booleanValue()) {
                consumer.accept(CommonComponents.EMPTY);
                consumer.accept(Component.translatable("item.modifiers." + slot.getSerializedName()).withStyle(ChatFormatting.GRAY));
                first.setFalse();
            }
            electricArmor.handleAttributeTooltips(consumer, display, player, slot);
        }
    }
}


