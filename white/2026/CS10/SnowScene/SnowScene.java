import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.*;
import javax.imageio.ImageIO;
import javax.sound.midi.*;
import javax.swing.*;

/*
 * ==========================================================================
 *  SnowScene  --  a tiny holiday scene + music library.
 *
 *  You do NOT need to read or change this file. Write your code in
 *  MyScene.java. (But you're welcome to peek!)
 *
 *  Window: 900 x 600.  (0,0) is the TOP-LEFT corner. x goes right, y goes down.
 *  Pictures live in the "media" folder. Run Gallery.java to see them all.
 * ==========================================================================
 */
public class SnowScene {
    public static final int WIDTH = 900;
    public static final int HEIGHT = 600;

    // ---------------- things students call ----------------

    /** Opens the scene window. (Drawing anything opens it automatically too.) */
    public void openScene() { Stage.open(); }

    /** A colour name ("navy", "#3366cc"), "sunset"/"night" gradients, or a picture name from media ("aurora"). */
    public void setBackground(String name) { Stage.open(); Stage.setBackground(name); }

    /** Adds snowy hills along the bottom of the scene. */
    public void addGround() { addGround("white"); }

    /** Adds hills along the bottom in any colour. */
    public void addGround(String color) { Stage.open(); Stage.groundColor = Stage.color(color); }

    /** Writes text on the scene and gives it back so you can change it later. */
    public Text addText(String words, int x, int y) { return addText(words, x, y, 32, "white"); }

    public Text addText(String words, int x, int y, int size, String color) {
        Text t = new Text(words, size, color);
        t.draw(x, y);
        return t;
    }

    /** Waits this many milliseconds (1000 = one second). Great inside loops for animation. */
    public void pause(int ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    /** A random whole number from low to high (both included). */
    public int random(int low, int high) { return low + Stage.rng.nextInt(high - low + 1); }

    /** Saves a picture of the scene right now, e.g. saveImage("myscene.png"). */
    public void saveImage(String filename) { Stage.saveImage(filename); }

    /** Removes every picture, text and snowstorm (background stays). */
    public void clearScene() { Stage.things.clear(); Stage.storms.clear(); }

    // ---------------- media folder lookup (used by everything) ----------------

    static File mediaDir() {
        String[] tries = { "media", "../media", "src/media", "SnowScene/media", "../SnowScene/media" };
        for (String t : tries) {
            File f = new File(t);
            if (f.isDirectory()) return f;
        }
        try { // next to the compiled classes
            File here = new File(SnowScene.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            for (int i = 0; i < 5 && here != null; i++, here = here.getParentFile()) {
                File f = new File(here, "media");
                if (f.isDirectory()) return f;
            }
        } catch (Exception ignored) { }
        throw new RuntimeException("Can't find the 'media' folder. It should be in your project folder "
                + "(next to src). Working directory is: " + new File(".").getAbsolutePath());
    }

    private static final Map<String, BufferedImage> cache = new HashMap<>();

    static synchronized BufferedImage loadImage(String name) {
        String key = name.toLowerCase().trim();
        if (cache.containsKey(key)) return cache.get(key);
        File dir = mediaDir();
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                String fn = f.getName(), lower = fn.toLowerCase();
                int dot = lower.lastIndexOf('.');
                if (dot > 0 && lower.substring(0, dot).equals(key) && lower.matches(".*\\.(png|jpg|jpeg|gif|bmp)")) {
                    try {
                        BufferedImage img = ImageIO.read(f);
                        cache.put(key, img);
                        return img;
                    } catch (Exception e) {
                        throw new RuntimeException("Couldn't read picture " + fn + ": " + e.getMessage());
                    }
                }
            }
        }
        return null;
    }

    static List<String> mediaNames() {
        List<String> names = new ArrayList<>();
        File[] files = mediaDir().listFiles();
        if (files != null) for (File f : files) {
            String n = f.getName().toLowerCase();
            if (n.matches(".*\\.(png|jpg|jpeg|gif|bmp)")) names.add(f.getName().substring(0, n.lastIndexOf('.')));
        }
        Collections.sort(names);
        return names;
    }

// ==========================================================================
//  The stage: window, animation clock, drawing.
// ==========================================================================
static class Stage {
    static final int W = SnowScene.WIDTH, H = SnowScene.HEIGHT;
    static final List<Thing> things = new CopyOnWriteArrayList<>();
    static final List<SnowStorm> storms = new CopyOnWriteArrayList<>();
    static final Random rng = new Random();
    static Color bgColor = new Color(20, 30, 70), bgColor2 = null;
    static BufferedImage bgImage = null;
    static Color groundColor = null;
    static JPanel panel;
    static boolean opened = false;
    static double time = 0;

    private static final Object OPEN_LOCK = new Object();

    static void open() {
        synchronized (OPEN_LOCK) {
            if (opened) return;
            opened = true;
        }
        if (!GraphicsEnvironment.isHeadless()) {
            try {
                SwingUtilities.invokeAndWait(() -> {
                    JFrame frame = new JFrame("SnowScene");
                    panel = new JPanel() {
                        @Override protected void paintComponent(Graphics g) {
                            render((Graphics2D) g);
                        }
                    };
                    panel.setPreferredSize(new Dimension(W, H));
                    frame.add(panel);
                    frame.setResizable(false);
                    frame.pack();
                    frame.setLocationRelativeTo(null);
                    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                    frame.setVisible(true);
                });
            } catch (Exception e) { throw new RuntimeException(e); }
        }
        Thread clock = new Thread(() -> {
            long last = System.nanoTime();
            while (true) {
                try { Thread.sleep(16); } catch (InterruptedException e) { return; }
                long now = System.nanoTime();
                double dt = Math.min(0.1, (now - last) / 1e9);
                last = now;
                tick(dt);
                if (panel != null) panel.repaint();
            }
        }, "SnowScene clock");
        clock.setDaemon(true);
        clock.start();
    }

    static synchronized void tick(double dt) {
        time += dt;
        for (Thing t : things) t.update(dt);
        for (SnowStorm s : storms) s.update(dt);
    }

    static void add(Thing t) { open(); if (!things.contains(t)) things.add(t); }

    static void setBackground(String name) {
        String n = name.toLowerCase().trim();
        bgImage = null; bgColor2 = null;
        if (n.equals("sunset")) { bgColor = new Color(40, 30, 90); bgColor2 = new Color(250, 140, 80); return; }
        if (n.equals("night")) { bgColor = new Color(5, 5, 25); bgColor2 = new Color(30, 50, 110); return; }
        if (n.equals("day")) { bgColor = new Color(70, 140, 230); bgColor2 = new Color(190, 225, 255); return; }
        Color c = colorOrNull(n);
        if (c != null) { bgColor = c; return; }
        BufferedImage img = SnowScene.loadImage(n);
        if (img == null) throw new IllegalArgumentException("setBackground: \"" + name + "\" is not a colour or a "
                + "picture in the media folder. Try \"navy\", \"sunset\", \"aurora\" ... (run Gallery.java to see pictures)");
        bgImage = img;
    }

    static final Map<String, Color> COLORS = new LinkedHashMap<>();
    static {
        Object[][] list = {
            {"white", Color.WHITE}, {"black", Color.BLACK}, {"red", new Color(210, 30, 40)},
            {"green", new Color(30, 150, 60)}, {"darkgreen", new Color(10, 80, 35)}, {"blue", new Color(40, 90, 220)},
            {"navy", new Color(15, 25, 80)}, {"darkblue", new Color(10, 15, 50)}, {"sky", new Color(120, 190, 250)},
            {"lightblue", new Color(190, 225, 255)}, {"purple", new Color(110, 50, 160)}, {"pink", new Color(250, 150, 190)},
            {"orange", new Color(250, 140, 30)}, {"yellow", new Color(250, 220, 40)}, {"gold", new Color(230, 180, 40)},
            {"silver", new Color(200, 200, 210)}, {"gray", Color.GRAY}, {"grey", Color.GRAY},
            {"brown", new Color(120, 70, 30)}, {"snow", new Color(245, 250, 255)}, {"midnight", new Color(8, 10, 35)},
        };
        for (Object[] p : list) COLORS.put((String) p[0], (Color) p[1]);
    }

    static Color colorOrNull(String name) {
        String n = name.toLowerCase().trim();
        if (COLORS.containsKey(n)) return COLORS.get(n);
        if (n.matches("#[0-9a-f]{6}")) return new Color(Integer.parseInt(n.substring(1), 16));
        return null;
    }

    static Color color(String name) {
        Color c = colorOrNull(name);
        if (c == null) throw new IllegalArgumentException("Unknown colour \"" + name + "\". Try one of "
                + COLORS.keySet() + " or a hex code like \"#ff8800\"");
        return c;
    }

    static synchronized void render(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        // background
        if (bgImage != null) {
            double s = Math.max((double) W / bgImage.getWidth(), (double) H / bgImage.getHeight());
            int iw = (int) Math.ceil(bgImage.getWidth() * s), ih = (int) Math.ceil(bgImage.getHeight() * s);
            g.drawImage(bgImage, (W - iw) / 2, (H - ih) / 2, iw, ih, null);
        } else if (bgColor2 != null) {
            g.setPaint(new GradientPaint(0, 0, bgColor, 0, H, bgColor2));
            g.fillRect(0, 0, W, H);
        } else {
            g.setColor(bgColor);
            g.fillRect(0, 0, W, H);
        }
        // ground
        if (groundColor != null) {
            Path2D hills = new Path2D.Double();
            hills.moveTo(0, H);
            for (int x = 0; x <= W; x += 10)
                hills.lineTo(x, H - 90 + 18 * Math.sin(x / 110.0) + 10 * Math.sin(x / 47.0 + 1));
            hills.lineTo(W, H);
            hills.closePath();
            g.setColor(groundColor);
            g.fill(hills);
        }
        for (Thing t : things) if (t.visible) t.draw((Graphics2D) g.create());
        for (SnowStorm s : storms) s.draw(g);
    }

    static void saveImage(String filename) {
        open();
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        render(g);
        g.dispose();
        try {
            ImageIO.write(img, "png", new File(filename));
            System.out.println("Saved " + new File(filename).getAbsolutePath());
        } catch (Exception e) { throw new RuntimeException("Couldn't save " + filename + ": " + e.getMessage()); }
    }
}

/** Anything that sits on the stage. */
static abstract class Thing {
    double x, y;
    boolean visible = true;
    abstract void update(double dt);
    abstract void draw(Graphics2D g);
}

// ==========================================================================
//  Pictures
// ==========================================================================

/** Any picture from the media folder:  Picture p = new Picture("penguin"); */
public static class Picture extends Thing {
    private final String name;
    private final BufferedImage img;
    double w, h;
    private boolean flipped, wobbling, bobbing, spinning, pulsing;
    private double angle = 0, t = 0;
    private final Deque<double[]> glides = new ArrayDeque<>(); // {targetX, targetY, seconds}
    private double[] glide;      // current glide
    private double gx0, gy0, gElapsed;
    private String speech;
    private double speechLeft;

    public Picture(String name) {
        this.name = name;
        BufferedImage im = SnowScene.loadImage(name);
        if (im == null) throw new IllegalArgumentException("There's no picture called \"" + name
                + "\" in the media folder. Run Gallery.java to see the names you can use.");
        img = im;
        setSize(100);
        x = -1000; y = -1000;
    }

    /** Puts the picture on the scene with its top-left corner at (x, y). */
    public void draw(int x, int y) { moveTo(x, y); Stage.add(this); visible = true; }

    /** Jumps straight to (x, y). Cancels any glides. */
    public void moveTo(int x, int y) { synchronized (Stage.class) { glides.clear(); glide = null; this.x = x; this.y = y; } }

    /** Jumps by dx, dy from where it is now. */
    public void moveBy(int dx, int dy) { moveTo((int) x + dx, (int) y + dy); }

    /** Slides smoothly to (x, y) over ms milliseconds. Several glides line up one after another. */
    public void glideTo(int x, int y, int ms) {
        synchronized (Stage.class) { glides.add(new double[] { x, y, Math.max(1, ms) / 1000.0, 0 }); }
    }

    /** Slides by dx, dy over ms milliseconds (after any glides already lined up). */
    public void glideBy(int dx, int dy, int ms) {
        synchronized (Stage.class) { glides.add(new double[] { dx, dy, Math.max(1, ms) / 1000.0, 1 }); }
    }

    /** True while the picture still has glides to do. */
    public boolean isMoving() { return glide != null || !glides.isEmpty(); }

    /** A quick hop. */
    public void jump() { glideBy(0, -60, 200); glideBy(0, 60, 200); }

    /** Makes it this many pixels wide (height keeps the same shape). */
    public void setSize(int width) { w = width; h = width * img.getHeight() / (double) img.getWidth(); }

    public int getX() { return (int) x; }
    public int getY() { return (int) y; }
    public int getWidth() { return (int) w; }
    public int getHeight() { return (int) h; }

    /** Mirror image -- face the other way. */
    public void flip() { flipped = !flipped; }

    public void wobble() { wobbling = true; }
    public void bob() { bobbing = true; }
    public void spin() { spinning = true; }
    public void pulse() { pulsing = true; }

    /** Stops wobble / bob / spin / pulse (glides keep going). */
    public void stopAnimating() { wobbling = bobbing = spinning = pulsing = false; angle = 0; }

    /** Shows a speech bubble for 2 seconds. */
    public void say(String words) { say(words, 2000); }
    public void say(String words, int ms) { speech = words; speechLeft = ms / 1000.0; }

    public void hide() { visible = false; }
    public void show() { visible = true; }
    public void remove() { Stage.things.remove(this); }

    @Override void update(double dt) {
        t += dt;
        if (spinning) angle += dt * 3;
        if (speechLeft > 0) speechLeft -= dt;
        if (glide == null && !glides.isEmpty()) {
            glide = glides.poll();
            gx0 = x; gy0 = y; gElapsed = 0;
            if (glide[3] == 1) { glide[0] += x; glide[1] += y; } // glideBy -> absolute
        }
        if (glide != null) {
            gElapsed += dt;
            double f = Math.min(1, gElapsed / glide[2]);
            x = gx0 + (glide[0] - gx0) * f;
            y = gy0 + (glide[1] - gy0) * f;
            if (f >= 1) glide = null;
        }
    }

    @Override void draw(Graphics2D g) {
        double cx = x + w / 2, cy = y + h / 2;
        if (bobbing) cy += Math.sin(t * 4) * 8;
        double a = angle + (wobbling ? Math.sin(t * 7) * 0.2 : 0);
        double s = pulsing ? 1 + 0.12 * Math.sin(t * 5) : 1;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(cx, cy);
        g2.rotate(a);
        g2.scale(flipped ? -s : s, s);
        g2.drawImage(img, (int) (-w / 2), (int) (-h / 2), (int) w, (int) h, null);
        drawExtras(g2, w, h, t);
        g2.dispose();
        if (speechLeft > 0 && speech != null) drawBubble(g, speech, cx, y - 8);
    }

    /** Subclasses can draw on top of the picture (local coords, centre = 0,0). */
    void drawExtras(Graphics2D g, double w, double h, double t) { }

    private static void drawBubble(Graphics2D g, String text, double cx, double bottom) {
        g.setFont(new Font("SansSerif", Font.BOLD, 20));
        FontMetrics fm = g.getFontMetrics();
        int tw = fm.stringWidth(text) + 20, th = 34;
        int bx = (int) (cx - tw / 2), by = (int) (bottom - th - 12);
        g.setColor(Color.WHITE);
        g.fillRoundRect(bx, by, tw, th, 18, 18);
        g.fillPolygon(new int[] { (int) cx - 8, (int) cx + 8, (int) cx }, new int[] { by + th - 1, by + th - 1, by + th + 12 }, 3);
        g.setColor(Color.BLACK);
        g.drawRoundRect(bx, by, tw, th, 18, 18);
        g.drawString(text, bx + 10, by + 24);
    }

    @Override public String toString() { return "Picture(" + name + ")"; }
}

/** A Christmas tree with twinkling lights. */
public static class ChristmasTree extends Picture {
    private final double[][] lights = new double[18][3]; // fx, fy, phase
    private boolean lightsOn = true;
    private static final Color[] BULBS = { Color.RED, Color.YELLOW, new Color(80, 180, 255), Color.MAGENTA, Color.ORANGE, Color.WHITE };

    public ChristmasTree() {
        super("tree");
        Random r = new Random();
        for (double[] L : lights) {
            double fy = 0.28 + r.nextDouble() * 0.5;
            double half = 0.06 + (fy - 0.22) * 0.55;
            L[0] = (r.nextDouble() * 2 - 1) * half;
            L[1] = fy - 0.5;
            L[2] = r.nextDouble() * 10;
        }
    }

    public void lightsOn() { lightsOn = true; }
    public void lightsOff() { lightsOn = false; }

    @Override void drawExtras(Graphics2D g, double w, double h, double t) {
        if (!lightsOn) return;
        double r = Math.max(2.5, w / 32);
        for (int i = 0; i < lights.length; i++) {
            double[] L = lights[i];
            double glow = Math.sin(t * 3 + L[2]);
            if (glow < -0.2) continue; // blink off
            Color c = BULBS[(i + (int) (t * 1.5 + L[2])) % BULBS.length];
            double px = L[0] * w, py = L[1] * h;
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 90));
            g.fill(new Ellipse2D.Double(px - r * 2, py - r * 2, r * 4, r * 4));
            g.setColor(c);
            g.fill(new Ellipse2D.Double(px - r, py - r, r * 2, r * 2));
        }
    }
}

public static class Dog extends Picture {
    public Dog() { super("dog"); }
    public void bark() { say("Woof!", 1000); jump(); }
}

public static class Reindeer extends Picture {
    public Reindeer() { super("reindeer"); }
    /** Bobs across the sky and off the right side of the scene. */
    public void fly() { bob(); glideTo(SnowScene.WIDTH + 50, getY(), 4000); }
}

public static class Snowman extends Picture { public Snowman() { super("snowman"); } }
public static class Present extends Picture { public Present() { super("present"); } }
public static class Star extends Picture { public Star() { super("star"); } }
public static class Santa extends Picture {
    public Santa() { super("santa"); }
    public void hoHoHo() { say("Ho ho ho!"); wobble(); }
}

/** Words on the scene. Change them any time with setText -- great for counters. */
public static class Text extends Thing {
    private String words;
    private int size;
    private Color color;

    Text(String words, int size, String color) { this.words = words; this.size = size; this.color = Stage.color(color); }

    public void draw(int x, int y) { moveTo(x, y); Stage.add(this); }
    public void moveTo(int x, int y) { this.x = x; this.y = y; }
    public void setText(String words) { this.words = words; }
    public void setSize(int size) { this.size = size; }
    public void setColor(String color) { this.color = Stage.color(color); }
    public void hide() { visible = false; }
    public void show() { visible = true; }

    @Override void update(double dt) { }

    @Override void draw(Graphics2D g) {
        g.setFont(new Font("SansSerif", Font.BOLD, size));
        g.setColor(new Color(0, 0, 0, 120));
        g.drawString(words, (int) x + 2, (int) y + 2);
        g.setColor(color);
        g.drawString(words, (int) x, (int) y);
    }
}

// ==========================================================================
//  Snow
// ==========================================================================
public static class SnowStorm {
    private static final int MAX = 1500;
    private final double[][] flakes = new double[MAX][5]; // x, y, size, speed, phase
    private final boolean[] alive = new boolean[MAX];
    private int strength = 100;
    private double wind = 0, t = 0;
    private boolean running = false;
    private final Random r = new Random();

    /** Starts snowing. */
    public void start() {
        Stage.open();
        if (!Stage.storms.contains(this)) Stage.storms.add(this);
        running = true;
        for (int i = 0; i < strength; i++) if (!alive[i]) spawn(i, true);
    }

    /** Stops new snow (what's already falling keeps falling). */
    public void stop() { running = false; }

    /** How many snowflakes: 0 (none) up to 1500 (blizzard!). Default 100. */
    public void setStrength(int n) {
        strength = Math.max(0, Math.min(MAX, n));
        if (running) for (int i = 0; i < strength; i++) if (!alive[i]) spawn(i, false);
    }

    /** Sideways push: negative blows left, positive blows right. Try -100 to 100. */
    public void setWind(int w) { wind = w; }

    private void spawn(int i, boolean anywhere) {
        double[] f = flakes[i];
        f[0] = r.nextDouble() * (Stage.W + 200) - 100;
        f[1] = anywhere ? r.nextDouble() * Stage.H : -10 - r.nextDouble() * Stage.H;
        f[2] = 2 + r.nextDouble() * 4;
        f[3] = 30 + f[2] * 18;
        f[4] = r.nextDouble() * 6.28;
        alive[i] = true;
    }

    synchronized void update(double dt) {
        t += dt;
        for (int i = 0; i < MAX; i++) {
            if (!alive[i]) continue;
            double[] f = flakes[i];
            f[1] += f[3] * dt;
            f[0] += (wind * (f[2] / 4) + Math.sin(t * 1.5 + f[4]) * 15) * dt;
            if (f[0] < -100) f[0] += Stage.W + 200;
            if (f[0] > Stage.W + 100) f[0] -= Stage.W + 200;
            if (f[1] > Stage.H + 10) {
                if (running && i < strength) { spawn(i, false); f[1] = -10; }
                else alive[i] = false;
            }
        }
    }

    synchronized void draw(Graphics2D g) {
        for (int i = 0; i < MAX; i++) {
            if (!alive[i]) continue;
            double[] f = flakes[i];
            int a = (int) (140 + f[2] * 20);
            g.setColor(new Color(255, 255, 255, Math.min(255, a)));
            g.fill(new Ellipse2D.Double(f[0], f[1], f[2], f[2]));
        }
    }
}

// ==========================================================================
//  Music
// ==========================================================================

/*
 *  new Song("E E E4 | E E E4 | E G C D | E2")
 *
 *  C D E F G A B   notes (octave 4 = middle C)      R  rest
 *  # or b after    sharp / flat:  F#  Bb
 *  ' and ,         up / down an octave:  C'  G,,
 *  number          length: 1 2 4 8 16 (no number = 8, an eighth note)
 *  . after number  dotted:  E4.
 *  |               bar line (ignored, just for reading)
 *  [CEG]2          chord
 */
public static class Song {
    private static Synthesizer synth;
    private static boolean midiBroken = false;
    private static int nextChannel = 0;
    private static final int PPQ = 96;

    static final Map<String, Integer> INSTRUMENTS = new LinkedHashMap<>();
    static {
        Object[][] list = {
            {"piano", 0}, {"bells", 14}, {"musicbox", 10}, {"celesta", 8}, {"glockenspiel", 9}, {"xylophone", 13},
            {"organ", 19}, {"strings", 48}, {"violin", 40}, {"cello", 42}, {"harp", 46}, {"choir", 52},
            {"flute", 73}, {"panflute", 75}, {"whistle", 78}, {"clarinet", 71}, {"sax", 65}, {"trumpet", 56},
            {"trombone", 57}, {"tuba", 58}, {"frenchhorn", 60}, {"guitar", 24}, {"electricguitar", 29},
            {"bass", 32}, {"banjo", 105}, {"kalimba", 108}, {"steeldrum", 114}, {"synth", 80}, {"sleighbells", -1},
        };
        for (Object[] p : list) INSTRUMENTS.put((String) p[0], (Integer) p[1]);
    }

    private final String notes;
    private final List<int[]> parsed; // {pitch or -1 rest or -2 X, ticks}  chords: multiple pitches share start
    private final int channel;
    private String instrument = "piano";
    private int tempo = 120, shift = 0, volume = 90;
    private Sequencer seq;

    public Song(String notes) {
        this.notes = notes;
        this.parsed = parse(notes);
        int c = nextChannel++ % 15;
        channel = c >= 9 ? c + 1 : c; // skip channel 9 (drums)
    }

    /** Pick a sound: piano, bells, musicbox, tuba, choir, sleighbells, ... */
    public void setInstrument(String name) {
        String n = name.toLowerCase().replace(" ", "");
        if (!INSTRUMENTS.containsKey(n))
            throw new IllegalArgumentException("Unknown instrument \"" + name + "\". Choose from: " + INSTRUMENTS.keySet());
        instrument = n;
    }

    /** Beats per minute (default 120). Can change while playing. */
    public void setTempo(int bpm) { tempo = Math.max(20, bpm); if (seq != null) seq.setTempoInBPM(tempo); }

    /** Shift every note up (+) or down (-) by this many half steps. Takes effect next time it plays. */
    public void transpose(int halfSteps) { shift += halfSteps; }

    /** 0 to 100. Takes effect next time it plays. */
    public void setVolume(int v) { volume = Math.max(0, Math.min(100, v)); }

    /** Plays once. Your program keeps going while it plays. */
    public void play() { loop(1); }

    /** Plays this many times in a row. */
    public void loop(int times) { prepare(times); if (seq != null) seq.start(); }

    /** Plays forever (until stop()). */
    public void loopForever() { loop(0); }

    /** Plays once and waits until it's finished. */
    public void playAndWait() { play(); waitUntilDone(); }

    public void waitUntilDone() {
        while (isPlaying()) { try { Thread.sleep(20); } catch (InterruptedException e) { return; } }
    }

    public boolean isPlaying() { return seq != null && seq.isRunning(); }

    public void stop() { if (seq != null) seq.stop(); }

    /** Starts several songs at exactly the same moment:  Song.playTogether(melody, bass); */
    public static void playTogether(Song... songs) {
        for (Song s : songs) s.prepare(1);
        for (Song s : songs) if (s.seq != null) s.seq.start();
    }

    // ---- internals ----

    private static final Pattern CHORD = Pattern.compile("\\[([^\\]]+)\\](\\d+)?(\\.)?");
    private static final Pattern NOTE = Pattern.compile("([A-GRX])(#|b)?([',]*)(\\d+)?(\\.)?");
    private static final Pattern INNER = Pattern.compile("([A-G])(#|b)?([',]*)");

    static List<int[]> parse(String s) {
        List<int[]> out = new ArrayList<>();
        for (String tok : s.replace("|", " ").trim().split("\\s+")) {
            if (tok.isEmpty()) continue;
            Matcher m;
            if ((m = CHORD.matcher(tok)).matches()) {
                int ticks = ticks(m.group(2), m.group(3) != null, tok);
                Matcher in = INNER.matcher(m.group(1));
                List<Integer> pitches = new ArrayList<>();
                int pos = 0;
                while (in.find() && in.start() == pos) { pitches.add(pitch(in.group(1), in.group(2), in.group(3))); pos = in.end(); }
                if (pos != m.group(1).length() || pitches.isEmpty())
                    throw new IllegalArgumentException("Song: can't understand chord \"" + tok + "\". Example: [CEG]4");
                for (int i = 0; i < pitches.size(); i++)
                    out.add(new int[] { pitches.get(i), i == pitches.size() - 1 ? ticks : 0, ticks });
            } else if ((m = NOTE.matcher(tok)).matches()) {
                int ticks = ticks(m.group(4), m.group(5) != null, tok);
                String L = m.group(1);
                int p = L.equals("R") ? -1 : L.equals("X") ? -2 : pitch(L, m.group(2), m.group(3));
                out.add(new int[] { p, ticks, ticks });
            } else {
                String hint = tok.matches("[a-g].*") ? " (notes are CAPITAL letters; b means flat)" : "";
                throw new IllegalArgumentException("Song: can't understand \"" + tok + "\"" + hint
                        + ". Examples: C  E4  F#8  Bb2  G'  C,  R4  [CEG]2");
            }
        }
        return out;
    }

    private static int ticks(String len, boolean dotted, String tok) {
        int n = len == null ? 8 : Integer.parseInt(len);
        if (n != 1 && n != 2 && n != 4 && n != 8 && n != 16 && n != 32)
            throw new IllegalArgumentException("Song: \"" + tok + "\" -- length must be 1, 2, 4, 8, 16 or 32");
        int t = PPQ * 4 / n;
        return dotted ? t * 3 / 2 : t;
    }

    private static int pitch(String letter, String acc, String marks) {
        int base = "C D EF G A B".indexOf(letter.charAt(0));
        int p = 60 + base;
        if ("#".equals(acc)) p++;
        if ("b".equals(acc)) p--;
        if (marks != null) for (char c : marks.toCharArray()) p += (c == '\'') ? 12 : -12;
        return p;
    }

    private static synchronized Synthesizer synth() {
        if (synth == null && !midiBroken) {
            try {
                Synthesizer s = MidiSystem.getSynthesizer();
                s.open();
                synth = s;
            } catch (Exception e) {
                midiBroken = true;
                System.err.println("(No sound available on this computer: " + e.getMessage() + ")");
            }
        }
        return synth;
    }

    private void prepare(int times) {
        Synthesizer sy = synth();
        if (sy == null) return;
        try {
            if (seq == null) {
                seq = MidiSystem.getSequencer(false);
                seq.open();
                seq.getTransmitter().setReceiver(sy.getReceiver());
            }
            seq.stop();
            boolean drums = instrument.equals("sleighbells");
            int ch = drums ? 9 : channel;
            Sequence sq = new Sequence(Sequence.PPQ, PPQ);
            Track tr = sq.createTrack();
            if (!drums) tr.add(new MidiEvent(new ShortMessage(ShortMessage.PROGRAM_CHANGE, ch, INSTRUMENTS.get(instrument), 0), 0));
            int vel = volume * 127 / 100;
            long tick = 0;
            for (int[] n : parsed) {
                int p = n[0], len = n[2];
                if (p != -1) {
                    int key = drums ? 83 : (p == -2 ? 60 : p) + shift;
                    if (p == -2 && !drums) key = 60 + shift;
                    key = Math.max(0, Math.min(127, key));
                    tr.add(new MidiEvent(new ShortMessage(ShortMessage.NOTE_ON, ch, key, vel), tick));
                    tr.add(new MidiEvent(new ShortMessage(ShortMessage.NOTE_OFF, ch, key, 0), tick + Math.max(1, len * 9 / 10)));
                }
                tick += n[1];
            }
            // marker so trailing rests count when looping
            tr.add(new MidiEvent(new ShortMessage(ShortMessage.CONTROL_CHANGE, ch, 110, 0), tick));
            seq.setSequence(sq);
            seq.setTempoInBPM(tempo);
            seq.setTickPosition(0);
            seq.setLoopStartPoint(0);
            seq.setLoopEndPoint(-1);
            seq.setLoopCount(times <= 0 ? Sequencer.LOOP_CONTINUOUSLY : times - 1);
        } catch (Exception e) {
            System.err.println("Song couldn't play: " + e.getMessage());
            seq = null;
        }
    }

    @Override public String toString() { return "Song(" + notes + ")"; }
}
} // end of SnowScene
