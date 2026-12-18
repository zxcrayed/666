package com.chefsim;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import com.chefsim.net.Net;

@Mod(ChefSim.ID)
public class ChefSim {
    public static final String ID = "chefsim";

    public ChefSim() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        Content.register(bus);
        Net.init();
        bus.addListener(this::attributes);
        MinecraftForge.EVENT_BUS.register(new ServerEvents());
    }

    private void attributes(EntityAttributeCreationEvent e) {
        e.put(Content.CUSTOMER.get(), CustomerEntity.attrs());
        e.put(Content.TOLYAN.get(), TolyanEntity.attrs());
    }
}
