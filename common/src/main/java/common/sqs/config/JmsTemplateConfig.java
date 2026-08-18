package common.sqs.config;

import com.amazon.sqs.javamessaging.SQSConnectionFactory;
import jakarta.jms.Connection;
import jakarta.jms.MessageProducer;
import jakarta.jms.Session;
import jakarta.jms.TextMessage;
import org.springframework.context.annotation.Bean;

public class JmsTemplateConfig {
    private final SQSConnectionFactory connectionFactory;

    public JmsTemplateConfig(SQSConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    @Bean(name = "defaultJmsTemplate")
    public JmsMessageSender defaultJmsTemplate() {
        return new JmsMessageSender(this.connectionFactory);
    }

    public static class JmsMessageSender {
        private final SQSConnectionFactory connectionFactory;

        public JmsMessageSender(SQSConnectionFactory connectionFactory) {
            this.connectionFactory = connectionFactory;
        }

        public void convertAndSend(String destinationName, String messageText) throws Exception {
            try (Connection connection = connectionFactory.createConnection()) {
                Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
                jakarta.jms.Queue queue = session.createQueue(destinationName);
                MessageProducer producer = session.createProducer(queue);
                TextMessage message = session.createTextMessage(messageText);
                producer.send(message);
            }
        }
    }
}
