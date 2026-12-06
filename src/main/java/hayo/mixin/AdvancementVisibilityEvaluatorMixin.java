package hayo.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import hayo.features.advancements.HayoAdvancementManager;
import it.unimi.dsi.fastutil.Stack;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.server.advancements.AdvancementVisibilityEvaluator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Predicate;

@Mixin(AdvancementVisibilityEvaluator.class)
public class AdvancementVisibilityEvaluatorMixin {
    @WrapOperation(
            method = "evaluateVisibility(Lnet/minecraft/advancements/AdvancementNode;Lit/unimi/dsi/fastutil/Stack;Ljava/util/function/Predicate;Lnet/minecraft/server/advancements/AdvancementVisibilityEvaluator$Output;)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/advancements/AdvancementVisibilityEvaluator;evaluateVisibility(Lnet/minecraft/advancements/AdvancementNode;Lit/unimi/dsi/fastutil/Stack;Ljava/util/function/Predicate;Lnet/minecraft/server/advancements/AdvancementVisibilityEvaluator$Output;)Z"
            )
    )
    private static boolean evaluateVisibilityForUnfinishedNode(AdvancementNode node,
            Stack<AdvancementVisibilityEvaluator.VisibilityRule> ascendants,
            Predicate<AdvancementNode> isDoneTest,
            AdvancementVisibilityEvaluator.Output output,
            Operation<Boolean> original,
            @Local(name = "child") AdvancementNode child
    ) {
        if (HayoAdvancementManager.isAlwaysVisible(child)) {
            return original.call(child, ascendants, (Predicate<Object>) o -> true, output);
        }

        return original.call(child, ascendants, isDoneTest, output);
    }

    @WrapOperation(
            method = "evaluateVisibility(Lnet/minecraft/advancements/AdvancementNode;Lit/unimi/dsi/fastutil/Stack;Ljava/util/function/Predicate;Lnet/minecraft/server/advancements/AdvancementVisibilityEvaluator$Output;)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/advancements/AdvancementVisibilityEvaluator$Output;accept(Lnet/minecraft/advancements/AdvancementNode;Z)V"
            )
    )
    private static void forceAlwaysVisible(
            AdvancementVisibilityEvaluator.Output output,
            AdvancementNode node,
            boolean vanillaVisibility,
            Operation<Void> original
    ) {
        boolean visible = vanillaVisibility || HayoAdvancementManager.isAlwaysVisible(node);

        original.call(output, node, visible);
    }
}
