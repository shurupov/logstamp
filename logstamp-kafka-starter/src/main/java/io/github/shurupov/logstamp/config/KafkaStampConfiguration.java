package io.github.shurupov.logstamp.config;

import io.github.shurupov.logstamp.core.StampContext;
import io.github.shurupov.logstamp.extractor.KafkaConsumerStampExtractor;
import io.github.shurupov.logstamp.interceptor.receiver.KafkaStampReceiver;
import io.github.shurupov.logstamp.interceptor.transmitter.KafkaStampTransmitter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaStampConfiguration {

  @Bean
  public KafkaConsumerStampExtractor kafkaConsumerStampExtractor() {
    return new KafkaConsumerStampExtractor();
  }

  @Bean
  public KafkaStampReceiver<Object, Object> kafkaStampReceiver(StampContext stampContext) {
    return new KafkaStampReceiver<>(stampContext);
  }

  @Bean
  public KafkaStampTransmitter<Object, Object> kafkaStampTransmitter(StampContext stampContext) {
    return new KafkaStampTransmitter<>(stampContext);
  }

  @Bean
  public KafkaProducerIdContextPostProcessor kafkaProducerIdContextPostProcessor(
      KafkaStampTransmitter<Object, Object> kafkaStampTransmitter) {
    return new KafkaProducerIdContextPostProcessor(kafkaStampTransmitter);
  }
}
