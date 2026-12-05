package data_access;

import use_case.login.LoginDataAccessInterface;
import use_case.logout.LogoutDataAccessInterface;
import use_case.signup.SignupDataAccessInterface;

/**
 * Combines account persistence and session ports required by the application builder.
 * Individual interactors continue to depend on their own narrower ports.
 */
public interface UserDataAccess extends LoginDataAccessInterface,
        LogoutDataAccessInterface,
        SignupDataAccessInterface {
}
