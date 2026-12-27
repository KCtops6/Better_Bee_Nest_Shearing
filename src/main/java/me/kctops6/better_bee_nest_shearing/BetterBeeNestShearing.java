package me.kctops6.better_bee_nest_shearing;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

@Mod(BetterBeeNestShearing.MODID)
public class BetterBeeNestShearing {
    public static final String MODID = "better_bee_nest_shearing";
    private static final Logger LOGGER = LogUtils.getLogger();
    public BetterBeeNestShearing() {
        MinecraftForge.EVENT_BUS.register(this);
        LOGGER.info("Better Bee Nest Shearing initialized successfully!");
    }
    @SubscribeEvent
    public void onEntityJoinLevel(EntityJoinLevelEvent event) {
        Level level = event.getLevel();
        if (level.isClientSide()) return;
        if (event.getEntity() instanceof ItemEntity itemEntity) {
            ItemStack stack = itemEntity.getItem();
            if (stack.is(Items.HONEYCOMB)) {
                BlockPos pos = itemEntity.blockPosition();
                Player player = level.getNearestPlayer(pos.getX(), pos.getY(), pos.getZ(), 4.0D, false);
                if (player != null) {
                    boolean added = player.getInventory().add(stack);
                    if (added && stack.isEmpty()) {
                        event.setCanceled(true);
                    } else {
                        itemEntity.setItem(stack);
                    }
                }
            }
        }
    }
}