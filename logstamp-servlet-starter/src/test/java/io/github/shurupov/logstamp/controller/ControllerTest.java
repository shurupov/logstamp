package io.github.shurupov.logstamp.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import io.github.shurupov.logstamp.app.TestApp;
import io.github.shurupov.logstamp.app.controller.TestAppController;
import java.nio.charset.StandardCharsets;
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
public class ControllerTest {

  @Autowired
  private MockMvc mockMvc;

  private ListAppender<ILoggingEvent> listAppender;

  @BeforeEach
  void attachAppender() {
    Logger logger = (Logger) LoggerFactory.getLogger(TestAppController.class);
    listAppender = new ListAppender<>();
    listAppender.start();
    logger.addAppender(listAppender);
  }

  @AfterEach
  void detachAppender() {
    Logger logger = (Logger) LoggerFactory.getLogger(TestAppController.class);
    logger.detachAppender(listAppender);
  }

  @Test
  @DisplayName("Loads the application context")
  void contextLoads() {
  }

  @Test
  @DisplayName("Passes an HTTP header stamp to the controller log MDC")
  void whenGetHuman_thenStampPassed() throws Exception {
    Long humanId = Instancio.create(Long.class);
    String stampValue = Instancio.create(Long.class).toString();

    mockMvc.perform(get("/humans/{humanId}", humanId)
            .header("x-stamp-human-getting-id", stampValue)
        )
        .andExpect(status().isOk());

    ILoggingEvent targetEvent = listAppender.list.stream()
        .filter(e -> ("Getting human humanId: " + humanId).equals(e.getFormattedMessage()))
        .findFirst()
        .orElseThrow();
    assertThat(targetEvent.getMDCPropertyMap())
        .containsEntry("humanGettingId", stampValue);
  }

  @Test
  @DisplayName("Passes an HTTP header stamp to the multipart upload log MDC")
  void whenUploadHuman_thenStampPassed() throws Exception {
    String content = Instancio.create(String.class);
    String stampValue = Instancio.create(Long.class).toString();

    mockMvc.perform(multipart("/humans")
            .file("file", content.getBytes(StandardCharsets.UTF_8))
            .header("x-stamp-human-creation-id", stampValue)
        )
        .andExpect(status().isOk());

    ILoggingEvent targetEvent = listAppender.list.stream()
        .filter(e -> ("uploaded file: " + content).equals(e.getFormattedMessage()))
        .findFirst()
        .orElseThrow();
    assertThat(targetEvent.getMDCPropertyMap())
        .containsEntry("humanCreationId", stampValue);
  }
}
