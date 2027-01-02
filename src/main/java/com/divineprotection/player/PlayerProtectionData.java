package com.divineprotection.player;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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
                    .forGetter(PlayerProtectionData::usedAdvancementList),
            Codec.unboundedMap(ResourceLocation.CODEC, Codec.LONG).optionalFieldOf("cooldowns", Map.of())
                    .forGetter(PlayerProtectionData::cooldownMap),
            ResourceLocation.CODEC.optionalFieldOf("selected_ability")
                    .forGetter(PlayerProtectionData::selectedAbility)
    ).apply(instance, PlayerProtectionData::new));

    private boolean initialAssigned;
    private final Set<ResourceLocation> protections = new LinkedHashSet<>();
    private final Set<ResourceLocation> usedAdvancements = new LinkedHashSet<>();

    private final Map<ResourceLocation, Long> cooldowns = new HashMap<>();

    private ResourceLocation selectedAbility;

    public PlayerProtectionData() {
    }

    private PlayerProtectionData(boolean initialAssigned, List<ResourceLocation> protections,
                                 List<ResourceLocation> usedAdvancements, Map<ResourceLocation, Long> cooldowns,
                                 Optional<ResourceLocation> selected) {
        this.initialAssigned = initialAssigned;
        // "providence" was renamed to "fiction_slayer".
        protections.forEach(id -> this.protections.add(
                id.toString().equals("divineprotection:providence")
                        ? ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "fiction_slayer")
                        : id));
        this.usedAdvancements.addAll(usedAdvancements);
        this.cooldowns.putAll(cooldowns);
        this.selectedAbility = selected.orElse(null);
    }

    public boolean initialAssigned() {
        return initialAssigned;
    }

    /** Owned protection IDs, in the order they were obtained. */
    public Set<ResourceLocation> protections() {
        return Collections.unmodifiableSet(protections);
    }

    /** The ability bound to the "use ability" key, if one was chosen. */
    public Optional<ResourceLocation> selectedAbility() {
        return Optional.ofNullable(selectedAbility);
    }

    /** Game time at which the cooldown ends, or 0 if it never started. */
    public long cooldownEnd(ResourceLocation id) {
        return cooldowns.getOrDefault(id, 0L);
    }

    private Map<ResourceLocation, Long> cooldownMap() {
        return Map.copyOf(cooldowns);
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

    boolean useAdvancement(ResourceLocation id) {
        return usedAdvancements.add(id);
    }

    void select(ResourceLocation id) {
        selectedAbility = id;
    }

    void setCooldown(ResourceLocation id, long end) {
        cooldowns.put(id, end);
    }

    boolean remove(ResourceLocation id) {
        return protections.remove(id);
    }
}
