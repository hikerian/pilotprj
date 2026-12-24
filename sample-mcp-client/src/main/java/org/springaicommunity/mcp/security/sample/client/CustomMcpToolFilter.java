package org.springaicommunity.mcp.security.sample.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.McpConnectionInfo;
import org.springframework.ai.mcp.McpToolFilter;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import io.modelcontextprotocol.spec.McpSchema.Tool;


@Component
public class CustomMcpToolFilter implements McpToolFilter {
	private final Logger log = LoggerFactory.getLogger(CustomMcpToolFilter.class);
	
	
	public CustomMcpToolFilter() {
	}

	@Override
	public boolean test(McpConnectionInfo t, Tool u) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		
		this.log.debug("@@ Client Name: {}, Description: {}, Title: {}, WebSiteUrl: {}", t.clientInfo().name(), t.clientInfo().description(), t.clientInfo().title(), t.clientInfo().websiteUrl());
		this.log.debug("@@ Tool Name: {}, Title: {}, Description: {}", u.name(), u.title(), u.description());
		this.log.debug("@@ Auth Name: {}, Detail: {}, Auth: {}", authentication.getName(), authentication.getDetails(), authentication);
		
		
		return true;
	}

}
