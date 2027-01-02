package com.example.mod67;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Mod67.MODID)
public final class Mod67 {
    public static final String MODID = "mod67";

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_67 = SOUNDS.register("67_gazan",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(MODID, "67_gazan")));

    public static final DeferredBlock<Block> ORE_67 = BLOCKS.register("ore_67",
            () -> new DropExperienceBlock(UniformInt.of(3, 7),
                    BlockBehaviour.Properties.of()
                            .strength(3.0f, 3.0f)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.STONE)));

    public static final DeferredBlock<Block> CHARGER_67 = BLOCKS.register("charger_67",
            () -> new Charger67Block(BlockBehaviour.Properties.of()
                    .strength(4.0f, 6.0f)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)));

    public static final DeferredItem<Item> ITEM_67 = ITEMS.register("item_67",
            () -> new Item67(new Item.Properties().durability(10)));

    public static final DeferredItem<Item> SHARD_67 = ITEMS.register("shard_67",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<BlockItem> ORE_67_ITEM = ITEMS.registerSimpleBlockItem("ore_67", ORE_67);
    public static final DeferredItem<BlockItem> CHARGER_67_ITEM = ITEMS.registerSimpleBlockItem("charger_67", CHARGER_67);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_67 = TABS.register("tab_67",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.mod67"))
                    .icon(() -> new ItemStack(ITEM_67.get()))
                    .displayItems((params, output) -> {
                        output.accept(ITEM_67.get());
                        output.accept(SHARD_67.get());
                        output.accept(ORE_67.get());
                        output.accept(CHARGER_67.get());
                    })
                    .build());

    public Mod67(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        SOUNDS.register(modEventBus);
        TABS.register(modEventBus);
    }
}

