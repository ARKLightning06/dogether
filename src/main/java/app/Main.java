package app;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/** Starts DoGether using the application builder. */
final class Main {

    private Main() {}

    /**
     * Starts the Firebase-backed application on the Swing event-dispatch thread.
     * @param args unused command-line arguments
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                final String url = System.getenv("FIREBASE_DB_URL");
                if (url == null || url.isBlank()) {
                    throw new IllegalArgumentException("FIREBASE_DB_URL is not set.");
                }
                new AppBuilder(url.strip()).addBoardView().addAccountViews()
                        .build().setVisible(true);
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(null, "Unable to start DoGether: " + ex.getMessage());
            }
        });
    }
}
