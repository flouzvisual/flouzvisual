package flouz;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
public class Menu extends Screen {
  private static final String[] TABS = {"Визуалы", "Метки", "Рука"};
  private static final String[] AXES = {"Вправо", "Вверх", "Ближе", "Размер"};
  private static int tab = 0;
  private TextFieldWidget field;
  private String message = "Напиши X Y Z";
  Menu() { super(Text.literal("flouzvisual")); }
  private int left() { return width / 2 - 160; }
  private int top() { return height / 2 - 90; }
  @Override protected void init() {
    field = new TextFieldWidget(textRenderer, left() + 90, top() + 30, 220, 20, Text.literal("XYZ"));
    field.visible = tab == 1;
    addDrawableChild(field);
  }
  // одна и та же разметка для рисования и для нажатий
  private void layout(DrawContext c, double mx, double my) {
    int x = left(), y = top();
    for (int i = 0; i < TABS.length; i++) item(c, mx, my, x + 8, y + 30 + i * 24, 70, TABS[i], tab == i, 100 + i);
    if (tab == 0) for (int i = 0; i < Visual.NAMES.length; i++)
      item(c, mx, my, x + 90 + (i % 2) * 112, y + 30 + (i / 2) * 24, 108, Visual.NAMES[i], Visual.ON[i], i);
    if (tab == 1) {
      item(c, mx, my, x + 90, y + 56, 108, "Поставить метку", true, 200);
      item(c, mx, my, x + 202, y + 56, 108, "Убрать все", false, 201);
    }
    if (tab == 2) {
      for (int i = 0; i < 4; i++) {
        item(c, mx, my, x + 90, y + 30 + i * 24, 40, "-", false, 300 + i);
        item(c, mx, my, x + 134, y + 30 + i * 24, 132, AXES[i] + ": " + Visual.HAND[i], false, -1);
        item(c, mx, my, x + 270, y + 30 + i * 24, 40, "+", false, 310 + i);
      }
      item(c, mx, my, x + 90, y + 126, 220, "Удар: " + Visual.SWINGS[Visual.swing], true, 400);
      item(c, mx, my, x + 90, y + 150, 220, "Своя рука", Visual.ON[8], 8);
    }
  }
  private int clicked = -1;
  private void item(DrawContext c, double mx, double my, int x, int y, int w, String text, boolean on, int id) {
    boolean over = mx >= x && my >= y && mx < x + w && my < y + 20;
    if (c == null) {
      if (over) clicked = id;
      return;
    }
    c.fill(x, y, x + w, y + 20, on ? Visual.ACCENT : over ? 0xFF2A2A3A : 0xFF1A1A24);
    c.drawCenteredTextWithShadow(textRenderer, text, x + w / 2, y + 6, Visual.WHITE);
  }
  @Override public boolean mouseClicked(Click click, boolean doubled) {
    clicked = -1;
    layout(null, click.x(), click.y());
    int id = clicked;
    if (id < 0) return super.mouseClicked(click, doubled);
    if (id < 9) Visual.ON[id] = !Visual.ON[id];
    else if (id < 200) { tab = id - 100; field.visible = tab == 1; }
    else if (id == 200) mark();
    else if (id == 201) Visual.MARKS.clear();
    else if (id < 400) {
      int axis = id % 10, step = axis == 3 ? 10 : 1, sign = id >= 310 ? 1 : -1;
      Visual.HAND[axis] = Math.max(axis == 3 ? 20 : -20, Math.min(axis == 3 ? 200 : 20, Visual.HAND[axis] + sign * step));
      Visual.ON[8] = true;
    } else Visual.swing = (Visual.swing + 1) % Visual.SWINGS.length;
    Config.save();
    return true;
  }
  private void mark() {
    try {
      String[] p = field.getText().trim().split("[\\s,;]+");
      if (p.length != 3) throw new NumberFormatException();
      Visual.MARKS.add(new Vec3d(Integer.parseInt(p[0]) + 0.5, Integer.parseInt(p[1]) + 0.5, Integer.parseInt(p[2]) + 0.5));
      message = "Метка поставлена";
    } catch (NumberFormatException e) {
      message = "Нужно три числа: 100 64 -250";
    }
  }
  @Override public void render(DrawContext c, int mx, int my, float delta) {
    c.fill(left(), top(), left() + 320, top() + 180, 0xE80C0C12);
    c.drawTextWithShadow(textRenderer, "flouzvisual", left() + 10, top() + 10, Visual.ACCENT);
    c.drawTextWithShadow(textRenderer, "T: двигать элементы", left() + 190, top() + 10, 0xFF888899);
    layout(c, mx, my);
    if (tab == 1) c.drawTextWithShadow(textRenderer, message, left() + 90, top() + 84, Visual.WHITE);
    super.render(c, mx, my, delta);
  }
}
