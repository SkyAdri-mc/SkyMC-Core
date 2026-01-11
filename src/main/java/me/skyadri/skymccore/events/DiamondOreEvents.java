package me.skyadri.skymccore.events;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Random;

@Mod.EventBusSubscriber
public class DiamondOreEvents {

    private static final Random RANDOM = new Random();

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof Level level)) return;

        BlockPos pos = event.getPos();
        BlockState state = event.getState();

        if (state.is(Blocks.DIAMOND_ORE) || state.is(Blocks.DEEPSLATE_DIAMOND_ORE)) {
            event.setCanceled(true);
            level.removeBlock(pos, false);

            ItemStack tool = event.getPlayer() != null
                    ? event.getPlayer().getMainHandItem()
                    : ItemStack.EMPTY;

            // Silk Touch
            if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SILK_TOUCH, tool) > 0) {
                Block.popResource(level, pos, new ItemStack(state.getBlock()));
                return;
            }

            // Rough Diamond drop
            ItemStack drop = new ItemStack(
                    ForgeRegistries.ITEMS.getValue(new ResourceLocation("spelunkery", "rough_diamond"))
            );

            int fortune = EnchantmentHelper.getItemEnchantmentLevel(
                    Enchantments.BLOCK_FORTUNE, tool
            );

            drop.setCount(1 + getFortuneBonus(fortune));
            Block.popResource(level, pos, drop);
        }
    }

    private static int getFortuneBonus(int fortuneLevel) {
        if (fortuneLevel <= 0) return 0;

        int bonus = 0;
        for (int i = 0; i < fortuneLevel + 1; i++) {
            if (RANDOM.nextInt(fortuneLevel + 2) == 0) {
                bonus++;
            }
        }
        return bonus;
    }
}
