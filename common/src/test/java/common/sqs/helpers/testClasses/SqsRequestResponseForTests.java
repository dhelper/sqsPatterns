package common.sqs.helpers.testClasses;

import common.sqs.helpers.SqsRequestResponseBase;
import software.amazon.awssdk.services.sqs.SqsClient;

public class SqsRequestResponseForTests extends SqsRequestResponseBase {
    public SqsRequestResponseForTests(SqsClient sqsClient) {
        super(sqsClient, "queueForTests");
    }
}
