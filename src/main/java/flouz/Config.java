package flouz;
import java.nio.file.*;
import net.fabricmc.loader.api.FabricLoader;
public class Config {
  static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("flouzvisual.txt"); }
  static int[] values() {
    int[] v = new int[26];
    int n = 0;
    for (boolean b : Visual.ON) v[n++] = b ? 1 : 0;
    for (int[] p : Visual.POS) { v[n++] = p[0]; v[n++] = p[1]; }
    for (int x : Visual.HAND) v[n++] = x;
    v[n] = Visual.swing;
    return v;
  }
  static void save() {
    StringBuilder s = new StringBuilder();
    for (int x : values()) s.append(x).append(' ');
    try { Files.writeString(file(), s.toString()); } catch (Exception ignored) {}
  }
  static void load() {
    try {
      String[] s = Files.readString(file()).trim().split(" ");
      if (s.length != 26) return;
      int n = 0;
      for (int i = 0; i < Visual.ON.length; i++) Visual.ON[i] = s[n++].equals("1");
      for (int[] p : Visual.POS) { p[0] = Integer.parseInt(s[n++]); p[1] = Integer.parseInt(s[n++]); }
      for (int i = 0; i < 4; i++) Visual.HAND[i] = Integer.parseInt(s[n++]);
      Visual.swing = Integer.parseInt(s[n]);
    } catch (Exception ignored) {}
  }
}
