package flouz;
import java.nio.file.*;
import net.fabricmc.loader.api.FabricLoader;
public class Config {
  static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("flouzvisual3.txt"); }
  static Path login() { return FabricLoader.getInstance().getConfigDir().resolve("flouzvisual-login.txt"); }
  static String password() {
    try { return Files.readString(login()).trim(); } catch (Exception e) { return ""; }
  }
  static void password(String p) {
    try { Files.writeString(login(), p); } catch (Exception ignored) {}
  }
  static void save() {
    StringBuilder out = new StringBuilder();
    for (Mod m : Visual.MODS) {
      out.append(m.name).append(';').append(m.on).append(';').append(m.x).append(';').append(m.y).append(';').append(m.size);
      for (int v : m.val) out.append(';').append(v);
      out.append('\n');
    }
    try { Files.writeString(file(), out.toString()); } catch (Exception ignored) {}
  }
  static void load() {
    try {
      for (String line : Files.readAllLines(file())) {
        String[] s = line.split(";");
        for (Mod m : Visual.MODS) if (m.name.equals(s[0]) && s.length == 5 + m.val.length) {
          m.on = Boolean.parseBoolean(s[1]);
          m.x = Integer.parseInt(s[2]);
          m.y = Integer.parseInt(s[3]);
          m.size = Integer.parseInt(s[4]);
          for (int i = 0; i < m.val.length; i++) m.val[i] = Integer.parseInt(s[5 + i]);
        }
      }
    } catch (Exception ignored) {}
  }
}
