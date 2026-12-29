package flouz;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.TntEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;
public class Visual implements ClientModInitializer {
  public static final String[] NAMES = {"Панель", "Координаты", "Броня", "Клавиши", "Таймер TNT", "Метки", "Игрок", "Инвентарь", "Своя рука"};
  public static final boolean[] ON = {true, true, true, true, true, true, true, true, false};
  public static final String[] SWINGS = {"Обычный", "Крутой", "Толчок", "Волчок"};
  public static int swing = 0;
  public static final int[] HAND = {0, 0, 0, 100};
  // позиции: панель, xyz, броня, клавиши, игрок, инвентарь
  static final int[][] POS = {{8, 8}, {8, 300}, {8, 200}, {300, 200}, {8, 40}, {300, 40}};
  static final int[][] SIZE = {{220, 14}, {110, 14}, {50, 68}, {48, 32}, {60, 80}, {146, 56}};
  static final int[] SHOW = {0, 1, 2, 3, 6, 7};
  private static int grabbed = -1, gx, gy;
  public static final List<Vec3d> MARKS = new ArrayList<>();
  static final int ACCENT = 0xFF9B6BFF, WHITE = 0xFFFFFFFF, BACK = 0xC0101018;
  @Override public void onInitializeClient() {
    KeyBinding key = KeyBindingHelper.registerKeyBinding(
        new KeyBinding("flouzvisual open", GLFW.GLFW_KEY_K, KeyBinding.Category.MISC));
    Config.load();
    ClientTickEvents.END_CLIENT_TICK.register(c -> {
      while (key.wasPressed()) c.setScreen(new Menu());
    });
    HudElementRegistry.addLast(Identifier.of("flouzvisual", "hud"),
        (context, tick) -> draw(context, tick.getTickProgress(false)));
  }
  static void box(DrawContext d, String s, int x, int y, int color) {
    var font = MinecraftClient.getInstance().textRenderer;
    d.fill(x - 4, y - 3, x + font.getWidth(s) + 4, y + 11, BACK);
    d.drawTextWithShadow(font, s, x, y, color);
  }
  static void draw(DrawContext d, float delta) {
    MinecraftClient c = MinecraftClient.getInstance();
    if (c.player == null || c.world == null || c.options.hudHidden) return;
    int w = d.getScaledWindowWidth(), h = d.getScaledWindowHeight();
    drag(c, w, h);
    if (ON[0]) {
      var entry = c.getNetworkHandler() == null ? null : c.getNetworkHandler().getPlayerListEntry(c.player.getUuid());
      box(d, "flouzvisual | " + c.getSession().getUsername() + " | " + c.getCurrentFps() + " fps | "
          + (entry == null ? 0 : entry.getLatency()) + " ping", POS[0][0] + 4, POS[0][1] + 3, ACCENT);
    }
    if (ON[1]) box(d, "XYZ: " + c.player.getBlockX() + " " + c.player.getBlockY() + " " + c.player.getBlockZ(), POS[1][0] + 4, POS[1][1] + 3, WHITE);
    if (ON[2]) {
      int y = POS[2][1];
      for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
        ItemStack s = c.player.getEquippedStack(slot);
        if (!s.isEmpty()) {
          d.drawItem(s, POS[2][0], y);
          if (s.isDamageable()) box(d, String.valueOf(s.getMaxDamage() - s.getDamage()), POS[2][0] + 22, y + 4, WHITE);
        }
        y += 17;
      }
    }
    if (ON[3]) {
      var o = c.options;
      int x = POS[3][0], y = POS[3][1];
      key(d, "W", x + 16, y, o.forwardKey.isPressed());
      key(d, "A", x, y + 16, o.leftKey.isPressed());
      key(d, "S", x + 16, y + 16, o.backKey.isPressed());
      key(d, "D", x + 32, y + 16, o.rightKey.isPressed());
    }
    if (ON[6]) {
      int x = POS[4][0], y = POS[4][1];
      d.fill(x, y, x + 60, y + 80, BACK);
      InventoryScreen.drawEntity(d, x, y, x + 60, y + 68, 28, 0.0625f, x + 30, y + 34, c.player);
      d.drawTextWithShadow(c.textRenderer, "HP " + (int) Math.ceil(c.player.getHealth()), x + 16, y + 69, ACCENT);
    }
    if (ON[7]) {
      int x = POS[5][0], y = POS[5][1];
      d.fill(x, y, x + 146, y + 56, BACK);
      for (int i = 0; i < 27; i++) {
        ItemStack s = c.player.getInventory().getStack(i + 9);
        int sx = x + 2 + (i % 9) * 16, sy = y + 4 + (i / 9) * 16;
        d.drawItem(s, sx, sy);
        d.drawStackOverlay(c.textRenderer, s, sx, sy);
      }
    }
    if (ON[4]) for (Entity e : c.world.getEntities()) {
      if (e instanceof TntEntity tnt && c.player.canSee(tnt))
        label(d, delta, tnt.getLerpedPos(delta).add(0, 1.3, 0),
            String.format("TNT %.1f", Math.max(0, tnt.getFuse() - delta) / 20f), 0xFFFF5555);
    }
    if (ON[5]) for (int i = 0; i < MARKS.size(); i++) {
      Vec3d m = MARKS.get(i);
      int dist = (int) m.distanceTo(c.player.getCameraPosVec(delta));
      label(d, delta, m, "◆ Метка " + (i + 1) + " [" + dist + "м]", ACCENT);
    }
  }
  // перетаскивание мышкой, когда открыт чат (клавиша T)
  static void drag(MinecraftClient c, int w, int h) {
    boolean down = c.currentScreen instanceof ChatScreen
        && GLFW.glfwGetMouseButton(c.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
    if (!down) {
      if (grabbed >= 0) Config.save();
      grabbed = -1;
      return;
    }
    int mx = (int) (c.mouse.getX() * w / c.getWindow().getWidth());
    int my = (int) (c.mouse.getY() * h / c.getWindow().getHeight());
    if (grabbed < 0) for (int i = 0; i < POS.length; i++) {
      if (ON[SHOW[i]] && mx >= POS[i][0] && my >= POS[i][1] && mx < POS[i][0] + SIZE[i][0] && my < POS[i][1] + SIZE[i][1]) {
        grabbed = i;
        gx = mx - POS[i][0];
        gy = my - POS[i][1];
      }
    }
    if (grabbed >= 0) {
      POS[grabbed][0] = Math.max(0, Math.min(w - 20, mx - gx));
      POS[grabbed][1] = Math.max(0, Math.min(h - 12, my - gy));
    }
  }
  static void key(DrawContext d, String s, int x, int y, boolean down) {
    d.fill(x, y, x + 14, y + 14, down ? ACCENT : BACK);
    d.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, s, x + 4, y + 3, WHITE);
  }
  // перевод точки мира в точку на экране
  static void label(DrawContext d, float delta, Vec3d pos, String s, int color) {
    MinecraftClient c = MinecraftClient.getInstance();
    Vec3d r = pos.subtract(c.player.getCameraPosVec(delta));
    double yaw = Math.toRadians(c.player.getYaw(delta)), pitch = Math.toRadians(c.player.getPitch(delta));
    double side = -r.x * Math.cos(yaw) - r.z * Math.sin(yaw);
    double flat = -r.x * Math.sin(yaw) + r.z * Math.cos(yaw);
    double front = flat * Math.cos(pitch) - r.y * Math.sin(pitch);
    double up = r.y * Math.cos(pitch) + flat * Math.sin(pitch);
    if (front < 0.1) return;
    int w = d.getScaledWindowWidth(), h = d.getScaledWindowHeight();
    double k = h / 2.0 / Math.tan(Math.toRadians(c.options.getFov().getValue()) / 2);
    int x = (int) (w / 2.0 + side / front * k), y = (int) (h / 2.0 - up / front * k);
    if (x < 0 || x > w || y < 0 || y > h) return;
    box(d, s, x - c.textRenderer.getWidth(s) / 2, y, color);
  }
}
