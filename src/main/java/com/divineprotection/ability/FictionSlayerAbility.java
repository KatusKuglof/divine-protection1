package com.divineprotection.ability;

import com.divineprotection.config.ProtectionConfig;

/** The multiplier is applied by the advancement reward handler. */
public final class FictionSlayerAbility implements Ability {
    @Override
    public Object[] details() {
        return new Object[]{ProtectionConfig.fictionSlayerMultiplier()};
    }
}
