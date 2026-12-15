package org.springaicommunity.mcp.security.sample.authorizationserver.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;


@Service
public class CustomUserDetailsService implements UserDetailsService {
	private final Logger log = LoggerFactory.getLogger(CustomUserDetailsService.class);
	
	
	public CustomUserDetailsService() {
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		this.log.debug("CustomUserDetailsService.loadUserByUsername(username: {})", username);
		
		return User.withUsername(username)
				.password("{noop}" + username)
				.disabled(false)
				.build();
	}


}
