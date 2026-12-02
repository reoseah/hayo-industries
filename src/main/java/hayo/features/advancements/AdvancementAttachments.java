package hayo.features.advancements;

import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.Map;
import java.util.stream.Collectors;

public class AdvancementAttachments extends SimpleJsonResourceReloadListener<AdvancementAttachment> {
    private static Map<Identifier, AdvancementAttachment> entries = Map.of();

    public AdvancementAttachments() {
        super(AdvancementAttachment.CODEC.codec(), FileToIdConverter.json("advancement"));
    }

    @Override
    protected void apply(Map<Identifier, AdvancementAttachment> preparations, ResourceManager manager, ProfilerFiller profiler) {
        entries = preparations.entrySet()
                .stream()
                .filter(entry -> !entry.getValue().isEmpty())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    public static Map<Identifier, AdvancementAttachment> entries() {
        return entries;
    }
}
