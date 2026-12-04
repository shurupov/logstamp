package io.github.shurupov.logstamp.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import io.github.shurupov.logstamp.interceptor.transmitter.KafkaStampTransmitter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;

class KafkaProducerIdContextPostProcessorTest {

  @Test
  @DisplayName("Sets the stamp transmitter on an initialized KafkaTemplate")
  void whenKafkaTemplateInitialized_thenTransmitterIsSet() {
    KafkaStampTransmitter<Object, Object> transmitter = mock(KafkaStampTransmitter.class);
    KafkaProducerIdContextPostProcessor processor =
        new KafkaProducerIdContextPostProcessor(transmitter);
    KafkaTemplate<Object, Object> template = mock(KafkaTemplate.class);

    Object result = processor.postProcessAfterInitialization(template, "kafkaTemplate");

    assertThat(result).isSameAs(template);
    verify(template).setProducerInterceptor(transmitter);
  }

  @Test
  @DisplayName("Leaves other beans unchanged")
  void whenOtherBeanInitialized_thenItIsNotChanged() {
    KafkaStampTransmitter<Object, Object> transmitter = mock(KafkaStampTransmitter.class);
    KafkaProducerIdContextPostProcessor processor =
        new KafkaProducerIdContextPostProcessor(transmitter);
    Object bean = new Object();

    Object result = processor.postProcessAfterInitialization(bean, "otherBean");

    assertThat(result).isSameAs(bean);
    verifyNoInteractions(transmitter);
  }
}
