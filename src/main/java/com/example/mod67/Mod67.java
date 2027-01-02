package com.example.mod67;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

@Mod(Mod67.MODID)
public final class Mod67 {
    public static final String MODID = "mod67";

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_67 = SOUNDS.register("67_gazan",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(MODID, "67_gazan")));

    public static final DeferredItem<Item> ITEM_67 = ITEMS.register("item_67",
            () -> new Item(new Item.Properties().stacksTo(1)) {
                @Override
                public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
                    ItemStack stack = player.getItemInHand(hand);
                    if (!level.isClientSide) {
                        ResourceLocation soundId = ResourceLocation.fromNamespaceAndPath(MODID, "67_gazan");
                        ClientboundStopSoundPacket stopPacket = new ClientboundStopSoundPacket(soundId, SoundSource.PLAYERS);
                        for (ServerPlayer serverPlayer : level.getServer().getPlayerList().getPlayers()) {
                            if (serverPlayer.level() == level && serverPlayer.distanceToSqr(player) < 4096.0D) {
                                serverPlayer.connection.send(stopPacket);
                            }
                        }

                        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                                SOUND_67.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
                        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 1));
                        player.addEffect(new MobEffectInstance(MobEffects.JUMP, 100, 1));
                        player.displayClientMessage(Component.literal("§6§l67!"), true);

                        AABB area = player.getBoundingBox().inflate(12.0D);
                        List<LivingEntity> nearbyEntities = level.getEntitiesOfClass(LivingEntity.class, area, e -> e != player);
                        for (LivingEntity entity : nearbyEntities) {
                            entity.setCustomName(Component.literal("§e§l67"));
                            entity.setCustomNameVisible(true);
                            entity.addEffect(new MobEffectInstance(MobEffects.JUMP, 100, 2));
                            entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
                            entity.push(0.0D, 0.45D, 0.0D);
                        }
                    }
                    player.getCooldowns().addCooldown(this, 20);
                    return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
                }
            });

    public Mod67(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        SOUNDS.register(modEventBus);
        modEventBus.addListener(this::addCreative);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ITEM_67);
        }
    }
}
            
