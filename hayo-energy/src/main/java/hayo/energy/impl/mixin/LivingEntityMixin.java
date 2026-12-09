package hayo.energy.impl.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import hayo.energy.item.ElectricArmor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @ModifyVariable(
            method = "actuallyHurt(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)V",
            at = @At("HEAD"),
            argsOnly = true,
            name = "dmg"
    )
    private float applyElectricArmor(
            float dmg,
            @Local(name = "source", argsOnly = true) DamageSource source,
            @Local(name = "level", argsOnly = true) ServerLevel level
    ) {
        return ElectricArmor.applyElectricArmor((LivingEntity) (Object) this, source, dmg, level);
    }
}
