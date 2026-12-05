package hayo.features.advancements;

import hayo.Hayo;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.advancements.AdvancementWidget;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.advancements.AdvancementVisibilityEvaluator;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.*;
import java.util.stream.Collectors;

public sealed interface HayoAdvancementManager permits HayoAdvancementManager.ResourceLoader, HayoAdvancementManager.SynchronizedData {
    Map<Identifier, HayoAdvancementData> entries();

    static HayoAdvancementManager instance() {
        return Impl.instance;
    }

    static void receivePacket(SynchronizePayload payload, ClientPlayNetworking.Context context) {
        Impl.instance = new SynchronizedData(payload.entries);
    }

    static void handleDisconnect(ClientPacketListener listener, Minecraft minecraft) {
        Impl.instance = ResourceLoader.INSTANCE;
    }

    static boolean overrideVisibility(AdvancementNode advancementNode, AdvancementVisibilityEvaluator.Output output) {
        try {
            var root = advancementNode.root();
            if (root.holder().id().equals(Hayo.modId("root"))) {
                var extraData = instance().entries();

                var queue = new ArrayDeque<>(List.of(root));
                while (!queue.isEmpty()) {
                    var node = queue.removeLast();
                    var data = extraData.get(node.holder().id());

                    if (data != null && data.alwaysVisible()) {
                        output.accept(node, true);
                    }

                    // vanilla advancements are a tree, so this will never visit same node again
                    // the method return is typed as Iterable, but the actual type is a HashSet
                    queue.addAll((Collection<? extends AdvancementNode>) node.children());
                }
                return true;
            }
        } catch (Exception e) {
            Hayo.LOGGER.error("Failed to override advancement visibility", e);
        }
        return false;
    }

    static void repositionNodes(Map<Identifier, AdvancementNode> nodes) {
        try {
            var extraData = instance().entries();
            var root = nodes.get(Hayo.modId("root"));

            var queue = new ArrayDeque<>(List.of(root));
            while (!queue.isEmpty()) {
                var node = queue.removeLast();
                var data = extraData.get(node.holder().id());

                if (data != null && data.position().isPresent()) {
                    float scale = 1F + (1F / 28F);
                    node.setLocation(data.position().get().x() * scale, data.position().get().y() * scale);
                }

                // vanilla advancements are a tree, so this will never visit same node again
                // the method return is typed as Iterable, but the actual type is a HashSet
                queue.addAll((Collection<? extends AdvancementNode>) node.children());
            }
        } catch (Exception e) {
            Hayo.LOGGER.error("Failed to reposition advancements", e);
        }
    }

    static void handleNewWidget(Identifier id, HayoAdvancementWidget widget, Map<AdvancementHolder, AdvancementWidget> widgets, Minecraft minecraft) {
        try {
            if (id.equals(Hayo.modId("root"))) {
                ((HayoAdvancementWidget) widget).hayo$setHayoRoot();
                return;
            }

            var data = instance().entries().get(id);
            if (data != null) {
                var additionalParentIds = data.additionalParents();

                if (!additionalParentIds.isEmpty()) {
                    var tree = minecraft.player.connection.getAdvancements().tree();

                    var additionalParents = new ArrayList<AdvancementWidget>();
                    for (var additionalParentId : additionalParentIds) {
                        var additionalParentNode = tree.get(additionalParentId);
                        if (additionalParentNode == null) {
                            continue; // TODO: validate and log invalid ids earlier
                        }
                        var additionalParentWidget = widgets.get(additionalParentNode.holder());
                        if (additionalParentWidget == null) {
                            continue; // TODO: make additional parents also become visible if a descendant has been granted
                        }
                        additionalParents.add(additionalParentWidget);
                    }

                    widget.hayo$setAdditionalParents(additionalParents); // TODO: also add lines id parent was given after a child? or ensure parent always exists first
                }

                var tooltipComponent = data.tooltipComponent().orElse(null);
                if (tooltipComponent != null) {
                    var clientTooltipComponent = ClientTooltipComponentCallback.EVENT.invoker().getClientComponent(tooltipComponent);

                    widget.hayo$setTooltipComponent(clientTooltipComponent);
                }
            }

            for (var other : widgets.values()) {
                var otherData = instance().entries().get(other.getAdvancement().id());
                if (otherData != null && otherData.additionalParents().contains(id)) {
                    ((HayoAdvancementWidget) other).hayo$addAdditionalParent((AdvancementWidget) widget);
                }
            }
        } catch (Exception e) {
            Hayo.LOGGER.error("Failed to modify advancement widget", e);
        }
    }

    class Impl { // interfaces can't have non-final fields, so this has to be in an extra class
        private static HayoAdvancementManager instance = ResourceLoader.INSTANCE;
    }

    final class ResourceLoader extends SimpleJsonResourceReloadListener<HayoAdvancementData> implements HayoAdvancementManager {
        public static final ResourceLoader INSTANCE = new ResourceLoader();

        private Map<Identifier, HayoAdvancementData> entries;

        public ResourceLoader() {
            super(HayoAdvancementData.CODEC.codec(), FileToIdConverter.json("advancement"));
        }

        public static SynchronizePayload createPacket() {
            return new SynchronizePayload(((ResourceLoader) Impl.instance).entries);
        }

        @Override
        protected void apply(Map<Identifier, HayoAdvancementData> preparations, ResourceManager manager, ProfilerFiller profiler) {
            this.entries = preparations.entrySet()
                    .stream()
                    .filter(entry -> !entry.getValue().isEmpty())
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        }

        public Map<Identifier, HayoAdvancementData> entries() {
            return this.entries;
        }
    }

    record SynchronizedData(Map<Identifier, HayoAdvancementData> entries) implements HayoAdvancementManager {
    }

    record SynchronizePayload(Map<Identifier, HayoAdvancementData> entries) implements CustomPacketPayload {
        public static final StreamCodec<RegistryFriendlyByteBuf, SynchronizePayload> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.map(HashMap::new, Identifier.STREAM_CODEC, HayoAdvancementData.STREAM_CODEC),
                SynchronizePayload::entries,
                SynchronizePayload::new
        );

        @Override
        public Type<? extends SynchronizePayload> type() {
            return Hayo.PacketPayloads.ADVANCEMENT_DATA;
        }
    }
}
