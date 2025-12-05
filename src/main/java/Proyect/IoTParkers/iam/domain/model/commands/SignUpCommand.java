/**
 * Sign up command
 * <p>
 *     This class represents the command to sign up a user.
 * </p>
 * @param username the username of the user
 * @param password the password of the user
 * @param roles the roles of the user
 *
 * @see com.acme.center.platform.iam.domain.model.aggregates.User
 */


package Proyect.IoTParkers.iam.domain.model.commands;

import Proyect.IoTParkers.iam.domain.model.entities.Role;

import java.util.List;


// SignUpCommand
public record SignUpCommand(String email, String password, List<Role> roles) { }

