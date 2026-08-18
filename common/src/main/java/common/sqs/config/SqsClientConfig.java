package common.sqs.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;

import java.net.URI;

public class SqsClientConfig {
    @Value("${sqs.endpoint:http://localhost:9336}")
    private String sqsEndpoint;
    @Value("${sqs.signingRegion:us-west-2}")
    private String signingRegion;


    @Bean(name = "standardSqsClient")
    public SqsClient standardSqsClient() {

        return SqsClient.builder()
                .credentialsProvider(DefaultCredentialsProvider.create())
                .endpointOverride(URI.create(sqsEndpoint))
                .region(Region.of(signingRegion))
                .build();
    }
}
