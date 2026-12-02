import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.*;

/**
 * A window that animates sorting algorithms as a bar graph.
 *
 *     SortVisualizer v = new SortVisualizer();
 *     v.add("Selection Sort", new SelectionSort());
 *     v.show();
 *
 * Keys: Space = play/pause, Right = step forward, Left = step back, Home = rewind.
 *
 * You do NOT need to edit this file.
 */
public class SortVisualizer {

    // ---------------------------------------------------------------- colors

    private static final Color BACKGROUND = new Color(0x1E1F26);
    private static final Color BAR = new Color(0x8AA4C8);
    private static final Color READ = new Color(0xF2C14E);
    private static final Color WRITE = new Color(0xE5534B);
    private static final Color COMPARE = new Color(0xB48EF0);
    private static final Color SORTED = new Color(0x57C17B);
    private static final Color WRONG = new Color(0xE5534B);
    private static final Color TEXT = new Color(0xDDDDDD);

    private enum Data {
        RANDOM("Random"), REVERSED("Reversed"), NEARLY_SORTED("Nearly sorted"),
        SORTED("Already sorted"), FEW_UNIQUE("Few unique values");

        final String label;
        Data(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    private record Entry(String name, Sorter sorter) {
        @Override public String toString() { return name; }
    }

    // ---------------------------------------------------------------- state

    private final List<Entry> entries = new ArrayList<>();
    private long seed = new Random().nextLong();

    private Recording rec;
    private int[] display;   // what the bars currently show
    private int pos;         // number of operations applied so far
    private int reads, writes, swaps, compares;
    private boolean playing;
    private double opsOwed;  // fractional operations carried between frames
    private long lastFrame;

    // ---------------------------------------------------------------- widgets

    private JFrame frame;
    private final BarPanel bars = new BarPanel();
    private final JComboBox<Entry> algorithmBox = new JComboBox<>();
    private final JComboBox<Data> dataBox = new JComboBox<>(Data.values());
    private final JSpinner sizeSpinner = new JSpinner(new SpinnerNumberModel(40, 2, 400, 5));
    private final JButton playButton = new JButton("Play");
    private final JSlider speedSlider = new JSlider(0, 100, 50);
    private final JLabel speedLabel = new JLabel();
    private final JSlider timeline = new JSlider(0, 0, 0);
    private final JLabel countsLabel = new JLabel();
    private final JLabel statusLabel = new JLabel(" ");
    private boolean movingTimeline;  // true while we update the timeline ourselves
    private final Timer timer = new Timer(15, e -> tick());

    /** Adds an algorithm to the drop-down menu. */
    public SortVisualizer add(String name, Sorter sorter) {
        entries.add(new Entry(name, sorter));
        return this;
    }

    /** Opens the window. */
    public void show() {
        SwingUtilities.invokeLater(this::build);
    }

    // ---------------------------------------------------------------- layout

    private void build() {
        frame = new JFrame("Sort Visualizer");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        for (Entry e : entries) {
            algorithmBox.addItem(e);
        }
        algorithmBox.addActionListener(e -> record());
        dataBox.addActionListener(e -> record());
        sizeSpinner.addChangeListener(e -> record());
        JButton newData = new JButton("New data");
        newData.addActionListener(e -> {
            seed = new Random().nextLong();
            record();
        });

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        top.add(new JLabel("Algorithm:"));
        top.add(algorithmBox);
        top.add(new JLabel("  Data:"));
        top.add(dataBox);
        top.add(new JLabel("  Size:"));
        top.add(sizeSpinner);
        top.add(newData);

        JButton rewind = new JButton("|<");
        JButton back = new JButton("<");
        JButton step = new JButton(">");
        JButton end = new JButton(">|");
        rewind.setToolTipText("Rewind (Home)");
        back.setToolTipText("Step back (Left)");
        step.setToolTipText("Step forward (Right)");
        end.setToolTipText("Jump to end (End)");
        playButton.setToolTipText("Play / pause (Space)");
        rewind.addActionListener(e -> { pause(); seek(0); });
        back.addActionListener(e -> { pause(); seek(pos - 1); });
        step.addActionListener(e -> { pause(); seek(pos + 1); });
        end.addActionListener(e -> { pause(); seek(rec.size()); });
        playButton.addActionListener(e -> togglePlay());
        playButton.setPreferredSize(new Dimension(80, playButton.getPreferredSize().height));

        speedSlider.addChangeListener(e -> updateSpeedLabel());
        updateSpeedLabel();
        timeline.addChangeListener(e -> {
            if (!movingTimeline) {
                seek(timeline.getValue());
            }
        });

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        for (JButton b : new JButton[] {rewind, back, playButton, step, end}) {
            b.setFocusable(false);
            controls.add(b);
        }
        controls.add(new JLabel("   Speed:"));
        controls.add(speedSlider);
        controls.add(speedLabel);

        JPanel legend = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        legend.add(legend("read", READ));
        legend.add(legend("write / swap", WRITE));
        legend.add(legend("compare", COMPARE));

        countsLabel.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JPanel info = new JPanel(new BorderLayout(10, 0));
        info.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        info.add(countsLabel, BorderLayout.WEST);
        info.add(legend, BorderLayout.EAST);

        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.BOLD, 14f));
        JPanel status = new JPanel(new BorderLayout());
        status.setBorder(BorderFactory.createEmptyBorder(2, 8, 8, 8));
        status.add(statusLabel, BorderLayout.CENTER);

        timeline.setFocusable(false);
        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.add(timeline);
        bottom.add(controls);
        bottom.add(info);
        bottom.add(status);

        frame.add(top, BorderLayout.NORTH);
        frame.add(bars, BorderLayout.CENTER);
        frame.add(bottom, BorderLayout.SOUTH);
        bindKeys();

        frame.setSize(1000, 650);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        record();
    }

    private static JLabel legend(String text, Color color) {
        JLabel l = new JLabel(text);
        l.setIcon(new Icon() {
            public void paintIcon(Component c, Graphics g, int x, int y) {
                g.setColor(color);
                g.fillRect(x, y, 12, 12);
            }
            public int getIconWidth() { return 12; }
            public int getIconHeight() { return 12; }
        });
        return l;
    }

    private void bindKeys() {
        JRootPane root = frame.getRootPane();
        bind(root, "SPACE", this::togglePlay);
        bind(root, "RIGHT", () -> { pause(); seek(pos + 1); });
        bind(root, "LEFT", () -> { pause(); seek(pos - 1); });
        bind(root, "HOME", () -> { pause(); seek(0); });
        bind(root, "END", () -> { pause(); seek(rec.size()); });
    }

    private static void bind(JRootPane root, String key, Runnable action) {
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), key);
        root.getActionMap().put(key, new AbstractAction() {
            public void actionPerformed(ActionEvent e) { action.run(); }
        });
    }

    // ---------------------------------------------------------------- data

    private int[] makeData() {
        int n = (Integer) sizeSpinner.getValue();
        Random r = new Random(seed);
        int[] a = new int[n];
        for (int k = 0; k < n; k++) {
            a[k] = k + 1;
        }
        switch ((Data) dataBox.getSelectedItem()) {
            case RANDOM -> shuffle(a, r);
            case REVERSED -> {
                for (int k = 0; k < n; k++) {
                    a[k] = n - k;
                }
            }
            case NEARLY_SORTED -> {
                for (int s = 0; s < Math.max(1, n / 15); s++) {
                    int k = r.nextInt(n);
                    int m = Math.min(n - 1, k + 1 + r.nextInt(3));
                    int t = a[k]; a[k] = a[m]; a[m] = t;
                }
            }
            case SORTED -> { }
            case FEW_UNIQUE -> {
                for (int k = 0; k < n; k++) {
                    a[k] = n * (1 + r.nextInt(4)) / 4;
                }
            }
        }
        return a;
    }

    private static void shuffle(int[] a, Random r) {
        for (int k = a.length - 1; k > 0; k--) {
            int m = r.nextInt(k + 1);
            int t = a[k]; a[k] = a[m]; a[m] = t;
        }
    }

    /** Runs the selected algorithm on fresh data and rewinds to the start. */
    private void record() {
        Entry entry = (Entry) algorithmBox.getSelectedItem();
        if (entry == null) {
            return;
        }
        pause();
        frame.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        rec = Recording.run(entry.sorter(), makeData());
        frame.setCursor(Cursor.getDefaultCursor());
        if (rec.error != null) {
            System.err.println(entry.name() + " threw an exception:");
            rec.error.printStackTrace();
        }

        display = rec.input.clone();
        pos = reads = writes = swaps = compares = 0;
        movingTimeline = true;
        timeline.setMaximum(rec.size());
        timeline.setValue(0);
        movingTimeline = false;
        refresh();
    }

    // ---------------------------------------------------------------- playback

    private void togglePlay() {
        if (playing) {
            pause();
        } else {
            if (pos >= rec.size()) {
                seek(0);
            }
            playing = true;
            playButton.setText("Pause");
            lastFrame = System.nanoTime();
            opsOwed = 0;
            timer.start();
        }
    }

    private void pause() {
        playing = false;
        playButton.setText("Play");
        timer.stop();
    }

    /** Operations per second for the current slider position: 1 up to 10,000. */
    private double speed() {
        return Math.pow(10, speedSlider.getValue() / 25.0);
    }

    private void updateSpeedLabel() {
        speedLabel.setText(String.format("%,d ops/sec", Math.round(speed())));
    }

    private void tick() {
        long now = System.nanoTime();
        opsOwed += speed() * (now - lastFrame) / 1e9;
        lastFrame = now;
        int steps = (int) opsOwed;
        opsOwed -= steps;
        if (steps > 0) {
            seek(pos + steps);
        }
        if (pos >= rec.size()) {
            pause();
        }
    }

    /** Moves the animation to just after operation number target. */
    private void seek(int target) {
        target = Math.max(0, Math.min(rec.size(), target));
        while (pos < target) {
            apply(pos++, true);
        }
        while (pos > target) {
            apply(--pos, false);
        }
        movingTimeline = true;
        timeline.setValue(pos);
        movingTimeline = false;
        refresh();
    }

    /** Applies operation op (forward) or undoes it (backward). */
    private void apply(int op, boolean forward) {
        int d = forward ? 1 : -1;
        int i = rec.i(op), j = rec.j(op);
        switch (rec.kind(op)) {
            case Recording.READ -> reads += d;
            case Recording.WRITE -> {
                display[i] = forward ? rec.newVal(op) : rec.oldVal(op);
                writes += d;
            }
            case Recording.SWAP -> {
                int t = display[i]; display[i] = display[j]; display[j] = t;
                swaps += d;
                reads += 2 * d;
                writes += 2 * d;
            }
            case Recording.COMPARE -> {
                compares += d;
                reads += 2 * d;
            }
        }
    }

    private void refresh() {
        countsLabel.setText(String.format(
                "reads %,8d   writes %,8d   swaps %,7d   compares %,7d   step %,d / %,d",
                reads, writes, swaps, compares, pos, rec.size()));

        boolean atEnd = pos == rec.size();
        if (rec.errorMessage != null && atEnd) {
            setStatus(rec.errorMessage, WRONG);
        } else if (!atEnd) {
            setStatus(" ", TEXT);
        } else if (rec.isCorrect()) {
            setStatus("Sorted correctly!", SORTED.darker());
        } else if (!rec.isPermutationOfInput()) {
            setStatus("Not sorted: the array no longer holds the original values"
                    + " (something was overwritten or duplicated).", WRONG);
        } else {
            setStatus("Not sorted: each red bar is smaller than the bar to its left.", WRONG);
        }
        bars.repaint();
    }

    private void setStatus(String text, Color color) {
        statusLabel.setText(text);
        statusLabel.setForeground(color);
    }

    // ---------------------------------------------------------------- drawing

    private class BarPanel extends JPanel {
        BarPanel() {
            setBackground(BACKGROUND);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            if (display == null) {
                return;
            }
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int n = display.length;
            int max = 1;
            for (int v : display) {
                max = Math.max(max, v);
            }
            int pad = 20;
            double w = (getWidth() - 2.0 * pad) / n;
            int h = getHeight() - 2 * pad;
            int gap = w >= 6 ? Math.max(1, (int) (w / 8)) : 0;
            boolean showValues = w >= 22;
            boolean done = pos == rec.size() && rec.errorMessage == null;
            boolean correct = done && rec.isCorrect();
            g.setFont(getFont().deriveFont(Font.BOLD, (float) Math.min(14, w * 0.45)));

            for (int k = 0; k < n; k++) {
                int x = pad + (int) Math.round(k * w);
                int x2 = pad + (int) Math.round((k + 1) * w);
                int bh = (int) Math.round((double) display[k] / max * (h - (showValues ? 18 : 0)));
                int y = pad + h - bh;
                g.setColor(colorFor(k, done, correct));
                g.fillRect(x, y, Math.max(1, x2 - x - gap), bh);

                if (showValues) {
                    String s = Integer.toString(display[k]);
                    FontMetrics fm = g.getFontMetrics();
                    g.setColor(TEXT);
                    g.drawString(s, x + (x2 - x - gap - fm.stringWidth(s)) / 2, y - 4);
                }
            }
        }

        private Color colorFor(int k, boolean done, boolean correct) {
            if (done) {
                if (correct) {
                    return SORTED;
                }
                // mark each bar that is smaller than the bar to its left
                return k > 0 && display[k - 1] > display[k] ? WRONG : BAR;
            }
            if (pos == 0) {
                return BAR;
            }
            int op = pos - 1;   // highlight the most recent operation
            if (k != rec.i(op) && k != rec.j(op)) {
                return BAR;
            }
            return switch (rec.kind(op)) {
                case Recording.READ -> READ;
                case Recording.COMPARE -> COMPARE;
                default -> WRITE;
            };
        }
    }
}
