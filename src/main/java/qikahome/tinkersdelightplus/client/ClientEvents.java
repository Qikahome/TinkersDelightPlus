package qikahome.tinkersdelightplus.client;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import qikahome.tinkersdelightplus.ModRegistry;
import qikahome.tinkersdelightplus.TinkersDelightPlus;
import vectorwing.farmersdelight.client.gui.CookingPotScreen;

/** Registers the sweet slime color handlers and colormap reload listener */
@EventBusSubscriber(modid = TinkersDelightPlus.MODID, value = Dist.CLIENT, bus = Bus.MOD)
public class ClientEvents {
    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModRegistry.tinkerCookingPotMenu.get(), CookingPotScreen::new);
            // 糖心瓜藤透明部分需 cutout，否则按 solid 渲染成黑块（原版 melon_stem 就在 ItemBlockRenderTypes 默认表里）
            ItemBlockRenderTypes.setRenderLayer(ModRegistry.sweetMelonStem.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModRegistry.attachedSweetMelonStem.get(), RenderType.cutout());
            // 甜蜜黏液流体（源/流块）translucent，同 TCon 各史莱姆流体
            ItemBlockRenderTypes.setRenderLayer(ModRegistry.sweetSlime.getStill(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(ModRegistry.sweetSlime.getFlowing(), RenderType.translucent());
        });
    }
}
