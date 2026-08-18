package common.sqs.helpers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import common.sqs.contracts.AttributesNames;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.GetQueueUrlRequest;
import software.amazon.awssdk.services.sqs.model.GetQueueUrlResponse;
import software.amazon.awssdk.services.sqs.model.MessageAttributeValue;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageResponse;

@Slf4j
public class SqsMessageSender {
    private final SqsClient sqsClient;
    private final String queueName;

    public SqsMessageSender(SqsClient sqsClient, String queueName) {
        this.sqsClient = sqsClient;
        this.queueName = queueName;
    }

    protected <T> void sendMessage(T message) throws JsonProcessingException {

        GetQueueUrlResponse queueUrl = sqsClient.getQueueUrl(GetQueueUrlRequest.builder()
                .queueName(queueName)
                .build());

        var sendMessageRequest = createSendMessageRequest(message, queueUrl);

        SendMessageResponse sendMessageResult = sqsClient.sendMessage(sendMessageRequest);

        log.info("sent message {}\nresult:{}", message, sendMessageResult);
    }

    private <T> SendMessageRequest createSendMessageRequest(T message, GetQueueUrlResponse queueUrl) throws JsonProcessingException {
        var objectMapper = new ObjectMapper();
        String requestJson = objectMapper.writeValueAsString(message);

        return SendMessageRequest.builder()
                .queueUrl(queueUrl.queueUrl())
                .messageBody(requestJson)
                .messageAttributes(java.util.Map.of(
                        AttributesNames.MessageClass, createStringAttributeValue(message.getClass().getName())
                ))
                .build();
    }

    private MessageAttributeValue createStringAttributeValue(String value) {
        return MessageAttributeValue.builder()
                .dataType("String")
                .stringValue(value)
                .build();
    }
}
