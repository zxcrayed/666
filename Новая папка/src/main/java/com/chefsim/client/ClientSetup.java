package com.chefsim.client;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import com.chefsim.ChefSim;
import com.chefsim.Content;
import com.chefsim.CustomerEntity;
import com.chefsim.CustomerType;
import com.chefsim.TolyanEntity;

@Mod.EventBusSubscriber(modid = ChefSim.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    private static ResourceLocation skin(String n) { return new ResourceLocation(ChefSim.ID, "textures/entity/" + n + ".png"); }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        CustomerType[] types = CustomerType.values();
        ResourceLocation[] tex = new ResourceLocation[types.length];
        for (int i = 0; i < types.length; i++) tex[i] = skin(types[i].skin);
        ResourceLocation toly = skin("tolyan");
        e.registerEntityRenderer(Content.CUSTOMER.get(),
                ctx -> new SkinRenderer<CustomerEntity>(ctx, ent -> tex[Math.min(ent.getTypeIndex(), tex.length - 1)]));
        e.registerEntityRenderer(Content.TOLYAN.get(),
                ctx -> new SkinRenderer<TolyanEntity>(ctx, ent -> toly));
    }

    @SubscribeEvent
    public static void overlays(RegisterGuiOverlaysEvent e) {
        e.registerAboveAll("chef_hud", (gui, g, pt, w, h) -> Hud.render(g));
    }
}
