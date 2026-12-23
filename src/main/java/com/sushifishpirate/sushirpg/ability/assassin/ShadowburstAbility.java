package com.sushifishpirate.sushirpg.ability.assassin;

import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.ability.Ability;
import com.sushifishpirate.sushirpg.entity.ShadowburstEffectEntity;
import com.sushifishpirate.sushirpg.network.StartShadowburstCutscenePayload;
import com.sushifishpirate.sushirpg.rpgclass.RpgClass;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Assassin Class Ability 2 (Test): Shadowburst
 * Plays the 5-second (100-tick) sequenced 3D animation & third-person cutscene:
 * casting -> shadow_rings -> detonation -> aftermath.
 */
public class ShadowburstAbility implements Ability {

    public static final Identifier ID = Sushirpg.id("shadowburst");
    private static final Set<UUID> INVULNERABLE_PLAYERS = new HashSet<>();

    static {
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (entity instanceof ServerPlayer sp && INVULNERABLE_PLAYERS.contains(sp.getUUID())) {
                return false;
            }
            return true;
        });
    }

    public static void setInvulnerable(UUID playerId, boolean invulnerable) {
        if (invulnerable) {
            INVULNERABLE_PLAYERS.add(playerId);
        } else {
            INVULNERABLE_PLAYERS.remove(playerId);
        }
    }

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public String getName() {
        return "Shadowburst";
    }

    @Override
    public String getDescription() {
        return "Unleash an ancient crimson-shadow seal around yourself in a cinematic sequence.";
    }

    @Override
    public int getManaCost() {
        return 0; // Test ability
    }

    @Override
    public int getCooldownTicks() {
        return 120; // 6 seconds
    }

    @Override
    public RpgClass requiredClass() {
        return RpgClass.ASSASSIN;
    }

    @Override
    public boolean execute(ServerPlayer player) {
        ServerLevel level = player.level();

        // If player is invisible, temporarily reveal them for the cutscene and restore after
        MobEffectInstance savedInvis = player.getEffect(MobEffects.INVISIBILITY);
        int invisDuration = 0;
        int invisAmp = 0;
        if (savedInvis != null) {
            invisDuration = savedInvis.getDuration();
            invisAmp = savedInvis.getAmplifier();
            player.removeEffect(MobEffects.INVISIBILITY);
        }

        // Spawn the 3D Shadowburst Effect anchored to the player's feet
        ShadowburstEffectEntity fx = ShadowburstEffectEntity.create(level, player, invisDuration, invisAmp);
        level.addFreshEntity(fx);

        // Make player completely invulnerable & rooted during the 5-second cutscene
        setInvulnerable(player.getUUID(), true);
        player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 10, false, false));

        // Dramatic cast sound
        level.playSound(null, player.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 1.2F, 0.7F);

        // Trigger third-person cinematic cutscene on client
        ServerPlayNetworking.send(player, new StartShadowburstCutscenePayload(player.getId()));
        return true;
    }
}
