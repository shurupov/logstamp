package io.github.shurupov.logstamp.extractor;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.instancio.Instancio;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.util.ContentCachingRequestWrapper;

class DefaultHttpRequestStampExtractorTest {

  @Test
  @DisplayName("Extracts headers with the default stamp prefix")
  void whenHeadersHaveDefaultPrefix_thenTheyAreExtracted() {
    String humanId = Instancio.create(String.class);
    String creationDate = Instancio.create(String.class);
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addHeader("x-stamp-human-id", humanId);
    request.addHeader("x-stamp-creation-date", creationDate);
    request.addHeader("other-header", Instancio.create(String.class));

    Map<String, String> stamps = new DefaultHttpRequestStampExtractor("x-stamp-")
        .typedExtract(new ContentCachingRequestWrapper(request));

    assertThat(stamps)
        .containsEntry("humanId", humanId)
        .containsEntry("creationDate", creationDate)
        .doesNotContainKey("otherHeader");
  }

  @Test
  @DisplayName("Extracts only headers with the custom stamp prefix")
  void whenHeadersHaveCustomPrefix_thenOnlyCustomPrefixIsExtracted() {
    String processId = Instancio.create(String.class);
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addHeader("x-custom-process-id", processId);
    request.addHeader("x-stamp-human-id", Instancio.create(String.class));

    Map<String, String> stamps = new DefaultHttpRequestStampExtractor("x-custom-")
        .typedExtract(new ContentCachingRequestWrapper(request));

    assertThat(stamps)
        .containsEntry("processId", processId)
        .doesNotContainKey("humanId");
  }
}
