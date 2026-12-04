package io.github.shurupov.logstamp.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.core.task.TaskExecutor;

class AsyncConfigTest {

  @Test
  @DisplayName("Logs an error when an async method fails")
  void whenAsyncMethodFails_thenErrorLogged() throws NoSuchMethodException {
    AsyncConfig asyncConfig = new AsyncConfig(mock(TaskExecutor.class));
    Logger logger = (Logger) LoggerFactory.getLogger(AsyncConfig.class);
    ListAppender<ILoggingEvent> listAppender = new ListAppender<>();
    listAppender.start();
    logger.addAppender(listAppender);
    try {
      asyncConfig.getAsyncUncaughtExceptionHandler().handleUncaughtException(
          new IllegalStateException("boom"), String.class.getMethod("toString"), new Object[0]);

      assertThat(listAppender.list).singleElement().satisfies(event -> {
        assertThat(event.getLevel()).isEqualTo(Level.ERROR);
        assertThat(event.getFormattedMessage()).isEqualTo("Failed in async method toString");
        assertThat(event.getThrowableProxy()).isNotNull();
      });
    } finally {
      logger.detachAppender(listAppender);
    }
  }
}
