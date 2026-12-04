package io.github.shurupov.logstamp.camunda.delegate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import io.github.shurupov.logstamp.core.StampContext;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.impl.delegate.DelegateInvocation;
import org.instancio.Instancio;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

class LogstampDelegateInterceptorTest {

  private static final org.slf4j.Logger log =
      LoggerFactory.getLogger(LogstampDelegateInterceptorTest.class);

  private StampContext stampContext;
  private LogstampDelegateInterceptor interceptor;
  private DelegateInvocation invocation;
  private DelegateExecution execution;
  private ListAppender<ILoggingEvent> listAppender;

  @BeforeEach
  void setUp() {
    stampContext = new StampContext("", List.of());
    interceptor = new LogstampDelegateInterceptor(stampContext);
    invocation = mock(DelegateInvocation.class);
    execution = mock(DelegateExecution.class);
    when(invocation.getContextExecution()).thenReturn(execution);
    listAppender = new ListAppender<>();
    listAppender.start();
    ((Logger) LoggerFactory.getLogger(LogstampDelegateInterceptorTest.class))
        .addAppender(listAppender);
  }

  @AfterEach
  void tearDown() {
    ((Logger) LoggerFactory.getLogger(LogstampDelegateInterceptorTest.class))
        .detachAppender(listAppender);
    stampContext.clear();
    MDC.clear();
  }

  @Test
  @DisplayName("Passes Camunda process stamps and initiator to the log MDC")
  void whenExecutionHasStamps_thenStampsAndInitiatorAreWrittenToLogs() throws Exception {
    String processId = Instancio.create(String.class);
    String activityName = Instancio.create(String.class);
    Map<String, String> stamps = new HashMap<>(Map.of("processId", processId));
    when(execution.hasVariable("LOG_STAMPS")).thenReturn(true);
    when(execution.getVariable("LOG_STAMPS")).thenReturn(stamps);
    when(execution.getCurrentActivityName()).thenReturn(activityName);
    doAnswer(invocationOnMock -> {
      log.info("Camunda delegate invoked");
      return null;
    }).when(invocation).proceed();

    interceptor.handleInvocation(invocation);

    ILoggingEvent logEvent = findLogEvent("Camunda delegate invoked");
    assertThat(logEvent.getMDCPropertyMap())
        .containsEntry("processId", processId)
        .containsEntry("initiator", "camunda task " + activityName);
    verify(execution).setVariable(eq("LOG_STAMPS"), anyMap());
    assertThat(stampContext.get()).isEmpty();
    assertThat(MDC.get("initiator")).isNull();
  }

  @Test
  @DisplayName("Writes initiator to the log MDC and clears context when invocation fails")
  void whenInvocationFails_thenContextIsStillStoredAndCleared() throws Exception {
    String activityName = Instancio.create(String.class);
    when(execution.hasVariable("LOG_STAMPS")).thenReturn(false);
    when(execution.getCurrentActivityName()).thenReturn(activityName);
    doAnswer(invocationOnMock -> {
      log.info("Camunda delegate failed");
      throw new IllegalStateException("boom");
    }).when(invocation).proceed();

    assertThatThrownBy(() -> interceptor.handleInvocation(invocation))
        .isInstanceOf(IllegalStateException.class);

    ILoggingEvent logEvent = findLogEvent("Camunda delegate failed");
    assertThat(logEvent.getMDCPropertyMap())
        .containsEntry("initiator", "camunda task " + activityName);
    verify(execution).setVariable(eq("LOG_STAMPS"), anyMap());
    assertThat(stampContext.get()).isEmpty();
  }

  private ILoggingEvent findLogEvent(String message) {
    return listAppender.list.stream()
        .filter(event -> message.equals(event.getFormattedMessage()))
        .findFirst()
        .orElseThrow();
  }
}
