package com.divineprotection.ability;

/** The outlines are drawn by client/WindReadingClient. */
public final class WindReadingAbility implements Ability {
    @Override
    public Object[] details() {
        return new Object[]{AbilityConfig.windRange.get().intValue()};
    }
}
