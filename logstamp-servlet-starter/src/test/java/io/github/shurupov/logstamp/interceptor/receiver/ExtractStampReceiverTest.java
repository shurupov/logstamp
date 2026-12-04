package io.github.shurupov.logstamp.interceptor.receiver;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import io.github.shurupov.logstamp.core.StampContext;
import io.github.shurupov.logstamp.extractor.DefaultHttpRequestStampExtractor;
import jakarta.servlet.FilterChain;
import java.util.List;
import org.instancio.Instancio;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class ExtractStampReceiverTest {

  private static final org.slf4j.Logger log =
      LoggerFactory.getLogger(ExtractStampReceiverTest.class);

  private StampContext stampContext;
  private ExtractStampReceiver receiver;
  private ListAppender<ILoggingEvent> listAppender;

  @BeforeEach
  void setUp() {
    stampContext = new StampContext(
        "",
        List.of(new DefaultHttpRequestStampExtractor("x-stamp-"))
    );
    receiver = new ExtractStampReceiver(stampContext);
    listAppender = new ListAppender<>();
    listAppender.start();
    ((Logger) LoggerFactory.getLogger(ExtractStampReceiverTest.class)).addAppender(listAppender);
  }

  @AfterEach
  void tearDown() {
    ((Logger) LoggerFactory.getLogger(ExtractStampReceiverTest.class))
        .detachAppender(listAppender);
    stampContext.clear();
  }

  @Test
  @DisplayName("Writes stamps extracted from an HTTP request to the log MDC")
  void whenRequestFiltered_thenExtractedStampsWrittenToLogs() throws Exception {
    String humanId = Instancio.create(String.class);
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addHeader("x-stamp-human-id", humanId);
    FilterChain chain = (servletRequest, servletResponse) -> log.info("HTTP request processed");

    receiver.doFilter(request, new MockHttpServletResponse(), chain);

    ILoggingEvent logEvent = findLogEvent("HTTP request processed");
    assertThat(logEvent.getMDCPropertyMap())
        .containsEntry("humanId", humanId)
        .containsEntry("initiator", "rest");
    assertThat(stampContext.get()).isEmpty();
  }

  private ILoggingEvent findLogEvent(String message) {
    return listAppender.list.stream()
        .filter(event -> message.equals(event.getFormattedMessage()))
        .findFirst()
        .orElseThrow();
  }
}
