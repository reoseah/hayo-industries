package hayo.mixin.client;

import hayo.features.advancements.AdvancementAttachments;
import hayo.features.advancements.HayoAdvancementTree;
import hayo.features.advancements.HayoAdvancements;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementTree;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.Map;

@Mixin(AdvancementTree.class)
public class AdvancementTreeMixin implements HayoAdvancementTree {
    @Shadow
    private @Final Map<Identifier, AdvancementNode> nodes;

    @Unique
    private boolean hayoTabProcessed;

    @Override
    public void hayo$processHayoTab() {
        if (!this.hayoTabProcessed && AdvancementAttachments.entries() != null) {
            HayoAdvancements.process((AdvancementTree) (Object) this, this.nodes);

            this.hayoTabProcessed = true;
        }
    }
}
