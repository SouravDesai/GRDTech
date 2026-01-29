package com.eclipseditto.configuration;

import java.util.concurrent.TimeUnit;

import org.eclipse.ditto.base.model.json.JsonSchemaVersion;
import org.eclipse.ditto.client.DittoClient;
import org.eclipse.ditto.client.DittoClients;
import org.eclipse.ditto.client.configuration.BasicAuthenticationConfiguration;
import org.eclipse.ditto.client.configuration.WebSocketMessagingConfiguration;
import org.eclipse.ditto.client.messaging.AuthenticationProvider;
import org.eclipse.ditto.client.messaging.AuthenticationProviders;
import org.eclipse.ditto.client.messaging.MessagingProvider;
import org.eclipse.ditto.client.messaging.MessagingProviders;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import jakarta.annotation.PreDestroy;

@Configuration
public class DittoClientConfiguration {

    private static final Logger logger =
            LoggerFactory.getLogger(DittoClientConfiguration.class);

    @Value("${ditto.websocket-uri}")
    private String websocketUri;

    @Value("${ditto.username}")
    private String username;

    @Value("${ditto.password}")
    private String password;

    @Value("${ditto.connection-timeout-seconds:30}")
    private int connectionTimeoutSeconds;

    private DittoClient dittoClient;

    @Bean
    public DittoClient dittoClient() {

        logger.info("Starting Eclipse Ditto client configuration");
        logger.info("Connecting to Ditto WebSocket: {}", websocketUri);

        AuthenticationProvider authenticationProvider =
                AuthenticationProviders.basic(
                        BasicAuthenticationConfiguration.newBuilder()
                                .username(username)
                                .password(password)
                                .build()
                );

        MessagingProvider messagingProvider =
                MessagingProviders.webSocket(
                        WebSocketMessagingConfiguration.newBuilder()
                                .endpoint(websocketUri)
                                .jsonSchemaVersion(JsonSchemaVersion.V_2)
                                .build(),
                        authenticationProvider
                );

        try {
            dittoClient = DittoClients
                    .newInstance(messagingProvider)
                    .connect()
                    .toCompletableFuture()
                    .get(connectionTimeoutSeconds, TimeUnit.SECONDS);

            logger.info("✅ Successfully connected to Eclipse Ditto");

            return dittoClient;

        } catch (Exception e) {
            logger.error("❌ Failed to connect to Eclipse Ditto", e);
            throw new IllegalStateException(
                    "Cannot start application without Ditto connection at "
                            + websocketUri,
                    e
            );
        }
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @PreDestroy
    public void shutdown() {
        if (dittoClient != null) {
            try {
                logger.info("Shutting down Ditto client");
                dittoClient.destroy();
            } catch (Exception e) {
                logger.error("Error shutting down Ditto client", e);
            }
        }
    }
}
