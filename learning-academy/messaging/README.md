# Messaging and Integration Track

## Implemented learning anchor
- [Kafka outbox publisher and inbox consumer integration](lesson-01-kafka-outbox-inbox-integration.md)

## Planned curriculum
The [messaging curriculum index](../curriculum/messaging-and-communication/README.md) includes Kafka, RabbitMQ, JMS, SQS/SNS, gRPC, SOAP, webhooks, schema compatibility, retries and delivery semantics. Only the Kafka/outbox/inbox slice is implemented in the current application. RabbitMQ, JMS, SQS/SNS, gRPC and SOAP are learning topics, not deployed integrations.

## Traceability and status
- [149-row skills-matrix crosswalk](../SKILLS_MATRIX_CROSSWALK.csv)
- [Canonical lesson registry](../LESSON_REGISTRY.md)
- [Authoritative references and version baseline](../REFERENCES_AND_VERSION_BASELINE.md)
- [Application implementation evidence map](../IMPLEMENTATION_EVIDENCE_MAP.md)

The test broker is pinned to `apache/kafka-native:3.8.0`; Spring Kafka/client dependency versions are BOM-managed. Do not infer broker/client compatibility outside the tested combination.
