package com.example.skystone;

import java.util.HashMap;
import java.util.Map;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

public class SkyStone implements ModInitializer {
    private static final int MAX_USES = 2;
    private static final Item[] RESOURCES = {
        Items.COBBLESTONE, Items.COAL, Items.RAW_IRON,
        Items.SAND, Items.GRAVEL, Items.DIRT, Items.OAK_SAPLING
    };
    private final Map<String, Integer> uses = new HashMap<>();

    @Override
    public void onInitialize() {
        AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
            if (hand != InteractionHand.MAIN_HAND || player.isSpectator()) return InteractionResult.PASS;
            if (player.isShiftKeyDown() || player.isSprinting()) return InteractionResult.PASS;
            if (!player.getItemInHand(hand).isEmpty()) return InteractionResult.PASS;
            if (!level.getBlockState(pos).is(Blocks.STONE)) return InteractionResult.PASS;
            if (level.isClientSide()) return InteractionResult.SUCCESS;

            String key = level.dimension() + "@" + pos.asLong();
            int count = uses.merge(key, 1, Integer::sum);

            give(player, new ItemStack(Items.WATER_BUCKET));
            give(player, new ItemStack(RESOURCES[level.getRandom().nextInt(RESOURCES.length)]));

            if (count >= MAX_USES) {
                uses.remove(key);
                level.setBlockAndUpdate(pos, Blocks.COBBLESTONE.defaultBlockState());
            }
            return InteractionResult.SUCCESS;
        });
    }

    private static void give(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.level().addFreshEntity(
                new ItemEntity(player.level(), player.getX(), player.getY(), player.getZ(), stack));
        }
    }
                                           }
