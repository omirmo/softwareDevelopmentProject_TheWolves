package View;

import javax.swing.JComponent;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

/**
 * Shows the logo of Team Wolf, see WolfBrand. The logo always fills the mark, so when the
 * window grows and the mark grows with it, the logo is drawn again at the new size and stays sharp.
 */
public class BrandMark extends JComponent {

    // The last picture and its size, so the logo is not drawn again on every repaint
    private BufferedImage picture;
    private int pictureSize = 0;

    public BrandMark(int size) {
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(new Dimension(size, size));
        setMaximumSize(new Dimension(size, size));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        int size = Math.min(getWidth(), getHeight());
        if (size < 1) {
            return;
        }
        if (picture == null || pictureSize != size) {
            picture = WolfBrand.logoImage(size);
            pictureSize = size;
        }
        graphics.drawImage(picture, (getWidth() - size) / 2, (getHeight() - size) / 2, null);
    }
}