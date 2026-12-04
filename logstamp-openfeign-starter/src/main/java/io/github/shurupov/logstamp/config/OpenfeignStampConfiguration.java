package io.github.shurupov.logstamp.config;

import io.github.shurupov.logstamp.core.StampContext;
import io.github.shurupov.logstamp.interceptor.transmitter.LogstampOpenfeignTransmitter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenfeignStampConfiguration {

  @Bean
  public LogstampOpenfeignTransmitter logstampOpenfeignTransmitter(
      @Value("${logstamp.http-header-name-prefix:x-stamp-}") String headerNamePrefix,
      StampContext stampContext) {
    return new LogstampOpenfeignTransmitter(headerNamePrefix, stampContext);
  }
}
