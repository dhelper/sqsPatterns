package common.sqs.config;

import com.amazon.sqs.javamessaging.ProviderConfiguration;
import com.amazon.sqs.javamessaging.SQSConnectionFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import software.amazon.awssdk.services.sqs.SqsClient;

public class SqsConnectionFactoryConfig {
    @Value("${sqs.num.messages.prefetch:10}")
    private int numberOfMessagesToPrefetch;

    private final SqsClient sqsClient;

    public SqsConnectionFactoryConfig(SqsClient sqsClient) {
        this.sqsClient = sqsClient;
    }

    @Bean
    private SQSConnectionFactory getConnectionFactory() {
        return new SQSConnectionFactory(new ProviderConfiguration().withNumberOfMessagesToPrefetch(numberOfMessagesToPrefetch), sqsClient);
    }
}
