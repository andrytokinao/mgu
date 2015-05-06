package com.linkeo.si.gestusr.utils.spring.security;

import org.springframework.security.userdetails.User;
import org.springframework.security.userdetails.UserDetails;

import java.util.List;

/**
 * Created by francois on 23/07/2014.
 */
public class WcbUserDetails extends User {
	private String client;
	private List<String> codeBoutons;

	public WcbUserDetails(UserDetails user, String client, List<String> codeBoutons) throws IllegalArgumentException {
		super(user.getUsername(), user.getPassword(), user.isEnabled(), user.isAccountNonExpired(), user.isCredentialsNonExpired(), user.isAccountNonLocked(), user.getAuthorities());
		this.client = client;
		this.codeBoutons = codeBoutons;
	}

	public String getClient() {
		return client;
	}
	public void setClient(String client) {
		this.client = client;
	}

	public List<String> getCodeBoutons() {
		return codeBoutons;
	}
	public void setCodeBoutons(List<String> codeBoutons) {
		this.codeBoutons = codeBoutons;
	}
}
