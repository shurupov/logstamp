package io.github.shurupov.logstamp.config;

import io.github.shurupov.logstamp.core.StampContext;
import io.github.shurupov.logstamp.extractor.StampExtractor;
import io.github.shurupov.logstamp.interceptor.receiver.AddStampsAnnotationAspectReceiver;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StampConfiguration {

  @Bean
  public StampContext stampContext(
      @Value("${logstamp.log-field-prefix:}") String stampLogFieldPrefix,
      List<StampExtractor<?>> stampExtractors) {
    return new StampContext(stampLogFieldPrefix, stampExtractors);
  }

  @Bean
  public AddStampsAnnotationAspectReceiver addStampsAnnotationAspectReceiver(
      StampContext stampContext) {
    return new AddStampsAnnotationAspectReceiver(stampContext);
  }
}
