package io.github.shurupov.logstamp.interceptor.transmitter;

import static io.github.shurupov.logstamp.core.StampConverter.camelToKebabCase;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import io.github.shurupov.logstamp.core.StampContext;
import java.util.Map;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class LogstampOpenfeignTransmitter implements RequestInterceptor {

  private final String headerNamePrefix;
  private final StampContext stampContext;

  @Override
  public void apply(RequestTemplate template) {
    for (Map.Entry<String, String> contextEntry : stampContext.get().entrySet()) {
      template.header(
          headerNamePrefix + camelToKebabCase(contextEntry.getKey()),
          contextEntry.getValue()
      );
    }
  }
}
