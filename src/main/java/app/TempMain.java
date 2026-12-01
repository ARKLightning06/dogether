
package app;

import data_access.InMemoryBoardDataAccessObject;
import entity.Board;
import entity.Task;
import entity.TaskFactory;
import interface_adapter.add_task.AddTaskController;
import interface_adapter.add_task.AddTaskPresenter;
import use_case.add_task.AddTaskInteractor;
import entity.Permission;
import interface_adapter.ViewManagerModel;
import interface_adapter.board.BoardViewModel;
import interface_adapter.edit_task.EditTaskController;
import interface_adapter.edit_task.EditTaskPresenter;
import interface_adapter.edit_task.EditTaskState;
import interface_adapter.edit_task.EditTaskViewModel;
import use_case.edit_task.EditTaskInteractor;
import view.EditTaskView;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.time.LocalDate;
import java.util.List;

public class TempMain {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            Board board = new Board(
                    "board1", "Test Board", "alice");

            board.addMember("bob", Permission.EDIT);
            board.addMember("charlie", Permission.VIEW);
            board.addMember("david", Permission.EDIT);
            board.addMember("emma", Permission.VIEW);

            Task task = new Task(
                    "task1",
                    "Finish Assignment",
                    "Complete the CSC207 assignment",
                    LocalDate.of(2026, 12, 5),
                    "#FF0000",
                    List.of("alice", "bob"));

            board.addTask(task);

            InMemoryBoardDataAccessObject dao =
                    new InMemoryBoardDataAccessObject();

            dao.saveBoard(board);

            EditTaskViewModel editTaskViewModel =
                    new EditTaskViewModel();

            BoardViewModel boardViewModel =
                    new BoardViewModel();

            ViewManagerModel viewManagerModel =
                    new ViewManagerModel();

            boardViewModel.setBoardId(board.getId());
            boardViewModel.setTitle(board.getTitle());
            boardViewModel.setTaskIds(List.of(task.getId()));
            boardViewModel.setTaskNames(List.of(task.getName()));
            boardViewModel.setTotalCount(board.getTasks().size());

            EditTaskPresenter presenter =
                    new EditTaskPresenter(
                            editTaskViewModel,
                            boardViewModel,
                            viewManagerModel);

            EditTaskInteractor interactor =
                    new EditTaskInteractor(dao, presenter);

            EditTaskController controller =
                    new EditTaskController(interactor);

            AddTaskPresenter addTaskPresenter = new AddTaskPresenter(
                    editTaskViewModel, boardViewModel, viewManagerModel);
            AddTaskInteractor addTaskInteractor = new AddTaskInteractor(
                    dao, addTaskPresenter, new TaskFactory());
            AddTaskController addTaskController = new AddTaskController(addTaskInteractor);

            editTaskViewModel.setState(new EditTaskState());

            EditTaskView view = new EditTaskView(
                    editTaskViewModel,
                    addTaskController,
                    controller);

            view.setEditorContext(
                    "alice",
                    board.getId(),
                    board.getMembers().keySet());

            viewManagerModel.addPropertyChangeListener(event -> {
                Board savedBoard = dao.getBoard(board.getId());
                System.out.println("Save successful! Total tasks: " + savedBoard.getTasks().size());
                for (Task savedTask : savedBoard.getTasks()) {
                    System.out.println(savedTask.getId() + ": " + savedTask.getName());
                    System.out.println("Description: " + savedTask.getDescription());
                    System.out.println("Deadline: " + savedTask.getDeadline());
                    System.out.println("Colour: " + savedTask.getColour());
                    System.out.println("Assignees: " + savedTask.getAssignees());
                    System.out.println("Status: " + savedTask.getStatus());
                }
            });

            JFrame frame = new JFrame("Add Task Test");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(view);
            frame.setSize(800, 800);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
