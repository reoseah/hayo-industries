package hayo.features.advancements;

import hayo.Hayo;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementTree;
import net.minecraft.resources.Identifier;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public class HayoAdvancements {
    public static void process(AdvancementTree tree, Map<Identifier, AdvancementNode> nodes) {
        var nodeExtras = AdvancementAttachments.entries();
        var root = nodes.get(Hayo.modId("root"));

        var queue = new ArrayDeque<>(List.of(root));
        while (!queue.isEmpty()) {
            var node = queue.removeLast();
            var attachment = nodeExtras.get(node.holder().id());

            if (attachment != null) {
                if (attachment.position().isPresent()) {
                    node.setLocation(attachment.position().get().x(), attachment.position().get().y());
                }
            }

            // vanilla advancements are a tree, so this will never visit same node again
            // the method return is typed as Iterable, but the actual type is a HashSet
            queue.addAll((Collection<? extends AdvancementNode>) node.children());
        }
    }
}
