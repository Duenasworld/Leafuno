package com.duenasworld.leafuno.app;

import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Boots the Spring web application and verifies the current root endpoint response. */
class LeafunoApplicationTests {

	@Test
	void startsTheApplicationAndReturnsStartupDataFromRootEndpoint() throws Exception {
		try (ConfigurableApplicationContext context = new SpringApplicationBuilder(LeafunoApplication.class)
				.web(WebApplicationType.SERVLET)
				.properties("server.port=0")
				.run()) {
			assertNotNull(context.getBean(LeafunoApplication.class));
			int port = context.getEnvironment().getProperty("local.server.port", Integer.class, 0);
			HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/")).GET().build();
			HttpResponse<String> response = HttpClient.newHttpClient()
					.send(request, HttpResponse.BodyHandlers.ofString());

			assertEquals(200, response.statusCode());
			assertTrue(response.body().contains("\"species\""));
		}
	}

}

