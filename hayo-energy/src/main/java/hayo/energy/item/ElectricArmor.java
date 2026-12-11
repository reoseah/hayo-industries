package hayo.energy.item;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.function.Consumer;

public record ElectricArmor(EquipmentSlot slot, TagKey<DamageType> bypassesArmor, int damageReduction,
                            int energyPerDamage) {
    public static final MapCodec<ElectricArmor> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(
                    EquipmentSlot.CODEC.fieldOf("slot").forGetter(ElectricArmor::slot),
                    TagKey.codec(Registries.DAMAGE_TYPE).fieldOf("bypasses_armor").forGetter(ElectricArmor::bypassesArmor),
                    ExtraCodecs.intRange(0, 100).fieldOf("damage_reduction").forGetter(ElectricArmor::damageReduction),
                    ExtraCodecs.NON_NEGATIVE_INT.fieldOf("energy_per_damage").forGetter(ElectricArmor::energyPerDamage)
            )
            .apply(instance, ElectricArmor::new)
    );
    public static final StreamCodec<ByteBuf, ElectricArmor> STREAM_CODEC = StreamCodec.composite(
            EquipmentSlot.STREAM_CODEC,
            ElectricArmor::slot,
            TagKey.streamCodec(Registries.DAMAGE_TYPE),
            ElectricArmor::bypassesArmor,
            ByteBufCodecs.VAR_INT,
            ElectricArmor::damageReduction,
            ByteBufCodecs.VAR_INT,
            ElectricArmor::energyPerDamage,
            ElectricArmor::new
    );

    public void handleAttributeTooltips(Consumer<Component> consumer, TooltipDisplay display, @Nullable Player player, EquipmentSlotGroup slot) {
        if (this.bypassesArmor.location().equals(Identifier.fromNamespaceAndPath("hayo", "bypasses_quantum_armor"))) {
            consumer.accept(Component.translatable("hayo.all_damage_reduction", this.damageReduction()).withStyle(ChatFormatting.DARK_AQUA));
        } else {
            consumer.accept(Component.translatable("hayo.damage_reduction", this.damageReduction()).withStyle(ChatFormatting.DARK_AQUA));
        }
        consumer.accept(Component.translatable("hayo.energy_per_damage", this.energyPerDamage()).withStyle(ChatFormatting.DARK_AQUA));
    }

    public static float applyElectricArmor(LivingEntity entity, DamageSource source, float damage, ServerLevel level) {
        if (damage <= 0 || entity.isInvulnerableTo(level, source)) {
            return damage;
        }

        record PieceState(EquipmentSlot slot, ItemStack stack, int energy, ElectricArmor armor) {
        }
        var activePieces = new ArrayList<PieceState>();

        for (var slot : EquipmentSlot.values()) {
            var stack = entity.getItemBySlot(slot);
            var electricArmor = stack.get(EnergyComponents.ELECTRIC_ARMOR);
            if (electricArmor == null) {
                continue;
            }

            if (source.is(electricArmor.bypassesArmor)) {
                continue;
            }
            if (slot != electricArmor.slot) {
                continue;
            }

            activePieces.add(new PieceState(slot, stack, stack.getOrDefault(EnergyComponents.ENERGY, 0), electricArmor));
        }

        float remainingDamage = damage;
        float passedDamage = 0F;
        var consumedEnergy = new EnumMap<EquipmentSlot, Float>(EquipmentSlot.class);

        while (remainingDamage > 10e-5F && !activePieces.isEmpty()) {
            int reductionRateSum = activePieces.stream().mapToInt(piece -> piece.armor.damageReduction).sum();
            float reductionRate = Math.min(reductionRateSum / 100F, 1F);

            float lowestMaxReduction = remainingDamage;
            for (var piece : activePieces) {
                float maxReduction = (piece.energy - consumedEnergy.getOrDefault(piece.slot, 0F)) / piece.armor.energyPerDamage;
                if (maxReduction < lowestMaxReduction) {
                    lowestMaxReduction = maxReduction;
                }
            }

            passedDamage += lowestMaxReduction * (1 - reductionRate);
            remainingDamage -= lowestMaxReduction;

            for (var piece : activePieces) {
                float energyUsed = lowestMaxReduction * piece.armor().energyPerDamage;
                consumedEnergy.put(piece.slot, consumedEnergy.getOrDefault(piece.slot, 0F) + energyUsed);
            }
        }

        passedDamage += remainingDamage;

        for (var entry : consumedEnergy.entrySet()) {
            var slot = entry.getKey();
            float energy = entry.getValue();

            var stack = entity.getItemBySlot(slot);
            EnergyComponents.setEnergy(stack, (int) (EnergyComponents.getEnergy(stack) - energy));
        }

        return passedDamage;
    }
}

