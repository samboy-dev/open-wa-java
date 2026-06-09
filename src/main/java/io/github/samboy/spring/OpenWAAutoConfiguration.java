package io.github.samboy.spring;

import io.github.samboy.OpenWAClient;
import io.github.samboy.client.AuthClient;
import io.github.samboy.client.MessageClient;
import io.github.samboy.client.SessionClient;
import io.github.samboy.client.WebhookClient;
import io.github.samboy.http.HttpTransport;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Auto-configuration class for Spring Boot applications.
 *
 * <p>Automatically registers {@link OpenWAClient} and its associated sub-clients
 * as Spring beans if {@code openwa.api-key} is configured.
 */
@Configuration
@EnableConfigurationProperties(OpenWAProperties.class)
@ConditionalOnProperty(prefix = "openwa", name = "api-key")
public class OpenWAAutoConfiguration {

    /**
     * Configures the OpenWAClient bean based on properties and available transport options.
     *
     * @param properties              the configured properties
     * @param customTransportProvider provider for a custom HttpTransport bean (if any)
     * @param restTemplateProvider    provider for a RestTemplate bean (if any)
     * @return the configured OpenWAClient instance
     */
    @Bean
    @ConditionalOnMissingBean
    public OpenWAClient openWAClient(
            OpenWAProperties properties,
            ObjectProvider<HttpTransport> customTransportProvider,
            ObjectProvider<RestTemplate> restTemplateProvider) {

        OpenWAClient.Builder builder = OpenWAClient.builder()
                .baseUrl(properties.getBaseUrl())
                .apiKey(properties.getApiKey())
                .connectTimeout(properties.getConnectTimeout())
                .readTimeout(properties.getReadTimeout())
                .writeTimeout(properties.getWriteTimeout());

        // 1. If the user defined a custom HttpTransport bean, use it.
        HttpTransport customTransport = customTransportProvider.getIfAvailable();
        if (customTransport != null) {
            builder.transport(customTransport);
        } else {
            // 2. Otherwise, if a RestTemplate bean is available in the application context, use it.
            RestTemplate restTemplate = restTemplateProvider.getIfAvailable();
            if (restTemplate != null) {
                builder.transport(restTemplate);
            }
            // 3. Otherwise, OpenWAClient builder will fall back to auto-detecting OkHttp on the classpath.
        }

        return builder.build();
    }

    /**
     * Registers the SessionClient as a Spring bean.
     *
     * @param client the OpenWAClient
     * @return the SessionClient
     */
    @Bean
    @ConditionalOnMissingBean
    public SessionClient sessionClient(OpenWAClient client) {
        return client.sessions();
    }

    /**
     * Registers the MessageClient as a Spring bean.
     *
     * @param client the OpenWAClient
     * @return the MessageClient
     */
    @Bean
    @ConditionalOnMissingBean
    public MessageClient messageClient(OpenWAClient client) {
        return client.messages();
    }

    /**
     * Registers the AuthClient as a Spring bean.
     *
     * @param client the OpenWAClient
     * @return the AuthClient
     */
    @Bean
    @ConditionalOnMissingBean
    public AuthClient authClient(OpenWAClient client) {
        return client.auth();
    }

    /**
     * Registers the WebhookClient as a Spring bean.
     *
     * @param client the OpenWAClient
     * @return the WebhookClient
     */
    @Bean
    @ConditionalOnMissingBean
    public WebhookClient webhookClient(OpenWAClient client) {
        return client.webhooks();
    }
}
