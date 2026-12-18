import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.*;

/**
 * Run this to see every picture in the media folder and the name to type for it.
 * Add your own .png or .jpg files to media and they show up here too.
 */
public class Gallery {
    public static void main(String[] args) {
        List<String> names = SnowScene.mediaNames();
        JPanel grid = new JPanel(new GridLayout(0, 6, 8, 8));
        grid.setBackground(new Color(30, 35, 60));
        grid.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        for (String name : names) {
            BufferedImage img = SnowScene.loadImage(name);
            double s = Math.min(130.0 / img.getWidth(), 90.0 / img.getHeight());
            Image thumb = img.getScaledInstance((int) (img.getWidth() * s), (int) (img.getHeight() * s), Image.SCALE_SMOOTH);
            JLabel cell = new JLabel("\"" + name + "\"", new ImageIcon(thumb), SwingConstants.CENTER);
            cell.setVerticalTextPosition(SwingConstants.BOTTOM);
            cell.setHorizontalTextPosition(SwingConstants.CENTER);
            cell.setForeground(Color.WHITE);
            cell.setFont(new Font("Monospaced", Font.BOLD, 14));
            cell.setPreferredSize(new Dimension(140, 125));
            grid.add(cell);
        }
        JFrame frame = new JFrame("SnowScene Gallery -- " + names.size() + " pictures in " + SnowScene.mediaDir().getPath());
        JScrollPane scroll = new JScrollPane(grid);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        frame.add(scroll);
        frame.setSize(930, 700);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}
