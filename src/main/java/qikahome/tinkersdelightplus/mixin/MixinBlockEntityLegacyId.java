package qikahome.tinkersdelightplus.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * 旧 TDP 存档里厨锅的方块实体 id 还是 {@code tinkers_delight_plus:cooking_pot}。
 * <p>
 * 厨锅迁到 TD 后，方块和物品有 Forge 的 {@code MissingMappingsEvent} 兜底重映射，
 * 但方块实体类型不在世界存档的注册表列表里，那个事件不会覆盖，
 * 读档时就会 {@code Skipping BlockEntity with id tinkers_delight_plus:cooking_pot}，锅里的东西全丢。
 * <p>
 * 所以在 {@code BlockEntity.loadStatic} 解析 id 之前把命名空间换成 {@code tinkers_delight}，
 * 只换 TD 真的注册过的路径（TDP 自己的内容不受影响）。
 */
@Mixin(BlockEntity.class)
public class MixinBlockEntityLegacyId {

  /** 被迁移内容的旧命名空间 */
  private static final String OLD_NAMESPACE = "tinkers_delight_plus";
  /** 迁移目标命名空间 */
  private static final String NEW_NAMESPACE = "tinkers_delight";

  @ModifyVariable(method = "loadStatic", at = @At("HEAD"), argsOnly = true)
  private static CompoundTag tinkersdelightplus$remapLegacyId(CompoundTag tag) {
    if (tag != null && tag.contains("id", Tag.TAG_STRING)) {
      ResourceLocation oldId = ResourceLocation.tryParse(tag.getString("id"));
      if (oldId != null && OLD_NAMESPACE.equals(oldId.getNamespace())) {
        ResourceLocation newId = new ResourceLocation(NEW_NAMESPACE, oldId.getPath());
        if (BuiltInRegistries.BLOCK_ENTITY_TYPE.containsKey(newId)) {
          tag.putString("id", newId.toString());
        }
      }
    }
    return tag;
  }
}
