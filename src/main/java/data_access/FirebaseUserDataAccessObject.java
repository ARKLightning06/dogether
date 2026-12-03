package data_access;

import entity.User;
import entity.UserFactory;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.json.JSONException;
import org.json.JSONObject;
import use_case.DataAccessException;
import use_case.login.LoginDataAccessInterface;
import use_case.logout.LogoutDataAccessInterface;
import use_case.signup.SignupDataAccessInterface;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Loads and saves users in Firebase Realtime Database through its REST API.
 * Each user is stored at users/{key}, where the key is the username made safe for
 * Firebase (Firebase keys can't contain characters like . # $ [ ] or /).
 * Also remembers who is currently logged in.
 */
public class FirebaseUserDataAccessObject implements SignupDataAccessInterface,
        LoginDataAccessInterface, LogoutDataAccessInterface {
    private static final MediaType JSON = MediaType.get("application/json");

    private final OkHttpClient client = new OkHttpClient();
    private final UserFactory userFactory;
    private final String dbUrl;
    private String currentUsername;

    /**
     * Creates the data access object.
     * @param dbUrl the Database URL
     * @param userFactory the factory that creates User objects
     */
    public FirebaseUserDataAccessObject(String dbUrl, UserFactory userFactory) {
        if (dbUrl == null || dbUrl.isBlank()) {
            throw new IllegalArgumentException("FIREBASE_DB_URL is not set");
        }
        if (dbUrl.endsWith("/")) {
            this.dbUrl = dbUrl.substring(0, dbUrl.length() - 1);
        } else {
            this.dbUrl = dbUrl;
        }
        this.userFactory = userFactory;
    }

    /**
     *
     * @param username is the user being searched for
     * @return true if it exists; false otherwise
     */
    @Override
    public boolean existsByUsername(String username) {
        return fetchUser(username) != null;
    }

    /**
     * @param username the username to look up
     * @return the user with the given username
     */

    @Override
    public User get(String username) {
        final JSONObject json = fetchUser(username);
        if (json == null) {
            return null;
        }
        try {
            return userFactory.create(json.getString("username"), json.getString("password"));
        } catch (JSONException ex) {
            throw new DataAccessException("Couldn't read user " + username, ex);
        }
    }

    /**
     * Saves the user to the database
     * @param user is the user to be saved
     */
    @Override
    public void save(User user) {
        try {
            final JSONObject json = new JSONObject();
            json.put("username", user.getUsername());
            json.put("password", user.getPassword());
            final Request request = new Request.Builder()
                    .url(userUrl(user.getUsername()))
                    .put(RequestBody.create(json.toString(), JSON))
                    .build();
            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new DataAccessException("Firebase returned " + response.code());
                }
            }
        } catch (IOException | JSONException ex) {
            throw new DataAccessException("Couldn't save user " + user.getUsername(), ex);
        }
    }

    /**
     * Sets the current user's username
     * @param username the current username
     */
    @Override
    public void setCurrentUsername(String username) {
        this.currentUsername = username;
    }

    /**
     * @return the username of the current username
     */
    @Override
    public String getCurrentUsername() {
        return currentUsername;
    }

    /** Returns the stored user as JSON, or null if there is no such user. */
    private JSONObject fetchUser(String username) {
        final Request request = new Request.Builder().url(userUrl(username)).get().build();
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new DataAccessException("Firebase returned " + response.code());
            }
            final String text = response.body().string().trim();
            if ("null".equals(text)) {
                return null;
            }
            return new JSONObject(text);
        } catch (IOException | JSONException ex) {
            throw new DataAccessException("Couldn't load user " + username, ex);
        }
    }

    private String userUrl(String username) {
        return dbUrl + "/users/" + toKey(username) + ".json";
    }

    private static String toKey(String username) {
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(username.getBytes(StandardCharsets.UTF_8));
    }
}
