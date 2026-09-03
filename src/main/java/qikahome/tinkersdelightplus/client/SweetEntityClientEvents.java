package qikahome.tinkersdelightplus.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import com.cxxxxxlt.tinkers_delight.Register.ModItems;
import qikahome.tinkersdelightplus.ModRegistry;
import qikahome.tinkersdelightplus.TinkersDelightPlus;
import qikahome.tinkersdelightplus.client.particle.SweetSlimeLeavesParticle;
import slimeknights.tconstruct.library.client.particle.SlimeParticle;
import slimeknights.tconstruct.world.client.TinkerSlimeRenderer;

/** Registers entity renderers for the slimes, reusing TConstruct's slime renderer */
@EventBusSubscriber(modid = TinkersDelightPlus.MODID, value = Dist.CLIENT, bus = Bus.MOD)
public class SweetEntityClientEvents {

    @SubscribeEvent
    static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // 复用 TCon 的史莱姆渲染器（含 SlimeArmorLayer 渲染头盔），metal 贴图由 isMetal() 切换
        event.registerEntityRenderer(ModRegistry.sweetSlimeEntity.get(), context -> new TinkerSlimeRenderer(context,
                TinkersDelightPlus.getResource("textures/entity/sweet_slime.png"),
                TinkersDelightPlus.getResource("textures/entity/light_candy_slime.png")));
        event.registerEntityRenderer(ModRegistry.honeySlimeEntity.get(), context -> new TinkerSlimeRenderer(context,
                TinkersDelightPlus.getResource("textures/entity/honey_slime.png"),
                TinkersDelightPlus.getResource("textures/entity/pig_iron_slime.png")));
        // 棉花糖方块：岩浆怪模型 + 方块贴图
        event.registerEntityRenderer(ModRegistry.cottonCandyCubeEntity.get(), CottonCandyCubeRenderer::new);
    }

    @SubscribeEvent
    static void registerParticleFactories(RegisterParticleProvidersEvent event) {
        // 甜蜜史莱姆：碎裂的甜蜜黏液球
        event.registerSpecial(ModRegistry.sweetSlimeParticle.get(), new SlimeParticle.Factory(ModRegistry.sweetSlimeBall.get()));
        // 蜂蜜史莱姆：碎裂的蜂蜜黏液球（隐藏物品，仅作粒子贴图）
        event.registerSpecial(ModRegistry.honeySlimeParticle.get(), new SlimeParticle.Factory(ModRegistry.honeySlimeBall.get()));
        // 棉花糖方块：碎裂的 Tinkers' Delight 棉花糖
        event.registerSpecial(ModRegistry.cottonCandyParticle.get(), new SlimeParticle.Factory(ModItems.COTTON_CANDY.get()));
        // 甜蜜黏液叶下落花瓣：sweet_slime_leaves 贴图
        event.registerSpriteSet(ModRegistry.sweetSlimeLeavesParticle.get(), sprites ->
                (type, level, x, y, z, xSpeed, ySpeed, zSpeed) -> new SweetSlimeLeavesParticle(level, x, y, z, sprites));
    }
}
