package io.github.shurupov.logstamp.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.shurupov.logstamp.core.StampContext;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.web.context.request.RequestContextHolder;

class AsyncExecutorConfigTest {

  @AfterEach
  void clearContext() {
    MDC.clear();
    RequestContextHolder.resetRequestAttributes();
  }

  @Test
  @DisplayName("Runs an async task when MDC context is empty")
  void whenMdcIsEmpty_thenTaskRuns() {
    StampContext stampContext = mock(StampContext.class);
    when(stampContext.get()).thenReturn(Map.of());
    AsyncExecutorConfig.MdcTaskDecorator decorator =
        new AsyncExecutorConfig.MdcTaskDecorator(stampContext);
    boolean[] executed = {false};
    MDC.clear();

    decorator.decorate(() -> executed[0] = true).run();

    assertThat(executed[0]).isTrue();
    assertThat(MDC.getCopyOfContextMap()).isNull();
  }
}
