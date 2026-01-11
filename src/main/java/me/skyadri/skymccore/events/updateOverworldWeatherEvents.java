package me.skyadri.skymccore.events;

//This class uses nothing out of the Main class or any other class.

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerRespawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import me.skyadri.skymccore.SkyMcCore;

import java.util.HashSet;
import java.util.Set;

@Mod.EventBusSubscriber(modid = SkyMcCore.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class updateOverworldWeatherEvents {

    private static final Set<ResourceLocation> TRIGGER_DIMENSIONS = new HashSet<>();
    private static final Set<ServerPlayer> playersInTriggerDimensions = new HashSet<>();

    static {
        TRIGGER_DIMENSIONS.add(new ResourceLocation("twilightforest", "twilight_forest"));
        TRIGGER_DIMENSIONS.add(new ResourceLocation("ad_astra", "earth_orbit"));
        TRIGGER_DIMENSIONS.add(new ResourceLocation("ad_astra", "glacio"));
        TRIGGER_DIMENSIONS.add(new ResourceLocation("ad_astra", "glacio_orbit"));
        TRIGGER_DIMENSIONS.add(new ResourceLocation("ad_astra", "mars"));
        TRIGGER_DIMENSIONS.add(new ResourceLocation("ad_astra", "mars_orbit"));
        TRIGGER_DIMENSIONS.add(new ResourceLocation("ad_astra", "mercury"));
        TRIGGER_DIMENSIONS.add(new ResourceLocation("ad_astra", "mercury_orbit"));
        TRIGGER_DIMENSIONS.add(new ResourceLocation("ad_astra", "moon"));
        TRIGGER_DIMENSIONS.add(new ResourceLocation("ad_astra", "moon_orbit"));
        TRIGGER_DIMENSIONS.add(new ResourceLocation("ad_astra", "venus"));
        TRIGGER_DIMENSIONS.add(new ResourceLocation("ad_astra", "venus_orbit"));
    }

    // Updates Overworld weather and doWeatherCycle gamerule
    private static void updateWeather(MinecraftServer server) {
        ServerLevel overworld = server.getLevel(Level.OVERWORLD);
        if (overworld == null) return;

        if (!playersInTriggerDimensions.isEmpty()) {
            overworld.setWeatherParameters(0, 0, false, false);
            server.getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE).set(false, server);
        } else {
            server.getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE).set(true, server);
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerChangedDimensionEvent event) {
        Player player = event.getEntity();
        if (!(player instanceof ServerPlayer serverPlayer)) return;

        MinecraftServer server = serverPlayer.getServer();
        if (server == null) return;

        ResourceKey<Level> to = event.getTo();
        if (to != null && TRIGGER_DIMENSIONS.contains(to.location())) {
            playersInTriggerDimensions.add(serverPlayer);
        } else {
            playersInTriggerDimensions.remove(serverPlayer);
        }

        updateWeather(server);
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerLoggedInEvent event) {
        Player player = event.getEntity();
        if (!(player instanceof ServerPlayer serverPlayer)) return;

        MinecraftServer server = serverPlayer.getServer();
        if (server == null) return;

        if (TRIGGER_DIMENSIONS.contains(serverPlayer.level().dimension().location())) {
            playersInTriggerDimensions.add(serverPlayer);
        } else {
            playersInTriggerDimensions.remove(serverPlayer);
        }

        updateWeather(server);
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerLoggedOutEvent event) {
        Player player = event.getEntity();
        if (!(player instanceof ServerPlayer serverPlayer)) return;

        MinecraftServer server = serverPlayer.getServer();
        if (server == null) return;

        playersInTriggerDimensions.remove(serverPlayer);
        updateWeather(server);
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerRespawnEvent event) {
        Player player = event.getEntity();
        if (!(player instanceof ServerPlayer serverPlayer)) return;

        MinecraftServer server = serverPlayer.getServer();
        if (server == null) return;

        if (TRIGGER_DIMENSIONS.contains(serverPlayer.level().dimension().location())) {
            playersInTriggerDimensions.add(serverPlayer);
        } else {
            playersInTriggerDimensions.remove(serverPlayer);
        }

        updateWeather(server);
    }
}
