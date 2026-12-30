package flouz;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;
import static flouz.Ui.*;
public class Menu extends Screen {
  private static final String[] CATS = {"Визуал", "HUD", "Утилиты", "PvP", "Метки"};
  private static final String[][] MODES = {{"Обычный", "Крутой", "Толчок", "Волчок"}, {"Красный", "Фиолет", "Синий", "Зелёный"}};
  private static int cat = 0;
  private record Hit(int x, int y, int w, int h, Runnable run) {}
  private final List<Hit> hits = new ArrayList<>();
  private TextFieldWidget field, pass;
  private int scroll, max, slide = -1;
  private Mod slideMod;
  Menu() { super(Text.literal("flouzvisual")); }
  private int left() { return width / 2 - 200; }
  private int top() { return height / 2 - 120; }
  @Override protected void init() {
    field = new TextFieldWidget(textRenderer, left() + 108, top() + 212, 140, 18, Text.literal("X Y Z"));
    addDrawableChild(field);
    pass = new TextFieldWidget(textRenderer, left() + 108, top() + 212, 180, 18, Text.literal("пароль"));
    pass.setMaxLength(64);
    addDrawableChild(pass);
  }
  private void toggle(DrawContext c, int x, int y, boolean on) {
    round(c, x, y, 20, 10, 5, on ? accent() : 0xFF3A403D);
    round(c, x + (on ? 11 : 1), y + 1, 8, 8, 4, WHITE);
  }
  @Override public void render(DrawContext c, int mx, int my, float delta) {
    hits.clear();
    int x = left(), y = top();
    round(c, x, y, 400, 240, 10, PANEL);
    round(c, x + 8, y + 8, 86, 30, 6, CARD);
    text(c, "flouzvisual", x + 16, y + 13, accent());
    text(c, "версия 5", x + 16, y + 24, GRAY);
    for (int i = 0; i < CATS.length; i++) {
      final int n = i;
      int by = y + 48 + i * 24;
      if (cat == i) round(c, x + 8, by, 86, 20, 6, accent());
      text(c, CATS[i], x + 18, by + 6, cat == i ? WHITE : GRAY);
      hits.add(new Hit(x + 8, by, 86, 20, () -> { cat = n; scroll = 0; }));
    }
    text(c, "T: двигать", x + 16, y + 222, GRAY);
    boolean marks = cat == 4;
    pass.visible = cat == 2;
    field.visible = marks;
    int bottom = marks || cat == 2 ? y + 206 : y + 232;
    if (slide >= 0 && GLFW.glfwGetMouseButton(client.getWindow().getHandle(), 0) == GLFW.GLFW_PRESS) {
      float part = Math.max(0, Math.min(1, (mx - slideX) / 60f));
      slideMod.val[slide] = Math.round(slideMod.min[slide] + part * (slideMod.max[slide] - slideMod.min[slide]));
    } else if (slide >= 0) {
      slide = -1;
      Config.save();
    }
    c.enableScissor(x + 100, y + 8, x + 394, bottom);
    int[] col = {y + 8 - scroll, y + 8 - scroll};
    for (Mod m : Visual.MODS) {
      if (m.cat != cat) continue;
      int k = col[0] <= col[1] ? 0 : 1;
      int cx = x + 102 + k * 146, cy = col[k], ch = 32 + (m.open ? m.val.length * 16 : 0);
      round(c, cx, cy, 142, ch, 7, CARD);
      round(c, cx + 7, cy + 11, 7, 7, 3, m.on ? accent() : GRAY);
      text(c, m.name, cx + 19, cy + 6, m.on ? WHITE : GRAY);
      c.getMatrices().pushMatrix();
      c.getMatrices().translate(cx + 19, cy + 18);
      c.getMatrices().scale(0.75f, 0.75f);
      text(c, m.desc, 0, 0, GRAY);
      c.getMatrices().popMatrix();
      if (m.val.length > 0) {
        text(c, m.open ? "▲" : "▼", cx + 103, cy + 7, GRAY);
        add(cx + 98, cy, 17, 28, bottom, () -> m.open = !m.open);
      }
      if (m != Visual.THEME) {
        toggle(c, cx + 116, cy + 6, m.on);
        add(cx, cy, 98, 28, bottom, () -> m.on = !m.on);
        add(cx + 115, cy, 27, 28, bottom, () -> m.on = !m.on);
      }
      for (int i = 0; i < (m.open ? m.val.length : 0); i++) {
        final int n = i;
        int ry = cy + 30 + i * 16;
        text(c, m.sn[i], cx + 8, ry + 3, WHITE);
        boolean mode = m.sn[i].equals("Удар") || m.sn[i].equals("Цвет");
        if (mode) {
          String s = MODES[m.sn[i].equals("Удар") ? 0 : 1][m.val[i]];
          round(c, cx + 134 - width(s) - 8, ry, width(s) + 8, 13, 4, 0xFF3A2428);
          text(c, s, cx + 134 - width(s) - 4, ry + 3, accent());
          add(cx, ry, 142, 15, bottom, () -> m.val[n] = (m.val[n] + 1) % 4);
        } else {
          int sx = cx + 74, fill = 60 * (m.val[i] - m.min[i]) / (m.max[i] - m.min[i]);
          String v = String.valueOf(m.val[i]);
          text(c, v, sx - 5 - width(v), ry + 3, GRAY);
          round(c, sx, ry + 5, 60, 3, 1, LINE);
          round(c, sx, ry + 5, Math.max(2, fill), 3, 1, accent());
          round(c, sx + fill - 3, ry + 3, 7, 7, 3, WHITE);
          add(sx - 3, ry, 68, 14, bottom, () -> { slideMod = m; slide = n; slideX = sx; });
        }
      }
      col[k] += ch + 4;
    }
    c.disableScissor();
    max = Math.max(0, Math.max(col[0], col[1]) + scroll - bottom);
    if (marks) {
      button(c, x + 252, y + 212, 70, "Поставить", () -> {
        String[] p = field.getText().trim().split("[\\s,;]+");
        try {
          Visual.MARKS.add(new Vec3d(Integer.parseInt(p[0]) + 0.5, Integer.parseInt(p[1]) + 0.5, Integer.parseInt(p[2]) + 0.5));
        } catch (RuntimeException e) {
          field.setText("");
        }
      });
      button(c, x + 326, y + 212, 66, "Убрать все", Visual.MARKS::clear);
    }
    if (cat == 2) button(c, x + 294, y + 212, 98, "Сохранить пароль", () -> {
      Config.password(pass.getText().trim());
      pass.setText("");
    });
    super.render(c, mx, my, delta);
  }
  private int slideX;
  private void add(int x, int y, int w, int h, int bottom, Runnable r) {
    if (y + h <= bottom && y >= top()) hits.add(new Hit(x, y, w, h, r));
  }
  private void button(DrawContext c, int x, int y, int w, String s, Runnable r) {
    round(c, x, y, w, 18, 5, accent());
    text(c, s, x + (w - width(s)) / 2, y + 5, WHITE);
    hits.add(new Hit(x, y, w, 18, r));
  }
  @Override public boolean mouseClicked(Click click, boolean doubled) {
    for (int i = hits.size() - 1; i >= 0; i--) {
      Hit h = hits.get(i);
      if (click.x() >= h.x && click.y() >= h.y && click.x() < h.x + h.w && click.y() < h.y + h.h) {
        h.run.run();
        Config.save();
        return true;
      }
    }
    return super.mouseClicked(click, doubled);
  }
  @Override public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
    scroll = Math.max(0, Math.min(max, scroll - (int) (vertical * 18)));
    return true;
  }
}
