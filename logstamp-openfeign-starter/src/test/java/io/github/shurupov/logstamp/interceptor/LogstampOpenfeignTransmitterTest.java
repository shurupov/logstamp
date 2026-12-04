package io.github.shurupov.logstamp.interceptor;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import feign.RequestTemplate;
import io.github.shurupov.logstamp.OpenfeignTestApp;
import io.github.shurupov.logstamp.core.StampContext;
import io.github.shurupov.logstamp.interceptor.transmitter.LogstampOpenfeignTransmitter;
import java.util.List;
import org.instancio.Instancio;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = OpenfeignTestApp.class)
class LogstampOpenfeignTransmitterTest {

  private static final org.slf4j.Logger log =
      LoggerFactory.getLogger(LogstampOpenfeignTransmitterTest.class);

  @Autowired
  private LogstampOpenfeignTransmitter transmitter;

  @Autowired
  private StampContext stampContext;

  private ListAppender<ILoggingEvent> listAppender;

  @BeforeEach
  void setUp() {
    listAppender = new ListAppender<>();
    listAppender.start();
    ((Logger) LoggerFactory.getLogger(LogstampOpenfeignTransmitterTest.class))
        .addAppender(listAppender);
  }

  @AfterEach
  void tearDown() {
    ((Logger) LoggerFactory.getLogger(LogstampOpenfeignTransmitterTest.class))
        .detachAppender(listAppender);
    stampContext.clear();
  }

  @Test
  @DisplayName("Passes context stamps to OpenFeign headers and the log MDC")
  void whenContextHasStamps_thenTheyArePassedAsPrefixedKebabCaseHeaders() {
    String humanGettingId = Instancio.create(String.class);

    stampContext.add("humanGettingId", humanGettingId);
    log.info("OpenFeign request prepared");

    ILoggingEvent logEvent = findLogEvent("OpenFeign request prepared");
    assertThat(logEvent.getMDCPropertyMap()).containsEntry("humanGettingId", humanGettingId);

    RequestTemplate template = new RequestTemplate();
    transmitter.apply(template);

    assertThat(template.headers())
        .containsEntry("x-stamp-human-getting-id", List.of(humanGettingId));
  }

  @Test
  @DisplayName("Applies a custom prefix to OpenFeign headers and the log MDC")
  void whenCustomPrefixUsed_thenCustomHeaderNameIsApplied() {
    String humanId = Instancio.create(String.class);
    LogstampOpenfeignTransmitter customTransmitter =
        new LogstampOpenfeignTransmitter("x-custom-", stampContext);

    stampContext.add("humanId", humanId);
    log.info("OpenFeign custom request prepared");

    ILoggingEvent logEvent = findLogEvent("OpenFeign custom request prepared");
    assertThat(logEvent.getMDCPropertyMap()).containsEntry("humanId", humanId);

    RequestTemplate template = new RequestTemplate();
    customTransmitter.apply(template);

    assertThat(template.headers())
        .containsEntry("x-custom-human-id", List.of(humanId));
  }

  private ILoggingEvent findLogEvent(String message) {
    return listAppender.list.stream()
        .filter(event -> message.equals(event.getFormattedMessage()))
        .findFirst()
        .orElseThrow();
  }
}
