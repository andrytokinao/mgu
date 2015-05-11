package com.linkeo.si.gestusr.services.security;

import com.linkeo.si.gestusr.utils.spring.security.WcbUserDetails;
import org.springframework.security.Authentication;
import org.springframework.security.GrantedAuthority;
import org.springframework.security.context.SecurityContext;
import org.springframework.security.userdetails.UserDetails;

import java.util.List;

/**
 * @author sbennisfeddoul
 * 
 */
public interface SecurityService {

	/**
	 * Gets the SecurityContext
	 */
	public SecurityContext getSecurityContext();

	/**
	 * Gets the Authentication
	 */
	public Authentication getAuthentication();

	/**
	 * Gets user details
	 */
	public UserDetails getUserDetails();

	public WcbUserDetails getWcbUserDetails();

	/**
	 * gets authorities granted to the user
	 *
	 * @return
	 */
	public GrantedAuthority[] getAuthorities();

	/**
	 * checks whether the user is in the given role
	 *
	 * @param role
	 * @return
	 */
	public boolean isUserInRole(String role);

	/**
	 * checks whether the user is in any of the given roles.
	 *
	 * @param role the role
	 * @return true, if is user in any role
	 */
	public boolean isUserInAnyRole(String... role);

	/**
	 * Gets the user ID.
	 *
	 * @return the user uid
	 */
	public String getUserID();

	public String getUserClient();

	public List<String> getUserCodesBoutons();

	public boolean hasUserCodeBouton(String codeBouton);



    /**
     * Gets the user name.
     *
     * @return the user first name, or the user display name, or the user uid
     */
    public String getUserName();

    /**
     * Gets the user name.
     *
     * @return the display user name, or the user uid
     */
    public String getFullUserName();

    /**
     * Gets the user name.
     *
     * @return the user first name, or the user uid
     */
    public String getUserFirstName();

    public String getUserMainSecurityRole();
}
