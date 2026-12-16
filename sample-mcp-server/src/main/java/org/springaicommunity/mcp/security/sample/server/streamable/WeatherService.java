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

package org.springaicommunity.mcp.security.sample.server.streamable;

import java.time.LocalDateTime;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;


/**
 * @author Christian Tzolov
 */
@Service
public class WeatherService {
	private final Logger log = LoggerFactory.getLogger(WeatherService.class);

	private final RestClient restClient;

	
	public WeatherService() {
		this.restClient = RestClient.create();
	}

	/**
	 * The response format from the Open-Meteo API
	 */
	public record WeatherResponse(Current current) {
		public record Current(LocalDateTime time, int interval, double temperature_2m) { }
	}

	@McpTool(name = "current-temperature",
			description = "Get the current temperature (in celsius) for a specific location")
	public WeatherResponse getTemperature(@ToolParam(description = "The location latitude") double latitude,
			@ToolParam(description = "The location longitude") double longitude) {
		
		this.log.debug("getTemperature(latitude: {}, longitude: {}", latitude, longitude);
		
		this.verifyJwtToken();
		
		
		return this.restClient.get()
			.uri("https://api.open-meteo.com/v1/forecast?latitude={latitude}&longitude={longitude}&current=temperature_2m",
					latitude, longitude)
			.retrieve()
			.body(WeatherResponse.class);
	}

	@McpTool(name = "greet", description = "Greet the current user, by name, based on their authentication")
	public String greet() {
		return "Hello, %s!".formatted(SecurityContextHolder.getContext().getAuthentication().getName());
	}
	
	private void verifyJwtToken() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		
		this.log.debug("verifyJwtToken: Authentication: {}", authentication);
		
		if(authentication instanceof JwtAuthenticationToken jwtAuth) {
			Jwt jwt = jwtAuth.getToken();
			
			Map<String, Object> map =  Map.of(
					"subject", jwt.getSubject()
					, "issuer", jwt.getIssuer()
					, "expiresAt", jwt.getExpiresAt()
					, "claims", jwt.getClaims()
					, "tokenValue", jwt.getTokenValue()
			);
			
			this.log.debug("Jwt: {}", map);
		}
		
		
		
	}











}
