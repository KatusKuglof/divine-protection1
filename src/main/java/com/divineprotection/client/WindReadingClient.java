package com.divineprotection.client;

import com.divineprotection.DivineProtectionMod;
import com.divineprotection.ability.AbilityConfig;
import com.divineprotection.player.PlayerDataManager;
import com.divineprotection.protection.ModProtections;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/** While sneaking, outlines nearby creatures on this player's screen only. */
@Mod(value = DivineProtectionMod.MOD_ID, dist = Dist.CLIENT)
public final class WindReadingClient {
    private static final int GLOWING_FLAG = 6;
    private final Set<LivingEntity> outlined = new HashSet<>();

    public WindReadingClient() {
        NeoForge.EVENT_BUS.addListener(this::onClientTick);
    }

    private void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.level == null) {
            outlined.clear();
            return;
        }

        Set<LivingEntity> sensed = new HashSet<>();
        if (player.isShiftKeyDown()
                && PlayerDataManager.get(player).protections().contains(ModProtections.WIND_READING.getId())) {
            double range = AbilityConfig.windRange.get();
            sensed.addAll(minecraft.level.getEntitiesOfClass(LivingEntity.class,
                    player.getBoundingBox().inflate(range),
                    entity -> entity != player && !entity.isInvisible() && entity.distanceTo(player) <= range));
        }

        // Undo only outlines added here, so that real glowing effects are left alone.
        outlined.removeIf(entity -> {
            if (sensed.contains(entity)) {
                return false;
            }
            entity.setSharedFlag(GLOWING_FLAG, false);
            return true;
        });
        for (LivingEntity entity : sensed) {
            if (outlined.contains(entity) || !entity.isCurrentlyGlowing()) {
                entity.setSharedFlag(GLOWING_FLAG, true);
                outlined.add(entity);
            }
        }
    }
}
