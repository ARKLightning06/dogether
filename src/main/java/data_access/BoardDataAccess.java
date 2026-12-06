package data_access;

import use_case.add_sticker.AddStickerDataAccessInterface;
import use_case.add_task.AddTaskDataAccessInterface;
import use_case.complete_task.CompleteTaskDataAccessInterface;
import use_case.create_board.CreateBoardDataAccessInterface;
import use_case.edit_task.EditTaskDataAccessInterface;
import use_case.filter_tasks_by_status.FilterTasksDataAccessInterface;
import use_case.load_dashboard.LoadDashboardDataAccessInterface;
import use_case.move_task_to_list.MoveTaskToListDataAccessInterface;
import use_case.open_board.OpenBoardDataAccessInterface;
import use_case.remove_sticker.RemoveStickerDataAccessInterface;
import use_case.rename_list.RenameListDataAccessInterface;
import use_case.undo_complete_task.UndoCompleteTaskDataAccessInterface;
import use_case.view_completion_count.ViewCompletionCountDataAccessInterface;

/**
 * Combines the board persistence ports required by the application builder.
 * Individual interactors continue to depend on their own narrower ports.
 */
public interface BoardDataAccess extends AddStickerDataAccessInterface,
        AddTaskDataAccessInterface,
        CompleteTaskDataAccessInterface,
        CreateBoardDataAccessInterface,
        EditTaskDataAccessInterface,
        FilterTasksDataAccessInterface,
        LoadDashboardDataAccessInterface,
        MoveTaskToListDataAccessInterface,
        OpenBoardDataAccessInterface,
        RemoveStickerDataAccessInterface,
        RenameListDataAccessInterface,
        UndoCompleteTaskDataAccessInterface,
        ViewCompletionCountDataAccessInterface {
}
