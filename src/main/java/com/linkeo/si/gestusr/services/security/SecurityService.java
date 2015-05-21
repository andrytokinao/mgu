package com.linkeo.si.gestusr.services.security;

import org.springframework.security.Authentication;
import org.springframework.security.GrantedAuthority;
import org.springframework.security.context.SecurityContext;
import org.springframework.security.userdetails.UserDetails;

import com.linkeo.si.commons.directory.People;

/**
 * Defines all security's methods and constants.
 *
 * @author ravelomanantsoa Created on 15 avr. 2010
 */
public interface SecurityService {
	/**
	 * gets {@link SecurityContext}
	 *
	 * @return
	 */
	SecurityContext getSecurityContext();

	/**
	 * gets {@link Authentication}
	 *
	 * @return
	 */
	Authentication getAuthentication();

	/**
	 * gets user details
	 *
	 * @return
	 */
	UserDetails getUserDetails();

	/**
	 * gets authorities granted to the user
	 *
	 * @return
	 */
	GrantedAuthority[] getAuthorities();

	/**
	 * checks whether the user is in the given role
	 *
	 * @param role
	 * @return
	 */
	boolean isUserInRole(String role);

	/**
	 * checks whether the user is in any of the given roles.
	 *
	 * @param role the role
	 * @return true, if is user in any role
	 */
	boolean isUserInAnyRole(String... role);

	/**
	 * Gets the user ID.
	 *
	 * @return the user uid
	 */
	String getUserID();

	String getUserMainSecurityRole();

	People getPeopleFromUserID();

	People getPeopleFromUserID(String uid);

	/**
	 * Gets the user name.
	 *
	 * @return the user first name, or the user display name, or the user uid
	 */
	String getUserName();

	/**
	 * Gets the user name.
	 *
	 * @return the display user name, or the user uid
	 */
	String getFullUserName();

	/**
	 * Gets the user name.
	 *
	 * @return the user first name, or the user uid
	 */
	String getUserFirstName();
}
