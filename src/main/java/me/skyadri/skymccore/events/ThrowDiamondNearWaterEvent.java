package me.skyadri.skymccore.events;

import me.skyadri.skymccore.Config;
import me.skyadri.skymccore.SkyMcCore;
import me.skyadri.skymccore.TwilightPortalValidator;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SkyMcCore.MODID)
public class ThrowDiamondNearWaterEvent {

    // Dynamically get message from config
    private static Component getMessage() {
        return Component.literal(Config.COMMON.diamondPortalMessage.get())
                .withStyle(ChatFormatting.RED);
    }

    private static final int[] FALLBACK_X = { -1, 1, -2, 2, -2, 2, -1, 1 };
    private static final int[] FALLBACK_Z = { -2, -2, -1, -1, 1, 1, 2, 2 };

    @SubscribeEvent
    public static void onItemToss(ItemTossEvent event) {
        ItemEntity item = event.getEntity();
        Level world = item.level();

        if (world.isClientSide) return;
        if (world.dimension() != Level.OVERWORLD) return;
        if (!item.getItem().is(Items.DIAMOND)) return;
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;

        BlockPos diamondPos = item.blockPosition();
        BlockPos playerPos = player.blockPosition();

        BlockPos oneBelow = diamondPos.below();
        BlockPos twoBelow = diamondPos.below(2);

        // Player inside water → 1 block below diamond
        if (world.getFluidState(playerPos).isSource()) {
            if (TwilightPortalValidator.isValidPortal(world, oneBelow)) {
                player.sendSystemMessage(getMessage());
            }
            return;
        }

        // Player standing on water → 2 blocks below diamond
        if (world.getFluidState(playerPos.below()).isSource()) {
            if (TwilightPortalValidator.isValidPortal(world, twoBelow)) {
                player.sendSystemMessage(getMessage());
            }
            return;
        }

        // Fallback → 8-block hollow ring
        for (int i = 0; i < FALLBACK_X.length; i++) {
            BlockPos checkPos = twoBelow.offset(FALLBACK_X[i], 0, FALLBACK_Z[i]);
            if (TwilightPortalValidator.isValidPortal(world, checkPos)) {
                player.sendSystemMessage(getMessage());
                return;
            }
        }
    }
}
