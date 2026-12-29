package flouz;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
public class Visual implements ClientModInitializer {
  public static boolean fps = true;
  @Override public void onInitializeClient() {
    KeyBinding key = KeyBindingHelper.registerKeyBinding(
        new KeyBinding("flouzvisual menu", GLFW.GLFW_KEY_RIGHT_SHIFT, KeyBinding.Category.MISC));
    ClientTickEvents.END_CLIENT_TICK.register(c -> {
      while (key.wasPressed()) c.setScreen(new Menu());
    });
    HudElementRegistry.addLast(Identifier.of("flouzvisual", "fps"), (context, tick) -> {
      MinecraftClient c = MinecraftClient.getInstance();
      if (fps) context.drawTextWithShadow(c.textRenderer, "FPS: " + c.getCurrentFps(), 6, 6, 0xFF9B6BFF);
    });
  }
}
