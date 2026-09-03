package qikahome.tinkersdelightplus.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.CherryParticle;
import net.minecraft.client.particle.SpriteSet;

/** 甜蜜黏液叶下落花瓣：直接继承原版 CherryParticle，复用其全部物理/渲染，仅更换为甜蜜色 12 帧花瓣贴图 */
public class SweetSlimeLeavesParticle extends CherryParticle {
    public SweetSlimeLeavesParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
        super(level, x, y, z, sprites);
    }
}