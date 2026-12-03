package app;

import data_access.CachingStickerDataAccessObject;
import data_access.CombinedStickerDataAccessObject;
import data_access.FirebaseBoardDataAccessObject;
import data_access.GiphyStickerDataAccessObject;
import data_access.InMemoryBoardDataAccessObject;
import data_access.PixabayStickerDataAccessObject;
import java.util.List;
import javax.swing.SwingUtilities;
import use_case.search_sticker.SearchStickerDataAccessInterface;

/**
 * Starts DoGether. Boards are saved to Firebase when FIREBASE_DB_URL is set, and kept in
 * memory with a sample board otherwise. Sticker search needs GIPHY_API_KEY and PIXABAY_API_KEY.
 */
public final class Main {
    /** The user the app opens for, until log in is connected. */
    static final String USER = "mavi";

    private Main() {
    }

    /**
     * Builds the app with AppBuilder and opens the window.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        final String dbUrl = System.getenv("FIREBASE_DB_URL");
        SwingUtilities.invokeLater(() -> {
            final AppBuilder builder;
            if (dbUrl == null || dbUrl.isBlank()) {
                builder = new AppBuilder(sampleBoards(), stickerSearch(), USER);
            } else {
                builder = new AppBuilder(new FirebaseBoardDataAccessObject(dbUrl), stickerSearch(), USER);
            }
            builder.addBoardView().build().setVisible(true);
        });
    }

    /**
     * Searches GIPHY and Pixabay together, and caches searches so repeating one
     * doesn't call the APIs again.
     *
     * @return the sticker search
     */
    static SearchStickerDataAccessInterface stickerSearch() {
        return new CachingStickerDataAccessObject(new CombinedStickerDataAccessObject(List.of(
                new PixabayStickerDataAccessObject(System.getenv("PIXABAY_API_KEY")),
                new GiphyStickerDataAccessObject(System.getenv("GIPHY_API_KEY")))));
    }

    /**
     * Boards kept in memory, starting with the sample board.
     *
     * @return the in-memory board storage
     */
    static InMemoryBoardDataAccessObject sampleBoards() {
        final InMemoryBoardDataAccessObject boards = new InMemoryBoardDataAccessObject();
        boards.saveBoard(SampleBoard.create(USER));
        return boards;
    }
}
