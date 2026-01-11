package me.skyadri.skymccore;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.commons.lang3.mutable.MutableInt;

import java.util.HashMap;
import java.util.Map;

/**
 * Standalone portal validation logic.
 * Determines if a given block position is a valid TF-style portal.
 */
public class TwilightPortalValidator {

    private static final int MIN_PORTAL_SIZE = 4;
    private static final int MAX_PORTAL_SIZE = 9; // configurable max size

    // ✅ Use vanilla Minecraft flowers tag
    private static final TagKey<Block> PORTAL_DECOR_TAG = BlockTags.FLOWERS;

    /**
     * Checks if a portal structure is valid at the given position.
     *
     * @param level    The world to check in
     * @param startPos The starting block position
     * @return True if a valid portal structure exists
     */
    public static boolean isValidPortal(Level level, BlockPos startPos) {
        BlockState state = level.getBlockState(startPos);

        if (!canFormPortal(state)) return false;
        if (!level.getBlockState(startPos.below()).isFaceSturdy(level, startPos, Direction.UP)) return false;

        Map<BlockPos, Boolean> checked = new HashMap<>();
        checked.put(startPos, true);

        MutableInt size = new MutableInt(0);

        boolean valid = recursivelyValidatePortal(level, startPos, checked, size, state);

        return valid && size.intValue() >= MIN_PORTAL_SIZE;
    }

    /**
     * Checks if a block can serve as a portal pool (water by default)
     */
    private static boolean canFormPortal(BlockState state) {
        return state.is(Blocks.WATER);
    }

    /**
     * Recursively validates the portal shape (flood-fill)
     */
    private static boolean recursivelyValidatePortal(Level level, BlockPos pos,
                                                     Map<BlockPos, Boolean> blocksChecked,
                                                     MutableInt portalSize,
                                                     BlockState poolBlock) {

        if (portalSize.incrementAndGet() > MAX_PORTAL_SIZE) return false;

        boolean isEnclosed = true;

        for (int i = 0; i < 4 && portalSize.intValue() <= MAX_PORTAL_SIZE; i++) {
            BlockPos checkPos = pos.relative(Direction.from2DDataValue(i));

            if (!blocksChecked.containsKey(checkPos)) {
                BlockState state = level.getBlockState(checkPos);

                if (state == poolBlock && level.getBlockState(checkPos.below()).isFaceSturdy(level, checkPos, Direction.UP)) {
                    blocksChecked.put(checkPos, true);
                    if (isEnclosed) {
                        isEnclosed = recursivelyValidatePortal(level, checkPos, blocksChecked, portalSize, poolBlock);
                    }
                } else if (isEdgeBlock(state) && isDecorBlock(level.getBlockState(checkPos.above()))) {
                    blocksChecked.put(checkPos, false);
                } else {
                    return false;
                }
            }
        }

        return isEnclosed;
    }

    /**
     * Valid edge block (portal frame)
     */
    private static boolean isEdgeBlock(BlockState state) {
        return state.is(Blocks.DIRT) || state.is(Blocks.GRASS_BLOCK);
    }

    /**
     * Valid decoration block on top of edge
     */
    private static boolean isDecorBlock(BlockState state) {
        return state.is(PORTAL_DECOR_TAG);
    }
}
