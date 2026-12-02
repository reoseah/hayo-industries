package hayo.mixin.client;

import hayo.features.advancements.HayoAdvancementTree;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.multiplayer.ClientAdvancements;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AdvancementsScreen.class)
public class AdvancementsScreenMixin {
    @Inject(method = "<init>(Lnet/minecraft/client/multiplayer/ClientAdvancements;Lnet/minecraft/client/gui/screens/Screen;)V", at = @At("HEAD"))
    private static void AdvancementsScreen(ClientAdvancements advancements, @Nullable Screen lastScreen, CallbackInfo ci) {
        ((HayoAdvancementTree) advancements.tree()).hayo$processHayoTab();
    }
}
