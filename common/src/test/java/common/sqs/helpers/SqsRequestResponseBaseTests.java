package common.sqs.helpers;

import com.amazon.sqs.javamessaging.acknowledge.Acknowledger;
import com.amazon.sqs.javamessaging.message.SQSTextMessage;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import common.sqs.contracts.AttributesNames;
import common.sqs.helpers.testClasses.MessageOfTypeA;
import common.sqs.helpers.testClasses.MessageOfTypeB;
import common.sqs.helpers.testClasses.SqsRequestResponseForTests;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.MessageAttributeValue;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

import jakarta.jms.JMSException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class SqsRequestResponseBaseTests {
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private SqsClient fakeAmazonSQS;

    @Mock
    private Acknowledger fakeAcknowledger;

    @InjectMocks
    private SqsRequestResponseForTests target;

    @Captor
    private ArgumentCaptor<SendMessageRequest> sendMessageRequestCaptor;

    @Test
    void handleMessage_receiveRegisteredMessage_sendResponseMessage() throws JsonProcessingException, JMSException {
        var messageA = new MessageOfTypeA(1, 2);
        var messageString = objectMapper.writeValueAsString(messageA);

        Message message = Message.builder()
                .body(messageString)
                .messageAttributes(Map.of(
                        AttributesNames.MessageClass, MessageAttributeValue.builder().dataType("String").stringValue(MessageOfTypeA.class.getName()).build()))
                .attributes(Map.of(software.amazon.awssdk.services.sqs.model.MessageSystemAttributeName.APPROXIMATE_RECEIVE_COUNT, "1"))
                .messageId("msg-1")
                .build();

        target.registerMessage(MessageOfTypeA.class,
                msg -> new MessageOfTypeB(msg.getIntValue1() + " " + msg.getIntValue2()));

        target.onMessage(new SQSTextMessage(fakeAcknowledger, "", message));

        verify(fakeAmazonSQS).sendMessage(sendMessageRequestCaptor.capture());
        final SendMessageRequest request = sendMessageRequestCaptor.getValue();

        assertEquals(MessageOfTypeB.class.getName(),
                request.messageAttributes().get(AttributesNames.MessageClass).stringValue());

        var actual = objectMapper.readValue(request.messageBody(), MessageOfTypeB.class);
        var expected = new MessageOfTypeB("1 2");

        assertEquals(expected, actual);
    }
}
