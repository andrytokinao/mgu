package com.linkeo.si.gestusr.utils.spring.security;

import org.apache.commons.collections.ListUtils;
import org.apache.log4j.Logger;
import org.springframework.dao.DataAccessException;
import org.springframework.security.GrantedAuthority;
import org.springframework.security.GrantedAuthorityImpl;
import org.springframework.security.userdetails.UserDetails;
import org.springframework.security.userdetails.UserDetailsService;
import org.springframework.security.userdetails.UsernameNotFoundException;
import org.springframework.security.userdetails.jdbc.JdbcDaoImpl;
import org.springframework.security.userdetails.jdbc.JdbcUserDetailsManager;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @author sbennisfeddoul
 * 
 */
public class AppUserDetailsService extends JdbcDaoImpl implements UserDetailsService {
	private JdbcUserDetailsManager jdbcUserService;

	private Map<String, String> roleMap = new LinkedHashMap<String, String>();
	
	private Logger logger = Logger.getLogger(getClass());

	public AppUserDetailsService() {
	}

	public AppUserDetailsService(JdbcUserDetailsManager jdbcUserService, Map<String, String> roleMap) {
		super();
		this.jdbcUserService = jdbcUserService;
		this.roleMap = roleMap;
	}
	

	/**
	 * @param jdbcUserService the jdbcUserService to set
	 */
	public void setJdbcUserService(JdbcUserDetailsManager jdbcUserService) {
		this.jdbcUserService = jdbcUserService;
	}

	/**
	 * @param roleMap the roleMap to set
	 */
	public void setRoleMap(Map<String, String> roleMap) {
		this.roleMap = roleMap;
	}
	
	
	
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException, DataAccessException {
		UserDetails user = jdbcUserService.loadUserByUsername(username);
		GrantedAuthority[]  authorities = user.getAuthorities();
		List<GrantedAuthority> listAuthorities = new ArrayList<GrantedAuthority>();
		for (GrantedAuthority authority : authorities) {
			String baseRole = authority.getAuthority();
			if (roleMap.get(baseRole) != null) {
				String[] applicationDeveloppedRoles = StringUtils.commaDelimitedListToStringArray(roleMap.get(baseRole));
				logger.debug("Mapping found for " + baseRole + " : " + Arrays.toString(applicationDeveloppedRoles));
				for (String applicationRole : applicationDeveloppedRoles) {
					GrantedAuthority applicationAuthority = new GrantedAuthorityImpl(applicationRole.trim());
					listAuthorities.add(applicationAuthority);
					logger.info("Role " + applicationAuthority.getAuthority() + " granted.");
				}
			}
		}

		String client = getJdbcTemplate().queryForObject("SELECT utilisateur.client_id as client FROM utilisateur WHERE utilisateur.identifiant = ?", String.class, username);

		List<String> cbs = null;
		if (org.apache.commons.lang.StringUtils.isNotBlank(client)) {
			cbs = getJdbcTemplate().queryForList("SELECT cb.code_canal FROM produit p LEFT JOIN canal cb ON (p.id = cb.produit_id) WHERE p.client_id = ?", String.class, client);
		}
		if (cbs == null) {
			cbs = ListUtils.EMPTY_LIST;
		}
		logger.debug("Login '" + username + "' ==> client_id:'" + client + "' / Nb code boutons: " + cbs.size());

		return createUserDetails(username, user, listAuthorities.toArray(new GrantedAuthorityImpl[listAuthorities.size()]), client, cbs);
	}

	protected WcbUserDetails createUserDetails(String username, UserDetails userFromUserQuery, GrantedAuthority[] combinedAuthorities, String client, List<String> codeBoutons) {
		UserDetails user = super.createUserDetails(username, userFromUserQuery, combinedAuthorities);
		return new WcbUserDetails(user, client, codeBoutons);
	}
}
