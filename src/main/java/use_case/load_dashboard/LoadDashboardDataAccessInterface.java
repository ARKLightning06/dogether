package use_case.load_dashboard;

import java.util.List;
import entity.Board;

/**
 * What the load dashboard use case needs from storage.
 */
public interface LoadDashboardDataAccessInterface {
    /**
     Returns every board the user owns or is a member of
     @param username the user whose boards to find
     @return the user's boards, or an empty list if they have none
     @throws use_case.DataAccessException if the boards couldn't be loaded
     */
    List<Board> getBoardsForUser(String username);
}
