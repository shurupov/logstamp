package io.github.shurupov.logstamp.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import io.github.shurupov.logstamp.app.TestApp;
import io.github.shurupov.logstamp.app.service.TestAsyncService;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import org.instancio.Instancio;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@AutoConfigureMockMvc
@SpringBootTest(classes = TestApp.class)
public class AsyncStampPropagationTest {

  @Autowired
  private MockMvc mockMvc;

  private ListAppender<ILoggingEvent> listAppender;

  @BeforeEach
  void attachAppender() {
    Logger logger = (Logger) LoggerFactory.getLogger(TestAsyncService.class);
    listAppender = new ListAppender<>();
    listAppender.start();
    logger.addAppender(listAppender);
  }

  @AfterEach
  void detachAppender() {
    Logger logger = (Logger) LoggerFactory.getLogger(TestAsyncService.class);
    logger.detachAppender(listAppender);
  }

  @Test
  @DisplayName("Passes HTTP header stamps to logs in an async thread")
  void whenGetHumanAsync_thenStampPassedToLogInAnotherThread() throws Exception {
    Long humanId = Instancio.create(Long.class);
    String stampValue = Instancio.create(Long.class).toString();

    mockMvc.perform(get("/humans/{humanId}/async", humanId)
        .header("x-stamp-human-getting-id", stampValue));

    ILoggingEvent targetEvent = awaitLogEvent(humanId);

    assertThat(targetEvent.getThreadName()).startsWith("Async-");
    assertThat(targetEvent.getMDCPropertyMap())
        .containsEntry("humanGettingId", stampValue)
        .containsEntry("initiator", "rest");
  }

  private ILoggingEvent awaitLogEvent(Long humanId) throws InterruptedException {
    long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
    while (System.nanoTime() < deadline) {
      Optional<ILoggingEvent> event = listAppender.list.stream()
          .filter(e -> ("Getting human asynchronously humanId: " + humanId)
              .equals(e.getFormattedMessage()))
          .findFirst();
      if (event.isPresent()) {
        return event.get();
      }
      Thread.sleep(10);
    }
    throw new AssertionError("Async log event not found");
  }
}
