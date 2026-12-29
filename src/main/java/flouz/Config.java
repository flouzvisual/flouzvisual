package flouz;
import java.nio.file.*;
import net.fabricmc.loader.api.FabricLoader;
public class Config {
  static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("flouzvisual2.txt"); }
  static void save() {
    StringBuilder out = new StringBuilder();
    for (Mod m : Visual.MODS) {
      out.append(m.name).append(';').append(m.on).append(';').append(m.x).append(';').append(m.y);
      for (int v : m.val) out.append(';').append(v);
      out.append('\n');
    }
    try { Files.writeString(file(), out.toString()); } catch (Exception ignored) {}
  }
  static void load() {
    try {
      for (String line : Files.readAllLines(file())) {
        String[] s = line.split(";");
        for (Mod m : Visual.MODS) if (m.name.equals(s[0]) && s.length == 4 + m.val.length) {
          m.on = Boolean.parseBoolean(s[1]);
          m.x = Integer.parseInt(s[2]);
          m.y = Integer.parseInt(s[3]);
          for (int i = 0; i < m.val.length; i++) m.val[i] = Integer.parseInt(s[4 + i]);
        }
      }
    } catch (Exception ignored) {}
  }
}
