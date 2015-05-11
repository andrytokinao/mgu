package com.linkeo.si.gestusr.services.security;

import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.utils.spring.security.WcbUserDetails;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ldap.NameNotFoundException;
import org.springframework.security.Authentication;
import org.springframework.security.GrantedAuthority;
import org.springframework.security.context.SecurityContext;
import org.springframework.security.context.SecurityContextHolder;
import org.springframework.security.userdetails.UserDetails;

import java.util.List;

/**
 * @author sbennisfeddoul
 * 
 */
public class SecurityServiceImpl implements SecurityService {
    private Logger log = LoggerFactory.getLogger(getClass());

    @Inject
    private PeopleDao peopleDao;
	/**
	 * Gets user details
	 */
	@Override
	public UserDetails getUserDetails() {
		Authentication authentication = getAuthentication();
		if (authentication == null)
			return null;
		return (UserDetails) authentication.getPrincipal();
	}

	public WcbUserDetails getWcbUserDetails() {
		return (WcbUserDetails) getUserDetails();
	}
	
    /**
     * Gets the Authentication
     */
	@Override
    public Authentication getAuthentication()
    {
		SecurityContext securityContext = getSecurityContext();
		if(securityContext == null)
			return null;
		return securityContext.getAuthentication();
    }
	
	 /**
     * Gets the SecurityContext
     */
	@Override
    public SecurityContext getSecurityContext()
    {
	    return SecurityContextHolder.getContext();
    }

	@Override
	public GrantedAuthority[] getAuthorities() {
		Authentication authentication = getAuthentication();
		return (authentication != null ? authentication.getAuthorities() : null);
	}

	public String getUserID() {
		UserDetails userDetails = getUserDetails();
		return (userDetails != null ? userDetails.getUsername() : null);
	}

	@Override
	public boolean isUserInRole(String role) {
		boolean res = false;
		GrantedAuthority[] grantedAuthorities = getAuthorities();
		if (grantedAuthorities != null) {
			for (GrantedAuthority grantedAuthority : grantedAuthorities) {
				if (StringUtils.equalsIgnoreCase(grantedAuthority.getAuthority(), role)) {
					res = true;
					break;
				}
			}
		}
		return res;
	}

	@Override
	public boolean isUserInAnyRole(String... roles) {
		if (roles == null || roles.length == 0)
			return false;

		GrantedAuthority[] grantedAuthorities = getAuthorities();
		if (grantedAuthorities == null)
			return false;

		for (GrantedAuthority grantedAuthority : grantedAuthorities) {
			for (String role : roles) {
				if (StringUtils.equalsIgnoreCase(grantedAuthority.getAuthority(), role))
					return true;
			}
		}

		return false;
	}


	public String getUserClient() {
		return getWcbUserDetails().getClient();
	}

	public List<String> getUserCodesBoutons() {
		return getWcbUserDetails().getCodeBoutons();
	}

	public boolean hasUserCodeBouton(String codeBouton) {
		List<String> cbs = getUserCodesBoutons();
		return (CollectionUtils.isNotEmpty(cbs) && StringUtils.isNotBlank(codeBouton) && cbs.contains(codeBouton));
	}


    /**
     * Gets the user name.
     *
     * @return the user first name, or the user display name, or the user uid
     */
    public String getUserName() {
        String res = null;
        String uid = getUserID();
        try {
            People people = getPeopleFromUserID(uid);
            if (people != null) {
                res = StringUtils.defaultIfEmpty(people.getFirstName(), people.getDisplayName());
            }
        } catch (Exception exc) {
            log.warn("Unable to retrieve user name: " + exc.getMessage());
        }
        return (res != null ? res : uid);
    }


    /**
     * Gets the user name.
     *
     * @return the display user name, or the user uid
     */
    public String getFullUserName() {
        String res = null;
        String uid = getUserID();
        try {
            People people = getPeopleFromUserID(uid);
            if (people != null) {
                res = people.getDisplayName();
            }
        } catch (Exception exc) {
            log.warn("Unable to retrieve user full name: " + exc.getMessage());
        }
        return (res != null ? res : uid);
    }


    /**
     * Gets the user name.
     *
     * @return the user first name, or the user uid
     */
    public String getUserFirstName() {
        String res = null;
        String uid = getUserID();
        try {
            People people = getPeopleFromUserID(uid);
            if (people != null) {
                res = people.getFirstName();
            }
        } catch (Exception exc) {
            log.warn("Unable to retrieve user first name: " + exc.getMessage());
        }
        return (res != null ? res : uid);
    }


    public People getPeopleFromUserID(String uid) {
        People people = null;
        try {
            people = peopleDao.findByUid(uid);
        } catch (NameNotFoundException exc) {
            log.warn("User " + uid + " was not found in LDAP: " + exc.getMessage());
        }
        return people;
    }


    public String getUserMainSecurityRole() {
        String mainRole = null;

        GrantedAuthority[] list = getAuthorities();
        if (list != null) {
            for (GrantedAuthority ga : list) {
                if (StringUtils.equalsIgnoreCase(ga.getAuthority(), "ROLE_ADMIN"))
                    mainRole = "ADMIN";
                if (mainRole != null)
                    break;
            }
        }

        return mainRole;
    }

}
