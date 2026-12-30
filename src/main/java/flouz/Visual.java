package flouz;
import java.time.LocalTime;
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
import net.minecraft.entity.*;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.ActionResult;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;
import static flouz.Ui.*;
public class Visual implements ClientModInitializer {
  static Object[] s(String n, int v, int min, int max) { return new Object[] {n, v, min, max}; }
  static final Mod BAR = new Mod(1, "Панель", "Ник, FPS и пинг сверху", true, 200, 6, 240, 18);
  static final Mod TARGET = new Mod(3, "Карточка игрока", "Голова, ник и здоровье", true, 260, 230, 120, 30);
  static final Mod ARMOR = new Mod(1, "Броня", "Броня и её прочность", true, 400, 300, 88, 26);
  static final Mod INV = new Mod(1, "Инвентарь", "Твой инвентарь на экране", true, 470, 250, 164, 56);
  static final Mod POTIONS = new Mod(1, "Зелья", "Эффекты и время", true, 530, 40, 100, 40);
  static final Mod COOL = new Mod(3, "Кулдауны", "Перезарядка предметов", true, 8, 130, 100, 40);
  static final Mod INFO = new Mod(1, "Инфо", "Координаты, скорость, время", true, 8, 340, 190, 16);
  static final Mod KEYS = new Mod(1, "Клавиши", "WASD и мышь", true, 8, 60, 52, 52);
  static final Mod WARN = new Mod(3, "Броня на исходе", "Предупреждение о прочности", true, 0, 0, 0, 0, s("Порог %", 20, 5, 90));
  static final Mod TNT = new Mod(3, "Таймер TNT", "Секунды до взрыва", true, 0, 0, 0, 0);
  static final Mod MARK = new Mod(4, "Метки", "Точки по координатам", true, 0, 0, 0, 0);
  public static final Mod HAND = new Mod(0, "Своя рука", "Положение и удары", false, 0, 0, 0, 0,
      s("Вправо", 0, -20, 20), s("Вверх", 0, -20, 20), s("Ближе", 0, -20, 20), s("Размер %", 100, 20, 200), s("Удар", 0, 0, 3));
  static final Mod CROSS = new Mod(0, "Прицел", "Свой прицел", false, 0, 0, 0, 0, s("Размер", 4, 1, 12), s("Отступ", 2, 0, 8));
  static final Mod HURT = new Mod(0, "Мало HP", "Красные края экрана", true, 0, 0, 0, 0, s("При HP", 8, 2, 18));
  static final Mod THEME = new Mod(0, "Тема", "Цвет клиента", true, 0, 0, 0, 0, s("Цвет", 0, 0, 3));
  static final Mod SPRINT = new Mod(3, "Авто-спринт", "Бег без зажатия клавиши", false, 0, 0, 0, 0);
  static final Mod HITFX = new Mod(3, "Эффект удара", "Искры при ударе", true, 0, 0, 0, 0, s("Сила", 1, 1, 5));
  static final Mod CPS = new Mod(3, "CPS и комбо", "Клики и серия ударов", true, 300, 320, 90, 16);
  static final Mod LOGIN = new Mod(2, "Автологин", "Только на FunTime", false, 0, 0, 0, 0);
  private static final List<Long> CLICKS = new ArrayList<>();
  private static int combo, loginWait = -1;
  private static long lastHit;
  private static boolean wasAttack;
  static final Mod[] MODS = {SPRINT, HITFX, CPS, LOGIN, HAND, CROSS, HURT, THEME, BAR, TARGET, ARMOR, INV, POTIONS, COOL, INFO, KEYS, WARN, TNT, MARK};
  static final List<Vec3d> MARKS = new ArrayList<>();
  private static Mod grabbed;
  private static int gx, gy;
  @Override public void onInitializeClient() {
    Config.load();
    KeyBinding key = KeyBindingHelper.registerKeyBinding(
        new KeyBinding("flouzvisual open", GLFW.GLFW_KEY_K, KeyBinding.Category.MISC));
    ClientTickEvents.END_CLIENT_TICK.register(c -> {
      while (key.wasPressed()) c.setScreen(new Menu());
      if (SPRINT.on && c.player != null && c.options.forwardKey.isPressed()) c.options.sprintKey.setPressed(true);
      boolean attack = c.options.attackKey.isPressed();
      if (attack && !wasAttack) CLICKS.add(System.currentTimeMillis());
      wasAttack = attack;
      if (loginWait > 0 && --loginWait == 0 && c.getNetworkHandler() != null && c.getCurrentServerEntry() != null
          && c.getCurrentServerEntry().address.toLowerCase().contains("funtime")) {
        String pass = Config.password();
        if (!pass.isEmpty()) c.getNetworkHandler().sendChatCommand("login " + pass);
      }
    });
    ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> loginWait = LOGIN.on ? 60 : -1);
    AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
      if (world.isClient() && player instanceof net.minecraft.client.network.ClientPlayerEntity me && entity instanceof LivingEntity) {
        combo = System.currentTimeMillis() - lastHit < 2000 ? combo + 1 : 1;
        lastHit = System.currentTimeMillis();
        if (HITFX.on) for (int i = 0; i < HITFX.val[0]; i++) me.addCritParticles(entity);
      }
      return ActionResult.PASS;
    });
    // колёсико меняет размер элемента, когда открыт чат
    ScreenEvents.AFTER_INIT.register((client, screen, sw, sh) -> {
      if (screen instanceof ChatScreen) ScreenMouseEvents.allowMouseScroll(screen).register((s, mx, my, hor, ver) -> {
        for (Mod m : MODS) if (over(m, mx, my)) {
          m.size = Math.max(50, Math.min(200, m.size + (ver > 0 ? 10 : -10)));
          Config.save();
          return false;
        }
        return true;
      });
    });
    HudElementRegistry.addLast(Identifier.of("flouzvisual", "hud"), (d, tick) -> draw(d, tick.getTickProgress(false)));
  }
  static boolean over(Mod m, double mx, double my) {
    return m.on && m.w > 0 && mx >= m.x && my >= m.y && mx < m.x + m.w * m.size / 100 && my < m.y + m.h * m.size / 100;
  }
  static void push(DrawContext d, Mod m) {
    d.getMatrices().pushMatrix();
    d.getMatrices().translate(m.x, m.y);
    d.getMatrices().scale(m.size / 100f, m.size / 100f);
    d.getMatrices().translate(-m.x, -m.y);
  }
  static void pop(DrawContext d) { d.getMatrices().popMatrix(); }
  static void panel(DrawContext d, int x, int y, int w, int h) { round(d, x, y, w, h, 5, PANEL); }
  static int list(DrawContext d, Mod m, String title) {
    panel(d, m.x, m.y, m.w, m.h);
    text(d, title, m.x + 8, m.y + 5, WHITE);
    d.fill(m.x + m.w - 12, m.y + 6, m.x + m.w - 7, m.y + 11, accent());
    return m.y + 19;
  }
  static void draw(DrawContext d, float delta) {
    MinecraftClient c = MinecraftClient.getInstance();
    var p = c.player;
    if (p == null || c.world == null || c.options.hudHidden) return;
    int w = d.getScaledWindowWidth(), h = d.getScaledWindowHeight();
    drag(c, w, h);
    if (HURT.on && p.getHealth() <= HURT.val[0]) for (int i = 0; i < 12; i++) {
      int col = ((60 - i * 5) << 24) | 0xFF2030;
      d.fill(i * 3, 0, i * 3 + 3, h, col);
      d.fill(w - i * 3 - 3, 0, w - i * 3, h, col);
    }
    push(d, BAR);
    if (BAR.on) {
      var e = c.getNetworkHandler() == null ? null : c.getNetworkHandler().getPlayerListEntry(p.getUuid());
      String[] parts = {"flouzvisual", c.getSession().getUsername(), c.getCurrentFps() + " fps", (e == null ? 0 : e.getLatency()) + " ping"};
      int total = 14;
      for (String s : parts) total += width(s) + 16;
      panel(d, BAR.x, BAR.y, total, 18);
      int x = BAR.x + 8;
      for (int i = 0; i < 4; i++) {
        round(d, x, BAR.y + 6, 6, 6, 3, accent());
        text(d, parts[i], x + 9, BAR.y + 5, i < 2 ? WHITE : GRAY);
        x += width(parts[i]) + 18;
        if (i < 3) d.fill(x - 5, BAR.y + 5, x - 4, BAR.y + 13, LINE);
      }
    }
    pop(d);
    push(d, TARGET);
    if (TARGET.on) {
      LivingEntity t = c.targetedEntity instanceof LivingEntity l ? l : p;
      int x = TARGET.x, y = TARGET.y;
      panel(d, x, y, 120, 30);
      String name = t.getName().getString();
      d.enableScissor(x + 30, y, x + 92, y + 30);
      text(d, name, x + 31, y + 6, WHITE);
      d.disableScissor();
      float part = Math.min(1, t.getHealth() / t.getMaxHealth());
      round(d, x + 31, y + 20, 60, 4, 2, LINE);
      round(d, x + 31, y + 20, Math.max(4, (int) (60 * part)), 4, 2, accent());
      d.fill(x + 96, y + 7, x + 97, y + 23, LINE);
      text(d, String.valueOf((int) Math.ceil(t.getHealth())), x + 101, y + 11, accent());
      pop(d);
      float z = TARGET.size / 100f;
      InventoryScreen.drawEntity(d, x + (int) (5 * z), y + (int) (5 * z), x + (int) (25 * z), y + (int) (25 * z),
          (int) (34 * z), 0.68f, x + 15 * z, y + 15 * z, t);
      push(d, TARGET);
    }
    pop(d);
    push(d, ARMOR);
    int i = 0;
    boolean low = false;
    if (ARMOR.on) panel(d, ARMOR.x, ARMOR.y, 88, 26);
    for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
      ItemStack s = p.getEquippedStack(slot);
      float part = s.isDamageable() ? 1f - (float) s.getDamage() / s.getMaxDamage() : 1;
      if (s.isDamageable() && part * 100 < WARN.val[0]) low = true;
      if (ARMOR.on && !s.isEmpty()) {
        int x = ARMOR.x + 5 + i * 20;
        d.drawItem(s, x, ARMOR.y + 3);
        round(d, x + 1, ARMOR.y + 21, Math.max(2, (int) (14 * part)), 2, 1, part > 0.5f ? 0xFF4CE06A : part > 0.2f ? 0xFFFFC940 : 0xFFFF4040);
      }
      i++;
    }
    pop(d);
    if (WARN.on && low) {
      String s = "Броня на исходе!";
      panel(d, w / 2 - width(s) / 2 - 8, h / 2 + 30, width(s) + 16, 17);
      text(d, s, w / 2 - width(s) / 2, h / 2 + 34, accent());
    }
    push(d, INV);
    if (INV.on) {
      panel(d, INV.x, INV.y, 164, 56);
      for (int k = 1; k < 9; k++) d.fill(INV.x + 1 + k * 18, INV.y + 4, INV.x + 2 + k * 18, INV.y + 52, 0x18FFFFFF);
      for (int k = 0; k < 27; k++) {
        ItemStack s = p.getInventory().getStack(k + 9);
        int x = INV.x + 3 + (k % 9) * 18, y = INV.y + 3 + (k / 9) * 17;
        d.drawItem(s, x, y);
        d.drawStackOverlay(c.textRenderer, s, x, y);
      }
    }
    pop(d);
    push(d, POTIONS);
    if (POTIONS.on && !p.getStatusEffects().isEmpty()) {
      int count = p.getStatusEffects().size();
      panel(d, POTIONS.x, POTIONS.y, 100, 20 + count * 12);
      text(d, "Зелья", POTIONS.x + 8, POTIONS.y + 5, WHITE);
      int y = POTIONS.y + 19;
      for (var e : p.getStatusEffects()) {
        int sec = e.getDuration() / 20;
        String time = e.isInfinite() ? "∞" : sec / 60 + ":" + String.format("%02d", sec % 60);
        text(d, e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1), POTIONS.x + 8, y, GRAY);
        text(d, time, POTIONS.x + 92 - width(time), y, accent());
        y += 12;
      }
    }
    pop(d);
    push(d, COOL);
    if (COOL.on) {
      int y = list(d, COOL, "Кулдауны");
      List<net.minecraft.item.Item> seen = new ArrayList<>();
      for (int k = 0; k < 36 && seen.size() < 1; k++) {
        ItemStack s = p.getInventory().getStack(k);
        float left = s.isEmpty() ? 0 : p.getItemCooldownManager().getCooldownProgress(s, delta);
        if (left > 0) {
          seen.add(s.getItem());
          d.drawItem(s, COOL.x + 6, y);
          text(d, (int) (left * 100) + "%", COOL.x + 28, y + 4, accent());
        }
      }
      if (seen.isEmpty()) text(d, "пусто", COOL.x + 8, y + 3, GRAY);
    }
    pop(d);
    push(d, INFO);
    if (INFO.on) {
      double speed = Math.hypot(p.getX() - p.lastX, p.getZ() - p.lastZ) * 20;
      String s = p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ() + "  |  " + String.format("%.1f б/с", speed)
          + "  |  " + String.format("%tR", LocalTime.now());
      panel(d, INFO.x, INFO.y, width(s) + 16, 16);
      text(d, s, INFO.x + 8, INFO.y + 4, WHITE);
    }
    pop(d);
    push(d, KEYS);
    if (KEYS.on) {
      var o = c.options;
      key(d, "W", 18, 0, 16, o.forwardKey.isPressed());
      key(d, "A", 0, 18, 16, o.leftKey.isPressed());
      key(d, "S", 18, 18, 16, o.backKey.isPressed());
      key(d, "D", 36, 18, 16, o.rightKey.isPressed());
      key(d, "ЛКМ", 0, 36, 25, o.attackKey.isPressed());
      key(d, "ПКМ", 27, 36, 25, o.useKey.isPressed());
    }
    pop(d);
    if (CPS.on) {
      long now = System.currentTimeMillis();
      CLICKS.removeIf(time -> now - time > 1000);
      String s = CLICKS.size() + " CPS  |  комбо " + (now - lastHit < 2000 ? combo : 0);
      push(d, CPS);
      panel(d, CPS.x, CPS.y, width(s) + 16, 16);
      text(d, s, CPS.x + 8, CPS.y + 4, WHITE);
      pop(d);
    }
    if (CROSS.on) {
      int x = w / 2, y = h / 2, len = CROSS.val[0], gap = CROSS.val[1];
      d.fill(x - gap - len, y, x - gap, y + 1, accent());
      d.fill(x + gap + 1, y, x + gap + len + 1, y + 1, accent());
      d.fill(x, y - gap - len, x + 1, y - gap, accent());
      d.fill(x, y + gap + 1, x + 1, y + gap + len + 1, accent());
    }
    if (TNT.on) for (Entity e : c.world.getEntities()) {
      if (e instanceof TntEntity tnt && p.canSee(tnt)) label(d, delta, tnt.getLerpedPos(delta).add(0, 1.3, 0),
          String.format("TNT %.1f", Math.max(0, tnt.getFuse() - delta) / 20f));
    }
    if (MARK.on) for (int k = 0; k < MARKS.size(); k++) {
      Vec3d m = MARKS.get(k);
      label(d, delta, m, "◆ Метка " + (k + 1) + "  " + (int) m.distanceTo(p.getCameraPosVec(delta)) + "м");
    }
  }
  static void key(DrawContext d, String s, int dx, int dy, int w, boolean down) {
    round(d, KEYS.x + dx, KEYS.y + dy, w, 16, 3, down ? accent() : PANEL);
    text(d, s, KEYS.x + dx + (w - width(s)) / 2, KEYS.y + dy + 4, WHITE);
  }
  static void label(DrawContext d, float delta, Vec3d pos, String s) {
    MinecraftClient c = MinecraftClient.getInstance();
    Vec3d r = pos.subtract(c.player.getCameraPosVec(delta));
    double yaw = Math.toRadians(c.player.getYaw(delta)), pitch = Math.toRadians(c.player.getPitch(delta));
    double side = -r.x * Math.cos(yaw) - r.z * Math.sin(yaw), flat = -r.x * Math.sin(yaw) + r.z * Math.cos(yaw);
    double front = flat * Math.cos(pitch) - r.y * Math.sin(pitch), up = r.y * Math.cos(pitch) + flat * Math.sin(pitch);
    if (front < 0.1) return;
    int w = d.getScaledWindowWidth(), h = d.getScaledWindowHeight();
    double k = h / 2.0 / Math.tan(Math.toRadians(c.options.getFov().getValue()) / 2);
    int x = (int) (w / 2.0 + side / front * k), y = (int) (h / 2.0 - up / front * k);
    if (x < 0 || x > w || y < 0 || y > h) return;
    int tw = width(s);
    panel(d, x - tw / 2 - 6, y - 8, tw + 12, 16);
    text(d, s, x - tw / 2, y - 4, accent());
  }
  static void drag(MinecraftClient c, int w, int h) {
    for (Mod m : MODS) if (m.w > 0) {
      m.x = Math.max(0, Math.min(m.x, w - 20));
      m.y = Math.max(0, Math.min(m.y, h - 12));
    }
    if (!(c.currentScreen instanceof ChatScreen)
        || GLFW.glfwGetMouseButton(c.getWindow().getHandle(), 0) != GLFW.GLFW_PRESS) {
      if (grabbed != null) Config.save();
      grabbed = null;
      return;
    }
    int mx = (int) (c.mouse.getX() * w / c.getWindow().getWidth()), my = (int) (c.mouse.getY() * h / c.getWindow().getHeight());
    if (grabbed == null) for (Mod m : MODS) if (over(m, mx, my)) {
      grabbed = m; gx = mx - m.x; gy = my - m.y;
    }
    if (grabbed != null) { grabbed.x = mx - gx; grabbed.y = my - gy; }
  }
}
