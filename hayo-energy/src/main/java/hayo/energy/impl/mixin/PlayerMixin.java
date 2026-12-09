package hayo.energy.impl.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import hayo.energy.item.ElectricArmor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Player.class)
public class PlayerMixin {
    @ModifyVariable(
            method = "actuallyHurt",
            at = @At("HEAD"),
            name = "dmg",
            argsOnly = true
    )
    private float applyElectricArmor(
            float dmg,
            @Local ServerLevel level,
            @Local DamageSource source
    ) {
        return ElectricArmor.applyElectricArmor((LivingEntity) (Object) this, source, dmg, level);
    }
}
