package qikahome.tinkersdelightplus.mixin;

import com.cxxxxxlt.tinkers_delight.Register.ModFluids;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import slimeknights.mantle.registration.deferred.FluidDeferredRegister;
import slimeknights.mantle.registration.object.FlowingFluidObject;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.fluids.block.BurningLiquidBlock;

/**
 * 拦截 Tinkers' Delight 的 ModFluids#register：td 全部流体都经此注册。
 * 只在匹配 name 时取消原注册并走我们自己的注册链（返回值照常赋给 td 静态字段），
 * 未匹配的流体放行给原方法，行为不变。
 *
 * 原方法（td 2.0.3）：
 * <pre>
 * private static FlowingFluidObject&lt;ForgeFlowingFluid&gt; register(String name, int density, int viscosity,
 *     int temperature, int lightLevel, MapColor mapColor, int unused, float damage) {
 *   return FLUIDS.register(name).type(hot(name, density, viscosity, temperature))
 *       .block(BurningLiquidBlock.createBurning(mapColor, lightLevel, 10, damage))
 *       .bucket().flowing();
 * }
 * </pre>
 */
@Mixin(ModFluids.class)
public abstract class MixinModFluids {

  @Inject(method = "register", at = @At("HEAD"), cancellable = true, remap = false)
  private static void tinkerdelightplus$register(String name, int density, int viscosity, int temperature, int lightLevel, MapColor mapColor, int unused, float damage, CallbackInfoReturnable<FlowingFluidObject<ForgeFlowingFluid>> cir) {
    // ==== 定制区：要改哪个流体，就把它的 name 加进分支，替换属性/方块参数 ====
    if (!name.equals("syrup")) {
      return; // 其余流体放行原方法
    }
    // 例：换 syrup 的粘度/温度/密度（可按需改写）
    FluidType.Properties props = FluidType.Properties.create()
        .density(density)
        .viscosity(10000)
        .temperature(temperature)
        .descriptionId(TConstruct.makeDescriptionId("fluid", name))
        .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL_LAVA)
        .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY_LAVA);
    cir.setReturnValue(ModFluids.FLUIDS.register(name)
        .type(props)
        .block(fluid->new LiquidBlock(fluid, FluidDeferredRegister.createProperties(mapColor, lightLevel)))
        .bucket()
        .tickRate(30)
        .flowing());
    // ==============================================================
  }
}