package data_access;

import entity.UserFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;


/**
 * Only tests the parts that don't talk to Firebase, so no internet is needed.
 */
class FirebaseUserDataAccessObjectTest {

    private static final String FAKE_URL = "https://example-rtdb.firebaseio.com";

    @Test
    void currentUsernameStartsEmptyAndCanBeChanged() {
        final FirebaseUserDataAccessObject dao =
                new FirebaseUserDataAccessObject(FAKE_URL, new UserFactory());

        assertNull(dao.getCurrentUsername());

        dao.setCurrentUsername("ehi");
        assertEquals("ehi", dao.getCurrentUsername());

        dao.setCurrentUsername(null);
        assertNull(dao.getCurrentUsername());
    }

    @Test
    void blankUrlIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new FirebaseUserDataAccessObject(" ", new UserFactory()));
    }

    @Test
    void nullUrlIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new FirebaseUserDataAccessObject(null, new UserFactory()));
    }
}
