package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.sun.net.httpserver.HttpServer;
import entity.Board;
import entity.Task;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.DataAccessException;

/**
 * Tests loading boards from a small local server that answers like Firebase, so no
 * internet is needed. One of the boards was saved with data the app can't read.
 */
class FirebaseBoardDataAccessObjectTest {
    private HttpServer server;
    private FirebaseBoardDataAccessObject dao;

    @BeforeEach
    void setUp() throws IOException {
        final BoardJsonConverter converter = new BoardJsonConverter();
        final Board good = new Board("good", "Home", "mavi");
        good.addTask(new Task("t1", "Wash dishes", "", null, "#FFFFFF", List.of("mavi")));
        final Board broken = new Board("broken", "Old test board", "mavi");
        broken.addTask(new Task("t2", "Sweep", "", null, "#FFFFFF", List.of("mavi")));
        final JSONObject brokenJson = converter.toJson(broken, new HashMap<>());
        // Saved by older code: someone who isn't assigned is marked as having completed it.
        brokenJson.getJSONObject("tasks").getJSONObject("t2").put("completedBy", new JSONArray(List.of("andrew")));

        final JSONObject all = new JSONObject();
        all.put("good", converter.toJson(good, new HashMap<>()));
        all.put("broken", brokenJson);

        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/boards.json", exchange -> reply(exchange, all.toString()));
        server.createContext("/boards/broken.json", exchange -> reply(exchange, brokenJson.toString()));
        server.start();
        dao = new FirebaseBoardDataAccessObject("http://127.0.0.1:" + server.getAddress().getPort());
    }

    private static void reply(com.sun.net.httpserver.HttpExchange exchange, String body) throws IOException {
        final byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    @Test
    void aBoardThatCantBeReadIsSkippedOnTheDashboard() {
        final List<Board> boards = dao.getBoardsForUser("mavi");

        assertEquals(1, boards.size());
        assertEquals("good", boards.get(0).getId());
    }

    @Test
    void openingABoardThatCantBeReadIsALoadingError() {
        assertThrows(DataAccessException.class, () -> dao.getBoard("broken"));
    }
}
