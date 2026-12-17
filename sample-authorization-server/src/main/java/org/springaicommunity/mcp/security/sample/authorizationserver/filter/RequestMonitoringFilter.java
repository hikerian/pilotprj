package org.springaicommunity.mcp.security.sample.authorizationserver.filter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Enumeration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


public class RequestMonitoringFilter extends OncePerRequestFilter {
	private final Logger log = LoggerFactory.getLogger(RequestMonitoringFilter.class);
	
	
	public RequestMonitoringFilter() {
		this.log.debug("######################### Constructor");
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		
		ContentCachingRequestWrapper requestWrapper = new ContentCachingRequestWrapper(request, Integer.MAX_VALUE);
		ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper(response);
		
		try {
			filterChain.doFilter(requestWrapper, responseWrapper);
		} finally {
			String requestBody = this.extractBody(requestWrapper.getContentAsByteArray());
			String responseBody = this.extractBody(responseWrapper.getContentAsByteArray());
			
			String requestURL = requestWrapper.getRequestURL().toString();
			Enumeration<String> reqHeaderNames = requestWrapper.getHeaderNames();
			Collection<String> resHeaderNames = responseWrapper.getHeaderNames();
			
			this.log.info("######################### RequestURL: Req URL={}, Method={}", requestURL, requestWrapper.getMethod());
			while(reqHeaderNames.hasMoreElements()) {
				String name = reqHeaderNames.nextElement();
				String value = requestWrapper.getHeader(name);

				this.log.info("Req Header: {} = {}", name, value);
			}
			this.log.info("Req body: {}", requestBody);
			this.log.info("######################### Response: Status={}", responseWrapper.getStatus());
			for(String name : resHeaderNames) {
				Collection<String> values = responseWrapper.getHeaders(name);

				this.log.info("Res Header: {} = {}", name, values);
			}
			this.log.info("Res body: {}", responseBody);
			
			responseWrapper.copyBodyToResponse();
		}
	}
	
	private String extractBody(byte[] content) {
		if(content == null || content.length == 0) {
			return "";
		}
		String body = new String(content, StandardCharsets.UTF_8);
		
		return body;
	}













}
