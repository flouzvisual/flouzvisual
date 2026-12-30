package flouz;
public class Mod {
  public final String name, desc;
  public final int cat, w, h;
  public boolean on, open;
  public int size = 100;
  public int x, y;
  public final String[] sn;
  public final int[] val, min, max;
  // настройка: {название, значение, минимум, максимум}
  Mod(int cat, String name, String desc, boolean on, int x, int y, int w, int h, Object[]... s) {
    this.cat = cat; this.name = name; this.desc = desc; this.on = on;
    this.x = x; this.y = y; this.w = w; this.h = h;
    sn = new String[s.length]; val = new int[s.length]; min = new int[s.length]; max = new int[s.length];
    for (int i = 0; i < s.length; i++) {
      sn[i] = (String) s[i][0]; val[i] = (int) s[i][1]; min[i] = (int) s[i][2]; max[i] = (int) s[i][3];
    }
  }
}
