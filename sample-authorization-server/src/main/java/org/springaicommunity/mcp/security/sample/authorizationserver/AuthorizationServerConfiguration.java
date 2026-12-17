/*
 * Copyright 2025-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springaicommunity.mcp.security.sample.authorizationserver;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springaicommunity.mcp.security.sample.authorizationserver.filter.RequestMonitoringFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.session.DisableEncodeUrlFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;


/**
 * @author Daniel Garnier-Moiroux
 */
@Configuration
@EnableWebSecurity
class AuthorizationServerConfiguration {
	private final Logger log = LoggerFactory.getLogger(AuthorizationServerConfiguration.class);

	/**
	 * This customizes default security so that we can access the MCP Server with the MCP
	 * inspector.
	 * @deprecated DO NOT do this in production.
	 */
	@Bean
	@Deprecated
	Customizer<HttpSecurity> mcpInspectorCustomizations() {
		return http -> {
			http.csrf(CsrfConfigurer::disable);
			http.cors(cors -> cors.configurationSource(corsConfigurationSource()));
			
			this.log.debug("@@@@@@@@@@@@@@@@@@@@@@@@ mcpInspectorCustomizations");
			http.addFilterBefore(new RequestMonitoringFilter(), DisableEncodeUrlFilter.class);
		};
	}

	static CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration configuration = new CorsConfiguration();
		configuration.setAllowedOriginPatterns(List.of("*"));
		configuration.setAllowedMethods(List.of("*"));
		configuration.setAllowedHeaders(List.of("*"));
		configuration.setAllowCredentials(true);

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", configuration);
		return source;
	}
	
	@Bean
	OAuth2TokenCustomizer<JwtEncodingContext> jwtTokenCustomizer() {
		return context -> {
			if(OAuth2TokenType.ACCESS_TOKEN.equals(context.getTokenType())) {
				Authentication principal = context.getPrincipal();
				
				List<String> roles = principal.getAuthorities().stream()
						.map(GrantedAuthority::getAuthority)
						.toList();
				
				context.getClaims().claims(claims -> {
					claims.put("roles", roles);
					claims.put("grant_type", context.getAuthorizationGrantType().getValue());
				});
			}
		};
	}
	
	////////////////////////////////// Customize ///////////////////////////////////////
	//	@Bean
	//	SecurityFilterChain securityFilterChain(HttpSecurity http, RequestMonitoringFilter requestMonitoringFilter) throws Exception {
	//		this.log.debug("@@@@@@@@@@@@@@@@@@@@@@@@ securityFilterChain");
	//		
	//		http.addFilterBefore(requestMonitoringFilter, AuthorizationFilter.class);
	//		
	//		return http.build();
	//	}

}
