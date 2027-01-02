package com.divineprotection.advancement;

import com.divineprotection.config.ProtectionConfig;
import com.divineprotection.player.AcquisitionNotifier;
import com.divineprotection.player.PlayerDataManager;
import com.divineprotection.protection.DivineProtection;
import com.divineprotection.protection.ModProtections;
import com.divineprotection.protection.ProtectionPicker;
import com.divineprotection.protection.ProtectionRarity;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * One reward attempt per advancement per player. Challenge advancements always give a
 * protection; other visible ones roll per rarity. Hidden (recipe) advancements are ignored.
 */
public final class AdvancementRewardHandler {
    private static final ResourceLocation FREE_THE_END =
            ResourceLocation.withDefaultNamespace("end/kill_dragon");

    public static void onAdvancement(AdvancementEvent.AdvancementEarnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player instanceof FakePlayer) {
            return;
        }
        AdvancementHolder advancement = event.getAdvancement();
        // Free the End always gives the Dragon, even to a player who is at the limit.
        if (advancement.id().equals(FREE_THE_END) && !PlayerDataManager.get(player).protections()
                .contains(ModProtections.DRAGON.getId())) {
            PlayerDataManager.useAdvancement(player, advancement.id());
            DivineProtection dragon = ModProtections.DRAGON.get();
            PlayerDataManager.grant(player, dragon);
            AcquisitionNotifier.announce(player, dragon);
            return;
        }
        Optional<DisplayInfo> display = advancement.value().display();
        // The attempt is spent even if it fails.
        if (display.isEmpty() || !PlayerDataManager.useAdvancement(player, advancement.id())) {
            return;
        }

        List<DivineProtection> candidates = PlayerDataManager.obtainable(player);
        if (candidates.isEmpty()) {
            return;
        }

        OptionalDouble override = ProtectionConfig.override(advancement.id());
        boolean guaranteed = override.isPresent()
                ? override.getAsDouble() >= 100.0
                : display.get().getType() == AdvancementType.CHALLENGE;

        Optional<DivineProtection> reward = guaranteed
                ? ProtectionPicker.pick(candidates, ProtectionConfig::rarityWeight, player.getRandom())
                : roll(player, candidates, override);

        reward.ifPresent(protection -> {
            PlayerDataManager.grant(player, protection);
            AcquisitionNotifier.announce(player, protection);
        });
    }

    private static Optional<DivineProtection> roll(ServerPlayer player, List<DivineProtection> candidates,
                                                   OptionalDouble override) {
        Map<ProtectionRarity, Double> chances = new EnumMap<>(ProtectionRarity.class);
        double base = 0;
        for (ProtectionRarity rarity : ProtectionRarity.values()) {
            double chance = ProtectionConfig.rewardChance(rarity);
            chances.put(rarity, chance);
            base += chance;
        }
        if (base <= 0) {
            return Optional.empty();
        }

        double total = override.orElse(base);
        if (PlayerDataManager.get(player).protections().contains(ModProtections.FICTION_SLAYER.getId())) {
            total *= ProtectionConfig.fictionSlayerMultiplier();
        }
        total = Math.min(total, ProtectionConfig.maxRewardChance());
        double scale = total / base;

        RandomSource random = player.getRandom();
        double roll = random.nextDouble() * 100.0;
        for (ProtectionRarity rarity : ProtectionRarity.values()) {
            roll -= chances.get(rarity) * scale;
            if (roll < 0) {
                // If every protection of this rarity is already owned, the roll gives nothing.
                List<DivineProtection> tier = candidates.stream().filter(p -> p.rarity() == rarity).toList();
                return tier.isEmpty() ? Optional.empty()
                        : Optional.of(tier.get(random.nextInt(tier.size())));
            }
        }
        return Optional.empty();
    }

    private AdvancementRewardHandler() {
    }
}
