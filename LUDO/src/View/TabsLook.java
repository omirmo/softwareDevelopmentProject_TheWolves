package View;

import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicGraphicsUtils;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Draws tabs like in our design, side by side in one soft box, and the chosen tab is blue.
 * All the tabs have the same width, and together they fill the whole width of the window.
 */
public class TabsLook extends BasicTabbedPaneUI {

    // The width every tab gets when the tabs share the whole width, 0 when nobody places them now
    private int sharedWidth = 0;

    // Swing calls this method by its name when it needs the class that draws tabs
    public static ComponentUI createUI(JComponent component) {
        return new TabsLook();
    }

    @Override
    protected void installDefaults() {
        super.installDefaults();
        tabPane.setOpaque(false);
        // A chosen tab does not grow over its neighbours
        selectedTabPadInsets = new Insets(0, 0, 0, 0);
        tabRunOverlay = 0;
    }

    // These spaces are asked again for every layout, so they grow with the window
    @Override
    protected Insets getTabInsets(int tabPlacement, int tabIndex) {
        return new Insets(UiScale.px(7), UiScale.px(16), UiScale.px(7), UiScale.px(16));
    }

    @Override
    protected Insets getTabAreaInsets(int tabPlacement) {
        return new Insets(UiScale.px(4), UiScale.px(4), UiScale.px(4), UiScale.px(4));
    }

    @Override
    protected Insets getContentBorderInsets(int tabPlacement) {
        return new Insets(UiScale.px(8), 0, 0, 0);
    }

    @Override
    protected Insets getSelectedTabPadInsets(int tabPlacement) {
        return new Insets(0, 0, 0, 0);
    }

    @Override
    protected int calculateTabWidth(int tabPlacement, int tabIndex, FontMetrics metrics) {
        int widest = 0;
        for (int index = 0; index < tabPane.getTabCount(); index++) {
            widest = Math.max(widest, super.calculateTabWidth(tabPlacement, index, metrics));
        }
        // While the tabs are placed they share the whole width between them
        return Math.max(widest, sharedWidth);
    }

    @Override
    protected LayoutManager createLayoutManager() {
        return new WideTabsLayout();
    }

    /**
     * Places the tabs over the whole width of the window. The width the tabs ask for stays the
     * width of their words, so a window can get smaller again.
     */
    private class WideTabsLayout extends TabbedPaneLayout {

        @Override
        protected void calculateTabRects(int tabPlacement, int tabCount) {
            Insets around = tabPane.getInsets();
            Insets area = getTabAreaInsets(tabPlacement);
            int width = tabPane.getWidth() - around.left - around.right - area.left - area.right;
            sharedWidth = tabCount == 0 ? 0 : width / tabCount;
            super.calculateTabRects(tabPlacement, tabCount);
            sharedWidth = 0;
            // In Hebrew and Arabic Swing counts the space at the end twice, so the tabs move back by it
            if (!tabPane.getComponentOrientation().isLeftToRight()) {
                for (Rectangle tab : rects) {
                    tab.x += area.left;
                }
            }
        }
    }

    @Override
    protected int getTabLabelShiftX(int tabPlacement, int tabIndex, boolean isSelected) {
        return 0;
    }

    @Override
    protected int getTabLabelShiftY(int tabPlacement, int tabIndex, boolean isSelected) {
        return 0;
    }

    // The soft box behind all the tabs
    @Override
    protected void paintTabArea(Graphics graphics, int tabPlacement, int selectedIndex) {
        if (tabPane.getTabCount() > 0) {
            Rectangle area = new Rectangle(rects[0]);
            for (Rectangle tab : rects) {
                if (tab.width > 0) {
                    area = area.union(tab);
                }
            }
            area.grow(UiScale.px(4), UiScale.px(4));
            fill(graphics, area, Shade.FIELD.get(), Shade.FIELD.get());
        }
        super.paintTabArea(graphics, tabPlacement, selectedIndex);
    }

    private static void fill(Graphics graphics, Rectangle place, Color top, Color bottom) {
        Graphics2D pen = (Graphics2D) graphics.create();
        pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        pen.setPaint(new GradientPaint(0, place.y, top, 0, place.y + place.height, bottom));
        int corner = UiScale.px(FieldLook.CORNER);
        pen.fill(new RoundRectangle2D.Double(place.x, place.y, place.width, place.height, corner, corner));
        pen.dispose();
    }

    @Override
    protected void paintTabBackground(Graphics graphics, int tabPlacement, int tabIndex, int x, int y, int width,
            int height, boolean isSelected) {
        if (isSelected) {
            fill(graphics, new Rectangle(x, y, width, height), Shade.ACCENT_TOP.get(), Shade.ACCENT_BOTTOM.get());
        }
    }

    // The words and the icon of the chosen tab are white
    private Color wordsColor(boolean isSelected) {
        return isSelected ? Color.WHITE : Shade.TEXT.get();
    }

    @Override
    protected void paintText(Graphics graphics, int tabPlacement, Font font, FontMetrics metrics, int tabIndex,
            String title, Rectangle place, boolean isSelected) {
        Graphics2D pen = (Graphics2D) graphics;
        pen.setFont(font);
        pen.setColor(wordsColor(isSelected));
        BasicGraphicsUtils.drawString(tabPane, pen, title, place.x, place.y + metrics.getAscent());
    }

    @Override
    protected void paintIcon(Graphics graphics, int tabPlacement, int tabIndex, Icon icon, Rectangle place,
            boolean isSelected) {
        if (icon instanceof LineIcon) {
            LineIcon.draw(graphics, ((LineIcon) icon).getSign(), place.x, place.y, icon.getIconWidth(),
                    wordsColor(isSelected), false);
        } else {
            super.paintIcon(graphics, tabPlacement, tabIndex, icon, place, isSelected);
        }
    }

    // A thin white line inside the chosen tab shows that the arrow keys change the tabs
    @Override
    protected void paintFocusIndicator(Graphics graphics, int tabPlacement, Rectangle[] tabs, int tabIndex,
            Rectangle icon, Rectangle text, boolean isSelected) {
        if (tabPane.isFocusOwner() && isSelected) {
            Graphics2D pen = (Graphics2D) graphics.create();
            pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            pen.setColor(Color.WHITE);
            Rectangle tab = tabs[tabIndex];
            int corner = UiScale.px(FieldLook.CORNER) - 4;
            pen.draw(new RoundRectangle2D.Double(tab.x + 2.5, tab.y + 2.5, tab.width - 5.0, tab.height - 5.0, corner, corner));
            pen.dispose();
        }
    }

    // The old grey frames around the tabs and around their content are not drawn
    @Override
    protected void paintTabBorder(Graphics graphics, int tabPlacement, int tabIndex, int x, int y, int width, int height,
            boolean isSelected) {
    }

    @Override
    protected void paintContentBorder(Graphics graphics, int tabPlacement, int selectedIndex) {
    }
}
