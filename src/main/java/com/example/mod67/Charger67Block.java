package com.example.mod67;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class Charger67Block extends Block {
    public Charger67Block(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (stack.is(Mod67.ITEM_67.get())) {
            if (stack.getDamageValue() == 0) {
                if (!level.isClientSide) {
                    player.displayClientMessage(Component.literal("§aПредмет 67 уже полностью заряжен!"), true);
                }
                return ItemInteractionResult.SUCCESS;
            }

            // Ищем Осколок 67 в инвентаре игрока
            int shardSlot = -1;
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                if (player.getInventory().getItem(i).is(Mod67.SHARD_67.get())) {
                    shardSlot = i;
                    break;
                }
            }

            if (shardSlot != -1 || player.getAbilities().instabuild) {
                if (!level.isClientSide) {
                    if (!player.getAbilities().instabuild) {
                        player.getInventory().getItem(shardSlot).shrink(1);
                    }
                    stack.setDamageValue(0);
                    level.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 1.0f, 1.0f);
                    player.displayClientMessage(Component.literal("§bПредмет 67 полностью заряжен (10/10)!"), true);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            } else {
                if (!level.isClientSide) {
                    player.displayClientMessage(Component.literal("§cДля зарядки нужен Осколок 67 в инвентаре!"), true);
                }
                return ItemInteractionResult.FAIL;
            }
        }

        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }
}
