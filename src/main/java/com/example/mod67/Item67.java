package com.example.mod67;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class Item67 extends Item {
    public Item67(Properties properties) {
        super(properties);
    }

    private boolean isMuted(ItemStack stack) {
        CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        return data.copyTag().getBoolean("Muted67");
    }

    private void setMuted(ItemStack stack, boolean muted) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean("Muted67", muted));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // Shift + ПКМ: включить/выключить звук
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                boolean nextState = !isMuted(stack);
                setMuted(stack, nextState);
                player.displayClientMessage(
                        Component.literal(nextState ? "§cМузыка 67 Газана выключена" : "§aМузыка 67 Газана включена"),
                        true
                );
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        // Проверка зарядов (10/10)
        int maxCharges = stack.getMaxDamage();
        int usedCharges = stack.getDamageValue();
        if (usedCharges >= maxCharges) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.literal("§cПредмет 67 разряжен! Зарядите его в Заряднике 67."), true);
            }
            return InteractionResultHolder.fail(stack);
        }

        if (!level.isClientSide) {
            // Останавливаем старый звук и запускаем новый, если звук не выключен
            if (!isMuted(stack) && level.getServer() != null) {
                ResourceLocation soundId = ResourceLocation.fromNamespaceAndPath(Mod67.MODID, "67_gazan");
                ClientboundStopSoundPacket stopPacket = new ClientboundStopSoundPacket(soundId, SoundSource.PLAYERS);
                for (ServerPlayer serverPlayer : level.getServer().getPlayerList().getPlayers()) {
                    if (serverPlayer.level() == level && serverPlayer.distanceToSqr(player) < 4096.0D) {
                        serverPlayer.connection.send(stopPacket);
                    }
                }
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        Mod67.SOUND_67.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
            }

            // Ваши оригинальные баффы и надпись
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 1));
            player.addEffect(new MobEffectInstance(MobEffects.JUMP, 100, 1));
            player.displayClientMessage(Component.literal("9401671"), true);

            // Ваша оригинальная механика подбрасывания мобов вокруг
            AABB area = player.getBoundingBox().inflate(52.0D);
            List<LivingEntity> nearbyEntities = level.getEntitiesOfClass(LivingEntity.class, area, e -> e != player);
            for (LivingEntity entity : nearbyEntities) {
                entity.setCustomName(Component.literal("67"));
                entity.setCustomNameVisible(true);
                entity.addEffect(new MobEffectInstance(MobEffects.JUMP, 100, 2));
                entity.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100, 0));
                entity.push(0.0D, 0.45D, 0.0D);
            }

            // Тратим 1 заряд (если не в креативе)
            if (!player.getAbilities().instabuild) {
                stack.setDamageValue(usedCharges + 1);
            }
        }

        player.getCooldowns().addCooldown(this, 20);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int remaining = stack.getMaxDamage() - stack.getDamageValue();
        tooltip.add(Component.literal("§eЗаряды: " + remaining + " / " + stack.getMaxDamage()));
        tooltip.add(Component.literal(isMuted(stack) ? "§7Звук: Выкл (Shift+ПКМ)" : "§aЗвук: Вкл (Shift+ПКМ)"));
    }
}

