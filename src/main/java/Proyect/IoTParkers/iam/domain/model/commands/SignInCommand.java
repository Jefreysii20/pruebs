package Proyect.IoTParkers.iam.domain.model.commands;

/**
 * Sign in command
 * <p>
 *     This class represents the command to sign in a user.
 * </p>
 * @param email the username of the user
 * @param password the password of the user
 *
 * @see Proyect.IoTParkers.iam.domain.model.aggregates.User
 */


// SignInCommand
public record SignInCommand(String email, String password) { }


