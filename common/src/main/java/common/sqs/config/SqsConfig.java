package common.sqs.config;

import com.amazon.sqs.javamessaging.SQSConnectionFactory;
import com.amazon.sqs.javamessaging.SQSSession;
import common.sqs.helpers.SqsMessageListenerBase;
import jakarta.jms.Connection;
import jakarta.jms.MessageConsumer;
import jakarta.jms.Queue;
import jakarta.jms.Session;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

@Import({
        SqsConnectionFactoryConfig.class,
        SqsClientConfig.class
})
public class SqsConfig {
    @Value("${sqs.listener.queue.name}")
    private String listenerQueueName;

    @Value("${sqs.max.concurrent.consumers:10}")
    private int maxConcurrentConsumers;

    private final SqsMessageListenerBase messageListener;
    private final SQSConnectionFactory connectionFactory;

    public SqsConfig(SqsMessageListenerBase messageListener, SQSConnectionFactory sqsConnectionFactory) {
        this.messageListener = messageListener;
        this.connectionFactory = sqsConnectionFactory;
    }

    @Bean(initMethod = "start", destroyMethod = "stop")
    public JmsListenerContainer jmsListenerContainer() throws Exception {
        return new JmsListenerContainer(connectionFactory, listenerQueueName, messageListener, maxConcurrentConsumers);
    }

    public static class JmsListenerContainer {
        private final SQSConnectionFactory connectionFactory;
        private final String queueName;
        private final SqsMessageListenerBase messageListener;
        private final int concurrency;
        private Connection connection;

        public JmsListenerContainer(SQSConnectionFactory connectionFactory, String queueName,
                                    SqsMessageListenerBase messageListener, int concurrency) {
            this.connectionFactory = connectionFactory;
            this.queueName = queueName;
            this.messageListener = messageListener;
            this.concurrency = concurrency;
        }

        public void start() throws Exception {
            connection = connectionFactory.createConnection();
            for (int i = 0; i < concurrency; i++) {
                Session session = connection.createSession(false, SQSSession.UNORDERED_ACKNOWLEDGE);
                Queue queue = session.createQueue(queueName);
                MessageConsumer consumer = session.createConsumer(queue);
                consumer.setMessageListener(messageListener);
            }
            connection.start();
        }

        public void stop() throws Exception {
            if (connection != null) {
                connection.close();
            }
        }
    }
}
