package qikahome.tinkersdelightplus.client;

import net.minecraft.core.BlockPos;

/** Data class to handle all sweet slime colors */
public class SweetColorizer {
  /** Buffer of 16x16 color gradients loaded from the colormap */
  private static int[] colors = new int[65536];

  /** Color used when the position is null, such as when rendering an item */
  public static final int DEFAULT_COLOR = 0xFFC65A90;

  public static final float LOOP = 256; // after how many blocks the pattern loops
  public static final BlockPos LOOP_OFFSET = BlockPos.containing(SweetColorizer.LOOP / 2, 0, SweetColorizer.LOOP / 2);

  /** Updates the colors from the colormap */
  public static void setGrassColor(int[] colors) {
    SweetColorizer.colors = colors;
  }

  /**
   * Position dependant sweet slime foliage color
   */
  public static int getColorForPos(BlockPos pos) {
    if (pos == null) {
      return DEFAULT_COLOR;
    }
    float x = Math.abs((LOOP - (Math.abs(pos.getX()) % (2 * LOOP))) / LOOP);
    float z = Math.abs((LOOP - (Math.abs(pos.getZ()) % (2 * LOOP))) / LOOP);

    if (x < z) {
      float tmp = x;
      x = z;
      z = tmp;
    }

    return colors[(int) (x * 255f) << 8 | (int) (z * 255f)];
  }
}
