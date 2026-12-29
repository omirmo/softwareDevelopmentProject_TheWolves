package View;

import javax.swing.JComponent;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

/**
 * Shows the avatar of a player next to the board. The picture always fills its place, so when the
 * window grows the avatar is made again at the new size and stays sharp.
 */
public class AvatarView extends JComponent {

    private static final long serialVersionUID = 1L;

    // Zero means that no avatar is shown, for example after the end of the game
    private int avatarNumber = 0;
    // The last picture, so it is not made again at every repaint
    private transient BufferedImage picture;

    public AvatarView(int size) {
        setPreferredSize(new Dimension(size, size));
    }

    /**
     * Shows the avatar with this number, and 0 shows no avatar.
     */
    public void showAvatar(int number) {
        if (number != avatarNumber) {
            avatarNumber = number;
            picture = null;
            repaint();
        }
    }

    public int getAvatarNumber() {
        return avatarNumber;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        int size = Math.min(getWidth(), getHeight());
        if (avatarNumber == 0 || size < 1) {
            return;
        }
        if (picture == null || picture.getWidth() != size) {
            picture = Avatars.image(avatarNumber, size);
        }
        graphics.drawImage(picture, (getWidth() - size) / 2, (getHeight() - size) / 2, null);
    }
}
