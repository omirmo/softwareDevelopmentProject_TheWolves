package View;

import Model.Texts;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GraphicsDevice;
import java.awt.GridBagLayout;
import java.awt.Point;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Turns a small window into a card of our design. The logo and the title stand at the top, with
 * a round close button at the end, and the card has round corners and a soft shadow.
 *
 * The card replaces the title bar of Windows, so the player moves the window with the top of the
 * card, and the Escape key closes it like the close button does.
 */
public final class DialogCard {

    // Nobody creates an object of this class, it only holds the method below
    private DialogCard() {
    }

    /**
     * Puts the content into a card and the card into the window. A window that waits for an
     * answer, like a question, has no close button. It is called once, before the window is packed.
     */
    public static void dress(JDialog window, String title, JComponent content, boolean canClose) {
        window.setUndecorated(true);
        CardPanel card = new CardPanel(new BorderLayout(), 22);
        JPanel top = createTop(window, title, canClose);
        card.add(top, BorderLayout.NORTH);
        content.setOpaque(false);
        card.add(content, BorderLayout.CENTER);
        window.setContentPane(card);
        makeCornersClear(window);
        if (canClose) {
            window.getRootPane().registerKeyboardAction(event -> window.dispose(),
                    KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        }
    }

    /**
     * Makes the window itself clear, so only the card in it is seen with its round corners and its
     * shadow. On a computer that cannot show clear windows the corners just stay grey.
     */
    static void makeCornersClear(Window window) {
        GraphicsDevice screen = window.getGraphicsConfiguration().getDevice();
        if (screen.isWindowTranslucencySupported(GraphicsDevice.WindowTranslucency.PERPIXEL_TRANSLUCENT)) {
            window.setBackground(new Color(0, 0, 0, 0));
        }
    }

    private static JPanel createTop(JDialog window, String title, boolean canClose) {
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 21f));
        JPanel start = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
        start.setOpaque(false);
        start.add(new BrandMark(48));
        JPanel titlePlace = new JPanel(new GridBagLayout());
        titlePlace.setOpaque(false);
        titlePlace.setBorder(new Padding(10, 12, 10, 12));
        titlePlace.add(titleLabel);
        start.add(titlePlace);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setBorder(new Padding(0, 0, 12, 0));
        top.add(start, BorderLayout.LINE_START);
        if (canClose) {
            JPanel end = new JPanel(new GridBagLayout());
            end.setOpaque(false);
            end.add(createCloseButton(window));
            top.add(end, BorderLayout.LINE_END);
        }
        WindowMover mover = new WindowMover(window);
        top.addMouseListener(mover);
        top.addMouseMotionListener(mover);
        return top;
    }

    // A round button with a cross. The cross has no words, so a screen reader gets the word Close.
    private static JButton createCloseButton(JDialog window) {
        JButton button = new JButton(new LineIcon(LineIcon.Sign.CLOSE, 16));
        button.setBorder(new Padding(0, 0, 0, 0));
        button.setPreferredSize(new Dimension(36, 36));
        button.setToolTipText(Texts.get("settings.close"));
        button.getAccessibleContext().setAccessibleName(Texts.get("settings.close"));
        button.addActionListener(event -> window.dispose());
        // The first focus belongs to the content of the window and not to its close button
        button.setFocusable(false);
        return button;
    }

    /**
     * Moves the window with the mouse while the top of its card is held.
     */
    private static final class WindowMover extends MouseAdapter {

        private final JDialog window;
        // Where the mouse and the window were when the player started to move it
        private Point mouseStart;
        private Point windowStart;

        WindowMover(JDialog window) {
            this.window = window;
        }

        @Override
        public void mousePressed(MouseEvent event) {
            mouseStart = event.getLocationOnScreen();
            windowStart = window.getLocation();
        }

        @Override
        public void mouseDragged(MouseEvent event) {
            Point mouse = event.getLocationOnScreen();
            window.setLocation(windowStart.x + mouse.x - mouseStart.x, windowStart.y + mouse.y - mouseStart.y);
        }
    }
}
