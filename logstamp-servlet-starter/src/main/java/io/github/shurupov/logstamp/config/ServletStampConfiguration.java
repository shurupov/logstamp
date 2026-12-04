package io.github.shurupov.logstamp.config;

import io.github.shurupov.logstamp.core.StampContext;
import io.github.shurupov.logstamp.extractor.DefaultHttpRequestStampExtractor;
import io.github.shurupov.logstamp.interceptor.receiver.ExtractStampReceiver;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ServletStampConfiguration {

  @Bean
  public ExtractStampReceiver extractStampReceiver(StampContext stampContext) {
    return new ExtractStampReceiver(stampContext);
  }

  @Bean
  public DefaultHttpRequestStampExtractor defaultHttpRequestStampExtractor(
      @Value("${logstamp.http-header-name-prefix:x-stamp-}") String headerNamePrefix) {
    return new DefaultHttpRequestStampExtractor(headerNamePrefix);
  }
}
