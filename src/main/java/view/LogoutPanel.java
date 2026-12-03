package view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;

import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * A Logout Button for the Dashboard and Board.
 */
public class LogoutPanel extends JPanel {

    /**
     * The constructor for the Logout Panel
     * @param onLogout the Runnable action to log out
     */

    public LogoutPanel(Runnable onLogout) {
        setOpaque(false);
        setLayout(new FlowLayout(FlowLayout.RIGHT, 0, 0));

        final JButton button = new JButton("Log out") {
            @Override
            protected void paintComponent(Graphics g) {
                final Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? Theme.LINE : Theme.WHITEBOARD);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
                g2.setColor(Theme.FRAME);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(Theme.getBodyFont(Font.PLAIN, 14f));
        button.setForeground(Theme.TEXT);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> onLogout.run());

        add(button);
    }
}
