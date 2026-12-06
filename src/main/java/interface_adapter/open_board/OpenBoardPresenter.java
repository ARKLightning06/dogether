package interface_adapter.open_board;

import interface_adapter.board.BoardState;
import interface_adapter.board.BoardViewModel;
import interface_adapter.dashboard.DashboardViewModel;
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import use_case.open_board.OpenBoardOutputBoundary;
import use_case.open_board.OpenBoardOutputData;
import use_case.open_board.OpenBoardStickerData;

/**
 * Presenter for the open board use case. On success it fills the board screen's state from the
 * output data; on failure it shows the error on the dashboard, where the user still is.
 */
public class OpenBoardPresenter implements OpenBoardOutputBoundary {
    private final BoardViewModel boardViewModel;
    private final DashboardViewModel dashboardViewModel;

    /**
     * Creates the presenter.
     *
     * @param boardViewModel what the board screen shows
     * @param dashboardViewModel what the dashboard shows, used for errors
     */
    public OpenBoardPresenter(BoardViewModel boardViewModel, DashboardViewModel dashboardViewModel) {
        this.boardViewModel = boardViewModel;
        this.dashboardViewModel = dashboardViewModel;
    }

    /**
     * Copies the opened board into the board screen's state and tells the screen to redraw.
     *
     * @param outputData the opened board's details
     */
    @Override
    public void prepareSuccessView(OpenBoardOutputData outputData) {
        // A different board starts from a clean state, so the last board's filter results don't show.
        if (!outputData.getBoardId().equals(boardViewModel.getState().getBoardId())) {
            boardViewModel.setState(new BoardState());
        }
        boardViewModel.setBoardId(outputData.getBoardId());
        boardViewModel.setTitle(outputData.getTitle());
        boardViewModel.setTaskIds(outputData.getTaskIds());
        boardViewModel.setTaskNames(outputData.getTaskNames());
        boardViewModel.setTaskListNames(listNames(outputData.getTaskListNames(),
                outputData.getTaskAssignees()));
        boardViewModel.setTaskDeadlines(outputData.getTaskDeadlines());
        boardViewModel.setTaskStatuses(outputData.getTaskStatuses());
        boardViewModel.setTaskAssignees(outputData.getTaskAssignees());
        boardViewModel.setMembers(outputData.getMembers());
        copyStickers(outputData.getStickers());
        boardViewModel.setStars(outputData.getStars());
        boardViewModel.setError("");
        boardViewModel.firePropertyChanged();
    }

    /**
     * Shows why the board couldn't be opened on the dashboard.
     *
     * @param errorMessage the message to show
     */
    @Override
    public void prepareFailView(String errorMessage) {
        dashboardViewModel.getState().setError(errorMessage);
        dashboardViewModel.firePropertyChanged();
    }

    /**
     * Names the list each task goes in: the list chosen for it if there is one, otherwise
     * a task with one person is in that person's list, a task with nobody is in Unassigned
     * and a task with several people is shared.
     */
    private static List<String> listNames(List<String> chosenNames, List<List<String>> taskAssignees) {
        final List<String> names = new ArrayList<>();
        for (int i = 0; i < taskAssignees.size(); i++) {
            final List<String> assignees = taskAssignees.get(i);
            if (i < chosenNames.size() && chosenNames.get(i) != null) {
                names.add(chosenNames.get(i));
            } else if (assignees.isEmpty()) {
                names.add("Unassigned");
            } else if (assignees.size() == 1) {
                names.add(assignees.get(0) + "'s list");
            } else {
                names.add("Shared");
            }
        }
        return names;
    }

    private void copyStickers(List<OpenBoardStickerData> stickers) {
        final List<String> placementIds = new ArrayList<>();
        final List<String> imageUrls = new ArrayList<>();
        final List<Point> positions = new ArrayList<>();
        for (OpenBoardStickerData sticker : stickers) {
            placementIds.add(sticker.getPlacementId());
            imageUrls.add(sticker.getImageUrl());
            positions.add(new Point(sticker.getX(), sticker.getY()));
        }
        boardViewModel.setPlacementIds(placementIds);
        boardViewModel.setImageUrls(imageUrls);
        boardViewModel.setPositions(positions);
    }
}
