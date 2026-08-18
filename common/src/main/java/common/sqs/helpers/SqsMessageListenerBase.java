package common.sqs.helpers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import common.sqs.contracts.AttributesNames;
import lombok.extern.slf4j.Slf4j;

import jakarta.jms.Message;
import jakarta.jms.MessageListener;
import jakarta.jms.TextMessage;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

@Slf4j
public abstract class SqsMessageListenerBase implements MessageListener {
    private final Map<String, Consumer<Object>> typeToAction = new HashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @SuppressWarnings("unchecked")
    protected <T> void registerMessage(Class<? super T> messageType, Consumer<? super T> messageHandler) {
        typeToAction.put(messageType.getName(), o -> messageHandler.accept((T) o));
    }

    @Override
    public void onMessage(Message message) {
        try {
            var textMessage = (TextMessage) message;

            if (textMessage.getText() == null || textMessage.getText().isEmpty()) {
                log.warn("Received empty message {}", message.getJMSMessageID());
                return;
            }

            final String messageClass = message.getStringProperty(AttributesNames.MessageClass);
            if (messageClass == null || messageClass.isEmpty()) {
                log.warn("Received message without message class {}:\n{},", message.getJMSMessageID(), textMessage.getText());
                return;
            }

            log.info("found message of type:{}", messageClass);

            handleMessage(textMessage.getText(), messageClass);

            message.acknowledge();
        } catch (Exception exc) {
            log.error("Error while processing message:", exc);
        }
    }

    private void handleMessage(String text, String messageClass) throws ClassNotFoundException, JsonProcessingException {
        if (typeToAction.containsKey(messageClass)) {

            final Class<?> aClass = Class.forName(messageClass);

            var message = objectMapper.readValue(text, aClass);

            final Consumer<Object> consumer = typeToAction.get(messageClass);

            consumer.accept(message);
        }
    }
}
