package me.kctops6.better_bee_nest_shearing;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

@Mod(BetterBeeNestShearing.MODID)
public class BetterBeeNestShearing {
    public static final String MODID = "better_bee_nest_shearing";
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final double COLLECTION_RADIUS = 4.0D;
    private static final int NEST_SEARCH_RADIUS = 1;

    public BetterBeeNestShearing() {
        MinecraftForge.EVENT_BUS.register(this);
        LOGGER.info("Better Bee Nest Shearing initialized successfully!");
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onEntityJoinLevel(EntityJoinLevelEvent event) {
        Level level = event.getLevel();
        if (level.isClientSide()) return;
        if (event.loadedFromDisk()) return;
        if (!(event.getEntity() instanceof ItemEntity itemEntity)) return;
        ItemStack stack = itemEntity.getItem();
        if (stack.isEmpty() || !stack.is(Items.HONEYCOMB)) return;
        BlockPos itemPos = itemEntity.blockPosition();
        if (!isNearBeeHome(level, itemPos)) return;
        Player player = level.getNearestPlayer(itemEntity.getX(), itemEntity.getY(), itemEntity.getZ(), COLLECTION_RADIUS, false);
        if (player == null || player.isSpectator()) return;
        ItemStack remaining = stack.copy();
        int originalCount = remaining.getCount();
        player.getInventory().add(remaining);
        if (remaining.getCount() == originalCount) return;
        if (remaining.isEmpty()) {
            event.setCanceled(true);
            return;
        }
        itemEntity.setItem(remaining);
    }

    /**
     * Checks for a vanilla bee nest or beehive within one block
     * of the honeycomb's spawn position.
     * The search includes diagonally adjacent blocks because item
     * entities can spawn slightly offset from the source block.
     */
    private static boolean isNearBeeHome(Level level, BlockPos itemPos) {
        BlockPos min = itemPos.offset(-NEST_SEARCH_RADIUS, -NEST_SEARCH_RADIUS, -NEST_SEARCH_RADIUS);
        BlockPos max = itemPos.offset(NEST_SEARCH_RADIUS, NEST_SEARCH_RADIUS, NEST_SEARCH_RADIUS);
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            if (!level.hasChunkAt(pos)) continue;
            var state = level.getBlockState(pos);
            if (state.is(Blocks.BEE_NEST) || state.is(Blocks.BEEHIVE)) return true;
        }
        return false;
    }
}