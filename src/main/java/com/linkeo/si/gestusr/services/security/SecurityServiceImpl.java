package com.linkeo.si.gestusr.services.security;

import com.linkeo.si.gestusr.utils.spring.security.WcbUserDetails;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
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
}
