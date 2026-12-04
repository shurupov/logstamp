package io.github.shurupov.logstamp.core;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class StampConverterTest {

  @Test
  @DisplayName("Converts camelCase to kebab-case")
  void camelToKebabCaseConvertsEveryUppercaseWordStart() {
    assertThat(StampConverter.camelToKebabCase("humanGettingId"))
        .isEqualTo("human-getting-id");
  }

  @Test
  @DisplayName("Converts kebab-case to camelCase")
  void kebabToCamelCaseConvertsEveryKebabPart() {
    assertThat(StampConverter.kebabToCamelCase("human-getting-id"))
        .isEqualTo("humanGettingId");
  }

  @Test
  @DisplayName("Keeps a single word unchanged")
  void convertersKeepSingleWordWithoutChanges() {
    assertThat(StampConverter.camelToKebabCase("human")).isEqualTo("human");
    assertThat(StampConverter.kebabToCamelCase("human")).isEqualTo("human");
  }
}
