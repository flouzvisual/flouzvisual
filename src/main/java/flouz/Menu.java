package flouz;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
public class Menu extends Screen {
  Menu() { super(Text.literal("flouzvisual")); }
  @Override protected void init() {
    addDrawableChild(ButtonWidget.builder(label(), b -> {
      Visual.fps = !Visual.fps;
      b.setMessage(label());
    }).dimensions(width / 2 - 100, height / 2 - 10, 200, 20).build());
  }
  private Text label() { return Text.literal("FPS: " + (Visual.fps ? "вкл" : "выкл")); }
  @Override public void render(DrawContext c, int mx, int my, float delta) {
    super.render(c, mx, my, delta);
    c.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 34, 0xFF9B6BFF);
  }
}
