package app;

import javax.swing.SwingUtilities;

/**
 * Opens the board view with a sample board kept in memory, so it can be tried without
 * Firebase or log in. It's the same app Main builds, just always using the sample board.
 * Sticker search needs the GIPHY_API_KEY and PIXABAY_API_KEY environment variables.
 */
public final class BoardViewDemo {
    private BoardViewDemo() {
    }

    /**
     * Builds the app on the sample board and opens it.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AppBuilder(Main.sampleBoards(), Main.stickerSearch(), Main.USER)
                .addBoardView().build().setVisible(true));
    }
}
