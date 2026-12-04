package io.github.shurupov.logstamp.interceptor;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import io.github.shurupov.logstamp.KafkaTestApp;
import io.github.shurupov.logstamp.core.StampContext;
import io.github.shurupov.logstamp.interceptor.receiver.KafkaStampReceiver;
import io.github.shurupov.logstamp.interceptor.transmitter.KafkaStampTransmitter;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.Header;
import org.instancio.Instancio;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = KafkaTestApp.class)
class KafkaStampIntegrationTest {

  private static final org.slf4j.Logger log =
      LoggerFactory.getLogger(KafkaStampIntegrationTest.class);

  @Autowired
  private StampContext stampContext;

  @Autowired
  private KafkaStampReceiver<Object, Object> receiver;

  @Autowired
  private KafkaStampTransmitter<Object, Object> transmitter;

  private ListAppender<ILoggingEvent> listAppender;

  @BeforeEach
  void setUp() {
    stampContext.clear();
    MDC.clear();
    listAppender = new ListAppender<>();
    listAppender.start();
    ((Logger) LoggerFactory.getLogger(KafkaStampIntegrationTest.class)).addAppender(listAppender);
  }

  @AfterEach
  void tearDown() {
    ((Logger) LoggerFactory.getLogger(KafkaStampIntegrationTest.class))
        .detachAppender(listAppender);
    stampContext.clear();
    MDC.clear();
  }

  @Test
  @DisplayName("Passes Kafka record headers and initiator to the log MDC")
  void whenRecordReceived_thenHeadersAndInitiatorAreAddedToLogs() {
    String processId = Instancio.create(String.class);
    ConsumerRecord<Object, Object> record =
        new ConsumerRecord<>("topic", 0, 0, null, Instancio.create(String.class));
    record.headers().add("processId", processId.getBytes(UTF_8));
    record.headers().add("_internal", Instancio.create(String.class).getBytes(UTF_8));

    receiver.intercept(record, null);
    log.info("Kafka record intercepted");

    ILoggingEvent logEvent = findLogEvent("Kafka record intercepted");
    assertThat(logEvent.getMDCPropertyMap())
        .containsEntry("processId", processId)
        .containsEntry("initiator", "kafka");
    assertThat(stampContext.get())
        .containsEntry("processId", processId)
        .doesNotContainKey("_internal");

    receiver.afterRecord(record, null);

    assertThat(stampContext.get()).isEmpty();
    assertThat(MDC.get("initiator")).isNull();
  }

  @Test
  @DisplayName("Passes context stamps to Kafka record headers and the log MDC")
  void whenRecordSent_thenContextIsPassedToHeadersAndLogs() {
    String humanId = Instancio.create(String.class);

    stampContext.add("humanId", humanId);
    log.info("Kafka record sent");

    ILoggingEvent logEvent = findLogEvent("Kafka record sent");
    assertThat(logEvent.getMDCPropertyMap()).containsEntry("humanId", humanId);

    ProducerRecord<Object, Object> record =
        new ProducerRecord<>("topic", Instancio.create(String.class));
    transmitter.onSend(record);

    Header header = record.headers().lastHeader("humanId");

    assertThat(header).isNotNull();
    assertThat(new String(header.value(), UTF_8)).isEqualTo(humanId);
  }

  private ILoggingEvent findLogEvent(String message) {
    return listAppender.list.stream()
        .filter(event -> message.equals(event.getFormattedMessage()))
        .findFirst()
        .orElseThrow();
  }
}
