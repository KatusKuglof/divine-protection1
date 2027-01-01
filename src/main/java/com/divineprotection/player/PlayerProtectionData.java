package com.divineprotection.player;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Saved state of one player. IDs are stored rather than objects, so data from a removed
 * addon is kept instead of breaking the save. Change it only through {@link PlayerDataManager}.
 */
public final class PlayerProtectionData {
    public static final Codec<PlayerProtectionData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.BOOL.optionalFieldOf("initial_assigned", false)
                    .forGetter(PlayerProtectionData::initialAssigned),
            ResourceLocation.CODEC.listOf().optionalFieldOf("protections", List.of())
                    .forGetter(PlayerProtectionData::protectionList),
            ResourceLocation.CODEC.listOf().optionalFieldOf("used_advancements", List.of())
                    .forGetter(PlayerProtectionData::usedAdvancementList)
    ).apply(instance, PlayerProtectionData::new));

    private boolean initialAssigned;
    private final Set<ResourceLocation> protections = new LinkedHashSet<>();
    private final Set<ResourceLocation> usedAdvancements = new LinkedHashSet<>();

    public PlayerProtectionData() {
    }

    private PlayerProtectionData(boolean initialAssigned, List<ResourceLocation> protections,
                                 List<ResourceLocation> usedAdvancements) {
        this.initialAssigned = initialAssigned;
        this.protections.addAll(protections);
        this.usedAdvancements.addAll(usedAdvancements);
    }

    public boolean initialAssigned() {
        return initialAssigned;
    }

    /** Owned protection IDs, in the order they were obtained. */
    public Set<ResourceLocation> protections() {
        return Collections.unmodifiableSet(protections);
    }

    private List<ResourceLocation> protectionList() {
        return List.copyOf(protections);
    }

    private List<ResourceLocation> usedAdvancementList() {
        return List.copyOf(usedAdvancements);
    }

    boolean add(ResourceLocation id) {
        return protections.add(id);
    }

    void markInitialAssigned() {
        initialAssigned = true;
    }

    boolean remove(ResourceLocation id) {
        return protections.remove(id);
    }
}
