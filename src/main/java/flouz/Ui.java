package flouz;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
public class Ui {
  static final StyleSpriteSource FONT = new StyleSpriteSource.Font(Identifier.of("flouz", "ui"));
  static final int[] ACCENTS = {0xFFFF4D5E, 0xFF9B6BFF, 0xFF4FB4FF, 0xFF3DDC84};
  static final int PANEL = 0xE6141816, CARD = 0xF01C201E, WHITE = 0xFFF2F2F2, GRAY = 0xFF8C928F, LINE = 0x30FFFFFF;
  static int accent() { return ACCENTS[Visual.THEME.val[0]]; }
  static Text t(String s) { return Text.literal(s).setStyle(Style.EMPTY.withFont(FONT)); }
  static int width(String s) { return MinecraftClient.getInstance().textRenderer.getWidth(t(s)); }
  static void text(DrawContext d, String s, int x, int y, int color) {
    d.drawText(MinecraftClient.getInstance().textRenderer, t(s), x, y, color, false);
  }
  // сглаженные углы: рисуем в пикселях экрана, край с полупрозрачностью
  static void round(DrawContext d, int x, int y, int w, int h, int r, int color) {
    int k = (int) MinecraftClient.getInstance().getWindow().getScaleFactor();
    d.getMatrices().pushMatrix();
    d.getMatrices().scale(1f / k, 1f / k);
    x *= k; y *= k; w *= k; h *= k; r = Math.min(r * k, Math.min(w, h) / 2);
    for (int i = 0; i < r; i++) {
      double cut = r - Math.sqrt(r * r - (r - i - 0.5) * (r - i - 0.5));
      int full = (int) Math.ceil(cut);
      int edge = ((int) ((color >>> 24) * (full - cut)) << 24) | (color & 0xFFFFFF);
      for (int row : new int[] {y + i, y + h - i - 1}) {
        d.fill(x + full, row, x + w - full, row + 1, color);
        if (full > 0 && (edge >>> 24) > 0) {
          d.fill(x + full - 1, row, x + full, row + 1, edge);
          d.fill(x + w - full, row, x + w - full + 1, row + 1, edge);
        }
      }
    }
    d.fill(x, y + r, x + w, y + h - r, color);
    d.getMatrices().popMatrix();
  }
}
