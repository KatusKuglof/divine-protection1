package com.divineprotection.protection;

import net.minecraft.util.RandomSource;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.ToDoubleFunction;

/** Weighted random choice by rarity. */
public final class ProtectionPicker {
    /**
     * Each rarity's weight is split equally among its candidates, so adding protections to a
     * tier does not make that tier more likely.
     *
     * @return empty if there are no candidates or all their weights are zero
     */
    public static Optional<DivineProtection> pick(List<DivineProtection> candidates,
                                                  ToDoubleFunction<ProtectionRarity> weights,
                                                  RandomSource random) {
        Map<ProtectionRarity, Integer> counts = new EnumMap<>(ProtectionRarity.class);
        candidates.forEach(p -> counts.merge(p.rarity(), 1, Integer::sum));

        List<DivineProtection> eligible = candidates.stream()
                .filter(p -> weights.applyAsDouble(p.rarity()) > 0)
                .toList();
        if (eligible.isEmpty()) {
            return Optional.empty();
        }

        ToDoubleFunction<DivineProtection> share = p -> weights.applyAsDouble(p.rarity()) / counts.get(p.rarity());
        double roll = random.nextDouble() * eligible.stream().mapToDouble(share::applyAsDouble).sum();
        for (DivineProtection protection : eligible) {
            roll -= share.applyAsDouble(protection);
            if (roll < 0) {
                return Optional.of(protection);
            }
        }
        return Optional.of(eligible.get(eligible.size() - 1)); // floating-point rounding
    }

    private ProtectionPicker() {
    }
}
