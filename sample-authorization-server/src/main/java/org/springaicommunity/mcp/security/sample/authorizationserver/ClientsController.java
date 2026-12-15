package org.springaicommunity.mcp.security.sample.authorizationserver;

import java.util.Base64;
import java.util.Collection;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.server.authorization.client.InMemoryRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.util.ReflectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
class ClientsController {
	private final Logger log = LoggerFactory.getLogger(ClientsController.class);
	private final InMemoryRegisteredClientRepository registeredClientRepository;
	

	ClientsController(RegisteredClientRepository registeredClientRepository) {
		this.registeredClientRepository = (InMemoryRegisteredClientRepository) registeredClientRepository;
	}

	@GetMapping("/clients")
	public Collection<RegisteredClient> clients() {
		this.log.debug("clients");
		
		var clientId = ReflectionUtils.findField(InMemoryRegisteredClientRepository.class, "clientIdRegistrationMap");
		ReflectionUtils.makeAccessible(clientId);
		
		@SuppressWarnings("unchecked")
		Map<String, RegisteredClient> clients = (Map<String, RegisteredClient>) ReflectionUtils.getField(clientId, this.registeredClientRepository);
		
		return clients.values();
	}


}
