package io.github.shurupov.logstamp.core;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import io.github.shurupov.logstamp.TestApp;
import io.github.shurupov.logstamp.aspect.AddStamps;
import io.github.shurupov.logstamp.extractor.StampExtractor;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.instancio.Instancio;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

@SpringBootTest(classes = {TestApp.class, StampContextTest.TestConfig.class})
class StampContextTest {

  @Autowired
  private TestService testService;

  @Autowired
  private StampContext stampContext;

  private ListAppender<ILoggingEvent> listAppender;

  @BeforeEach
  void setUp() {
    stampContext.clear();
    MDC.clear();
    listAppender = new ListAppender<>();
    listAppender.start();
    ((Logger) LoggerFactory.getLogger(TestService.class)).addAppender(listAppender);
  }

  @AfterEach
  void tearDown() {
    ((Logger) LoggerFactory.getLogger(TestService.class)).detachAppender(listAppender);
    stampContext.clear();
    MDC.clear();
  }

  @Test
  @DisplayName("Passes extracted stamps and initiator to the log MDC")
  void whenMethodAnnotated_thenStampsAndInitiatorPassedToLogs() {
    TestEvent event = Instancio.create(TestEvent.class);

    testService.handle(event);

    ILoggingEvent logEvent = findLogEvent("Handling event");
    assertThat(logEvent.getMDCPropertyMap())
        .containsEntry("processId", event.id())
        .containsEntry("initiator", "core-test");
    assertThat(stampContext.get()).isEmpty();
    assertThat(MDC.getCopyOfContextMap() == null || MDC.getCopyOfContextMap().isEmpty()).isTrue();
  }

  @Test
  @DisplayName("Passes only initiator to the log MDC when no extractor supports the event")
  void whenEventIsNotSupported_thenOnlyInitiatorPassedToLogs() {
    testService.handle(Instancio.create(String.class));

    ILoggingEvent logEvent = findLogEvent("Handling event");
    assertThat(logEvent.getMDCPropertyMap())
        .containsEntry("initiator", "core-test")
        .doesNotContainKey("processId");
  }

  @Test
  @DisplayName("Writes added stamps to the log MDC and clears them afterwards")
  void whenStampAdded_thenItIsWrittenToLogsAndCleared() {
    String humanId = Instancio.create(String.class);

    stampContext.add("humanId", humanId);
    testService.logCurrentMdc("Stamp added");

    ILoggingEvent logEvent = findLogEvent("Stamp added");
    assertThat(logEvent.getMDCPropertyMap()).containsEntry("humanId", humanId);
    assertThat(stampContext.get()).containsEntry("humanId", humanId);

    stampContext.clear();

    assertThat(stampContext.get()).isEmpty();
    assertThat(MDC.get("humanId")).isNull();
  }

  private ILoggingEvent findLogEvent(String message) {
    return listAppender.list.stream()
        .filter(event -> message.equals(event.getFormattedMessage()))
        .findFirst()
        .orElseThrow();
  }

  record TestEvent(String id) {

  }

  @Slf4j
  static class TestService {

    @AddStamps(initiator = "core-test")
    public void handle(Object event) {
      log.info("Handling event");
    }

    public void logCurrentMdc(String message) {
      log.info(message);
    }
  }

  @TestConfiguration
  static class TestConfig {

    @Bean
    StampExtractor<TestEvent> testEventStampExtractor() {
      return new StampExtractor<>() {
        @Override
        public boolean canExtract(Object container) {
          return container instanceof TestEvent;
        }

        @Override
        public Map<String, String> typedExtract(TestEvent container) {
          return Map.of("processId", container.id());
        }
      };
    }

    @Bean
    TestService testService() {
      return new TestService();
    }
  }
}
