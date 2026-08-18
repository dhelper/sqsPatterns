package common.sqs.helpers.testClasses;

import common.sqs.helpers.SqsMessageSender;
import software.amazon.awssdk.services.sqs.SqsClient;

public class SqsMessageSenderForTests extends SqsMessageSender {
    public SqsMessageSenderForTests(SqsClient sqsClient) {
        super(sqsClient, "queueForTests");
    }
}
