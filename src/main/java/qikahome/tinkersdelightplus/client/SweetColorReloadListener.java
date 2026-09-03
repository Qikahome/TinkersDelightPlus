package qikahome.tinkersdelightplus.client;

import com.mojang.logging.LogUtils;
import net.minecraft.client.resources.LegacyStuffWrapper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;
import qikahome.tinkersdelightplus.TinkersDelightPlus;

import java.io.IOException;

/** Color reload listener for the sweet slime foliage */
public class SweetColorReloadListener extends SimplePreparableReloadListener<int[]> {
  private static final Logger LOGGER = LogUtils.getLogger();
  private final ResourceLocation path;

  public SweetColorReloadListener() {
    this.path = new ResourceLocation(TinkersDelightPlus.MODID, "textures/colormap/sweet_grass_color.png");
  }

  @Override
  protected int[] prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
    try {
      return LegacyStuffWrapper.getPixels(resourceManager, path);
    } catch (IOException ioexception) {
      LOGGER.error("Failed to load sweet slime colors", ioexception);
      return new int[0];
    }
  }

  @Override
  protected void apply(int[] buffer, ResourceManager resourceManager, ProfilerFiller profiler) {
    if (buffer.length != 0) {
      SweetColorizer.setGrassColor(buffer);
    }
  }
}
