package app;

import data_access.CachingStickerDataAccessObject;
import data_access.CombinedStickerDataAccessObject;
import data_access.GiphyStickerDataAccessObject;
import data_access.InMemoryBoardDataAccessObject;
import data_access.PixabayStickerDataAccessObject;
import entity.Board;
import entity.PlacedStickerFactory;
import entity.Task;
import entity.TaskStatus;
import interface_adapter.add_sticker.AddStickerController;
import interface_adapter.add_sticker.AddStickerPresenter;
import interface_adapter.board.BoardViewModel;
import interface_adapter.search_sticker.SearchStickerController;
import interface_adapter.search_sticker.SearchStickerPresenter;
import interface_adapter.search_sticker.SearchStickerViewModel;
import interface_adapter.remove_sticker.RemoveStickerController;
import interface_adapter.remove_sticker.RemoveStickerPresenter;
import use_case.remove_sticker.RemoveStickerInteractor;
import use_case.add_sticker.AddStickerInteractor;
import use_case.search_sticker.SearchStickerInteractor;
import view.ShopDialog;
import view.StarsShopBar;
import view.StickerLayer;
import view.StickerPanel;
import view.StickerStyle;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;

/**
 * Local try-out for the sticker UI only. Not part of the app: don't commit this file.
 * The fake whiteboard here stands in for Andrew's BoardView until it's merged.
 */
public final class StickerUiDemo {
    private static final String BOARD_ID = "demo-board";
    private static final int COMPLETED_TASKS = 3;

    private StickerUiDemo() {
    }

    public static void main(String[] args) {
        final InMemoryBoardDataAccessObject boardData = new InMemoryBoardDataAccessObject();
        final Board board = new Board(BOARD_ID, "Kitchen crew", "marina");
        for (int i = 1; i <= COMPLETED_TASKS; i++) {
            final Task task = new Task("task-" + i, "Task " + i, "", null, "#FFFFFF", List.of("marina"));
            task.markCompleteBy("marina");
            board.addTask(task);
        }
        boardData.saveBoard(board);

        final SearchStickerViewModel searchViewModel = new SearchStickerViewModel();
        final SearchStickerController searchController = new SearchStickerController(new SearchStickerInteractor(
                new CachingStickerDataAccessObject(new CombinedStickerDataAccessObject(List.of(
                        new PixabayStickerDataAccessObject(System.getenv("PIXABAY_API_KEY")),
                        new GiphyStickerDataAccessObject(System.getenv("GIPHY_API_KEY"))))),
                new SearchStickerPresenter(searchViewModel)));

        final BoardViewModel boardViewModel = new BoardViewModel();
        boardViewModel.setBoardId(BOARD_ID);
        boardViewModel.setTitle("Kitchen crew");
        final AddStickerController addStickerController = new AddStickerController(new AddStickerInteractor(
                boardData, new AddStickerPresenter(boardViewModel), new PlacedStickerFactory()));

        SwingUtilities.invokeLater(() -> {
            final JFrame frame = new JFrame("DoGether: sticker UI demo");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            final StickerLayer stickerLayer = new StickerLayer(boardViewModel, addStickerController, () -> "marina");
            stickerLayer.setRemoveStickerController(new RemoveStickerController(
                    new RemoveStickerInteractor(boardData, new RemoveStickerPresenter(boardViewModel))));
            final ShopDialog shop = new ShopDialog(frame, new StickerPanel(searchViewModel, searchController),
                    stickerLayer);
            final StarsShopBar starsBar = new StarsShopBar(shop);
            final Runnable updateStars = () -> starsBar.setStars(starsLeft(boardData.getBoard(BOARD_ID)));
            updateStars.run();
            boardViewModel.addPropertyChangeListener(event -> SwingUtilities.invokeLater(updateStars));

            showWindow(frame, starsBar, stickerLayer);
        });
    }

    /** Puts the title, stars and whiteboard in the window and shows it. */
    private static void showWindow(JFrame frame, StarsShopBar starsBar, StickerLayer stickerLayer) {
        final JLabel title = new JLabel("Kitchen crew");
        title.setFont(StickerStyle.title(30f));
        title.setForeground(StickerStyle.TEXT);
        final JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(16, 24, 8, 24));
        topBar.add(title, BorderLayout.WEST);
        topBar.add(starsBar, BorderLayout.EAST);

        final FakeWhiteboard whiteboard = new FakeWhiteboard();
        final JLayeredPane layers = new JLayeredPane() {
            @Override
            public void doLayout() {
                whiteboard.setBounds(0, 0, getWidth(), getHeight());
                stickerLayer.setBounds(0, 0, getWidth(), getHeight());
            }
        };
        layers.add(whiteboard, JLayeredPane.DEFAULT_LAYER);
        layers.add(stickerLayer, JLayeredPane.PALETTE_LAYER);
        final JPanel boardArea = new JPanel(new BorderLayout());
        boardArea.setOpaque(false);
        boardArea.setBorder(BorderFactory.createEmptyBorder(0, 24, 24, 24));
        boardArea.add(layers, BorderLayout.CENTER);

        final JPanel root = new JPanel(new BorderLayout());
        root.setBackground(StickerStyle.BACKGROUND);
        root.add(topBar, BorderLayout.NORTH);
        root.add(boardArea, BorderLayout.CENTER);
        frame.setContentPane(root);
        frame.setSize(1000, 680);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    /** Completed tasks minus stickers placed. Replace with board.getStars() once Andrew adds it. */
    private static int starsLeft(Board board) {
        int done = 0;
        for (Task task : board.getTasks()) {
            if (task.getStatus() == TaskStatus.DONE) {
                done++;
            }
        }
        return Math.max(0, done - board.getStickers().size());
    }

    /** Stand-in for Andrew's whiteboard: white, dotted every 20px, rounded frame. */
    private static final class FakeWhiteboard extends JPanel {
        private static final int DOT_GAP = 20;

        @Override
        protected void paintComponent(Graphics graphics) {
            final Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(StickerStyle.WHITEBOARD);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);
            g.setColor(StickerStyle.DOTS);
            for (int x = DOT_GAP; x < getWidth(); x += DOT_GAP) {
                for (int y = DOT_GAP; y < getHeight(); y += DOT_GAP) {
                    g.fillOval(x - 1, y - 1, 3, 3);
                }
            }
            g.setColor(StickerStyle.FRAME);
            g.setStroke(new BasicStroke(2f));
            g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 24, 24);
            g.dispose();
        }
    }
}
