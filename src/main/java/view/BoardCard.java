package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

/**
 * One board on the dashboard, drawn as a mini whiteboard in a rounded pastel frame, like the
 * mockup: the title and stars, up to 3 unfinished tasks, the members' initials in circles, a
 * progress bar, and the next deadline. Clicking it opens the board.
 */
public class BoardCard extends JPanel {
    private static final int FRAME = 10;
    private static final int TRAY_HEIGHT = 12;
    private static final int ROUND = 26;

    private final Color pastel;

    /**
     * Creates a card for one board.
     *
     * @param title the board's title
     * @param colourIndex which pastel to use for the frame (0, 1, 2...)
     * @param stars the board's stars left
     * @param previewTasks up to 3 unfinished task names
     * @param members the members' usernames
     * @param done how many tasks are done
     * @param total how many tasks the board has
     * @param nextUp the next deadline, like "Take out trash · today", or "" for none
     * @param onOpen what to do when the card is clicked
     */
    public BoardCard(String title, int colourIndex, int stars, List<String> previewTasks,
                     List<String> members, int done, int total, String nextUp, Runnable onOpen) {
        pastel = Theme.getPastel(colourIndex);
        final Color accent = accent(pastel);

        // The pastel frame is painted in paintComponent; the border leaves room for it and the tray
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(FRAME, FRAME, FRAME + TRAY_HEIGHT, FRAME));
        setPreferredSize(new Dimension(340, 262));

        final JPanel whiteboard = buildWhiteboard();
        add(whiteboard, BorderLayout.CENTER);
        whiteboard.add(buildHeader(title, stars));
        whiteboard.add(Box.createVerticalStrut(8));
        addTasks(whiteboard, previewTasks, accent);
        whiteboard.add(Box.createVerticalGlue());
        whiteboard.add(buildFooter(members, done, total, accent));
        if (!nextUp.isEmpty()) {
            whiteboard.add(Box.createVerticalStrut(6));
            whiteboard.add(buildNextUp(nextUp));
        }

        // Clicking anywhere on the card opens the board
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        whenClicked(this, onOpen);
    }

    /**
     * Runs an action when a component is clicked or, once it has keyboard focus, when Enter or
     * Space is pressed. It reacts when the mouse button is let go over the component, not on
     * Swing's "clicked" event, because that event is skipped if the mouse moves even a pixel
     * between pressing and letting go, which made the first click on a card seem to do nothing.
     *
     * @param component the card to make clickable
     * @param action what to do when it is clicked
     */
    static void whenClicked(JComponent component, Runnable action) {
        component.setFocusable(true);
        component.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent event) {
                final boolean leftButton = event.getButton() == MouseEvent.BUTTON1;
                if (leftButton && component.contains(event.getPoint())) {
                    action.run();
                }
            }
        });
        component.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke("ENTER"), "open");
        component.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke("SPACE"), "open");
        component.getActionMap().put("open", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                action.run();
            }
        });
    }

    /** Paints the rounded pastel frame and the marker tray under it, like a real whiteboard. */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        final Graphics2D g2 = smooth(g);
        g2.setColor(pastel);
        final int trayWidth = getWidth() / 2;
        g2.fillRoundRect((getWidth() - trayWidth) / 2, getHeight() - TRAY_HEIGHT - 6, trayWidth,
                TRAY_HEIGHT + 6, 12, 12);
        g2.fillRoundRect(0, 0, getWidth(), getHeight() - TRAY_HEIGHT, ROUND, ROUND);
    }

    /** A darker shade of the board's pastel, for the task dots and the progress bar. */
    static Color accent(Color pastel) {
        final float[] hsb = Color.RGBtoHSB(pastel.getRed(), pastel.getGreen(), pastel.getBlue(), null);
        return Color.getHSBColor(hsb[0], Math.min(1f, hsb[1] * 3.2f), hsb[2] * 0.62f);
    }

    private static Graphics2D smooth(Graphics g) {
        final Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    /** The white dotted whiteboard with rounded corners that sits inside the pastel frame. */
    private static JPanel buildWhiteboard() {
        final JPanel whiteboard = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                final Graphics2D g2 = smooth(g);
                g2.setColor(Theme.WHITEBOARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), ROUND - 8, ROUND - 8);
                g2.setColor(Theme.DOTS);
                for (int x = 10; x < this.getWidth() - 4; x += Theme.DOT_SPACING) {
                    for (int y = 10; y < this.getHeight() - 4; y += Theme.DOT_SPACING) {
                        g2.fillOval(x, y, 2, 2);
                    }
                }
            }
        };
        whiteboard.setOpaque(false);
        whiteboard.setLayout(new BoxLayout(whiteboard, BoxLayout.Y_AXIS));
        whiteboard.setBorder(BorderFactory.createEmptyBorder(14, 18, 12, 18));
        return whiteboard;
    }

    /** Top row: the title on the left and the stars on the right. */
    private static JPanel buildHeader(String title, int stars) {
        final JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setAlignmentX(LEFT_ALIGNMENT);
        final JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.getTitleFont(26f));
        titleLabel.setForeground(Theme.TEXT);
        header.add(titleLabel, BorderLayout.WEST);
        final JLabel starsLabel = new JLabel("☆ " + stars);
        starsLabel.setFont(Theme.getBodyFont(Font.PLAIN, 14f));
        starsLabel.setForeground(Theme.STAR);
        header.add(starsLabel, BorderLayout.EAST);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, header.getPreferredSize().height));
        return header;
    }

    /** Up to 3 tasks, one per line with a coloured dot in front and a thin line under each. */
    private static void addTasks(JPanel whiteboard, List<String> previewTasks, Color accent) {
        for (String task : previewTasks) {
            final JLabel taskLabel = new JLabel(task, new DotIcon(accent), JLabel.LEADING);
            taskLabel.setIconTextGap(10);
            taskLabel.setFont(Theme.getBodyFont(Font.PLAIN, 14f));
            taskLabel.setForeground(Theme.TEXT);
            taskLabel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE),
                    BorderFactory.createEmptyBorder(4, 0, 4, 0)));
            taskLabel.setAlignmentX(LEFT_ALIGNMENT);
            taskLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, taskLabel.getPreferredSize().height));
            whiteboard.add(taskLabel);
        }
    }

    /** Bottom row: the members as initials in circles on the left, the progress bar and "2/5" on the right. */
    private static JPanel buildFooter(List<String> members, int done, int total, Color accent) {
        final JPanel footer = new JPanel(new BorderLayout(8, 0));
        footer.setOpaque(false);
        footer.setAlignmentX(LEFT_ALIGNMENT);
        footer.add(new MemberCircles(members), BorderLayout.WEST);

        final JPanel progressRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        progressRow.setOpaque(false);
        progressRow.add(new ProgressLine(done, total, accent));
        final JLabel countLabel = new JLabel(done + "/" + total);
        countLabel.setFont(Theme.getBodyFont(Font.PLAIN, 13f));
        countLabel.setForeground(Theme.TEXT);
        progressRow.add(countLabel);
        footer.add(progressRow, BorderLayout.EAST);

        footer.setMaximumSize(new Dimension(Integer.MAX_VALUE, footer.getPreferredSize().height));
        return footer;
    }

    /** The last line: a small clock and the next deadline, like "Take out trash · today". */
    private static JLabel buildNextUp(String nextUp) {
        final JLabel label = new JLabel(nextUp, new ClockIcon(), JLabel.LEADING);
        label.setIconTextGap(6);
        label.setFont(Theme.getBodyFont(Font.PLAIN, 12f));
        label.setForeground(Theme.MUTED);
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    /**
     * Turns a username into its initials, like "VI" for vida.
     *
     * @param member the username
     * @return the first two letters in capitals
     */
    static String initials(String member) {
        return member.substring(0, Math.min(2, member.length())).toUpperCase();
    }

    /** A small filled circle, used as the bullet in front of each task. */
    private static final class DotIcon implements Icon {
        private final Color colour;

        DotIcon(Color colour) {
            this.colour = colour;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            final Graphics2D g2 = smooth(g);
            g2.setColor(colour);
            g2.fillOval(x, y, getIconWidth(), getIconHeight());
        }

        @Override
        public int getIconWidth() {
            return 7;
        }

        @Override
        public int getIconHeight() {
            return 7;
        }
    }

    /** A small outline clock, in front of the next deadline. */
    private static final class ClockIcon implements Icon {
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            final Graphics2D g2 = smooth(g);
            g2.setColor(Theme.MUTED);
            g2.drawOval(x, y, 11, 11);
            g2.drawLine(x + 6, y + 6, x + 6, y + 3);
            g2.drawLine(x + 6, y + 6, x + 8, y + 7);
        }

        @Override
        public int getIconWidth() {
            return 12;
        }

        @Override
        public int getIconHeight() {
            return 12;
        }
    }

    /** The members' initials in overlapping pastel circles. */
    private static final class MemberCircles extends JComponent {
        private static final int SIZE = 24;
        private static final int STEP = 21;
        private static final int MAX_SHOWN = 6;
        private final List<String> members;

        MemberCircles(List<String> members) {
            this.members = members.subList(0, Math.min(MAX_SHOWN, members.size()));
            setPreferredSize(new Dimension(SIZE + STEP * Math.max(0, this.members.size() - 1) + 2, SIZE + 2));
        }

        @Override
        protected void paintComponent(Graphics g) {
            final Graphics2D g2 = smooth(g);
            g2.setFont(Theme.getBodyFont(Font.PLAIN, 10f));
            final FontMetrics metrics = g2.getFontMetrics();
            for (int i = 0; i < members.size(); i++) {
                final int x = i * STEP;
                g2.setColor(Theme.getPastel(i + 3));
                g2.fillOval(x, 0, SIZE, SIZE);
                g2.setColor(Theme.WHITEBOARD);
                g2.drawOval(x, 0, SIZE, SIZE);
                final String text = initials(members.get(i));
                g2.setColor(accent(Theme.getPastel(i + 3)).darker());
                g2.drawString(text, x + (SIZE - metrics.stringWidth(text)) / 2,
                        (SIZE + metrics.getAscent() - metrics.getDescent()) / 2);
            }
        }
    }

    /** A thin rounded progress line in the board's colour. */
    private static final class ProgressLine extends JComponent {
        private final int done;
        private final int total;
        private final Color fill;

        ProgressLine(int done, int total, Color fill) {
            this.done = done;
            this.total = total;
            this.fill = fill;
            setPreferredSize(new Dimension(70, 6));
        }

        @Override
        protected void paintComponent(Graphics g) {
            final Graphics2D g2 = smooth(g);
            g2.setColor(Theme.PROGRESS_TRACK);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            if (total > 0 && done > 0) {
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth() * Math.min(done, total) / total, getHeight(),
                        getHeight(), getHeight());
            }
        }
    }
}
