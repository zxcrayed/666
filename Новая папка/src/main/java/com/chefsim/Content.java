package com.chefsim;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class Content {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ChefSim.ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ChefSim.ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ChefSim.ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ChefSim.ID);

    public static final RegistryObject<Block> REGISTER_BLOCK = BLOCKS.register("cash_register", () -> new ChefBlock(0));
    public static final RegistryObject<Block> STATION_BLOCK = BLOCKS.register("cooking_station", () -> new ChefBlock(1));
    public static final RegistryObject<Item> REGISTER_ITEM = ITEMS.register("cash_register",
            () -> new BlockItem(REGISTER_BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<Item> STATION_ITEM = ITEMS.register("cooking_station",
            () -> new BlockItem(STATION_BLOCK.get(), new Item.Properties()));

    public static final Map<Dish, RegistryObject<Item>> DISHES = new EnumMap<>(Dish.class);
    static {
        for (Dish d : Dish.values()) DISHES.put(d, ITEMS.register(d.id, () -> new DishItem(d)));
    }

    public static final RegistryObject<EntityType<CustomerEntity>> CUSTOMER = ENTITIES.register("customer",
            () -> EntityType.Builder.<CustomerEntity>of(CustomerEntity::new, MobCategory.MISC)
                    .sized(0.6f, 1.8f).clientTrackingRange(10).build("customer"));
    public static final RegistryObject<EntityType<TolyanEntity>> TOLYAN = ENTITIES.register("tolyan",
            () -> EntityType.Builder.<TolyanEntity>of(TolyanEntity::new, MobCategory.MISC)
                    .sized(0.6f, 1.8f).clientTrackingRange(10).build("tolyan"));
    public static final RegistryObject<Item> TOLYAN_EGG = ITEMS.register("tolyan_spawn_egg",
            () -> new ForgeSpawnEggItem(TOLYAN, 0xC87A32, 0x333333, new Item.Properties()));

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.literal("Chef Simulator"))
            .icon(() -> new ItemStack(REGISTER_ITEM.get()))
            .displayItems((params, out) -> {
                out.accept(REGISTER_ITEM.get());
                out.accept(STATION_ITEM.get());
                out.accept(TOLYAN_EGG.get());
                for (RegistryObject<Item> i : DISHES.values()) out.accept(i.get());
            }).build());

    public static void register(IEventBus bus) {
        BLOCKS.register(bus); ITEMS.register(bus); ENTITIES.register(bus); TABS.register(bus);
    }
    private Content() {}
}
