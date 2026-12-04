package io.github.shurupov.logstamp.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import io.github.shurupov.logstamp.camunda.delegate.LogstampDelegateInterceptor;
import io.github.shurupov.logstamp.camunda.plugin.LogstampInterceptorPlugin;
import io.github.shurupov.logstamp.core.StampContext;
import java.util.List;
import org.camunda.bpm.engine.impl.cfg.ProcessEngineConfigurationImpl;
import org.camunda.bpm.engine.impl.interceptor.DelegateInterceptor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class CamundaPluginConfigTest {

  @Test
  @DisplayName("Creates a Camunda process engine plugin with the stamp context")
  void whenConfigCreatesBean_thenPluginHasStampContext() {
    StampContext stampContext = new StampContext("", List.of());

    Object plugin = new CamundaPluginConfig().startProcessInterceptorPlugin(stampContext);

    assertThat(plugin).isInstanceOf(LogstampInterceptorPlugin.class);
  }

  @Test
  @DisplayName("Registers the Logstamp delegate interceptor during plugin initialization")
  void whenPluginPreInit_thenDelegateInterceptorIsRegistered() {
    StampContext stampContext = new StampContext("", List.of());
    LogstampInterceptorPlugin plugin = new LogstampInterceptorPlugin(stampContext);
    ProcessEngineConfigurationImpl config = mock(ProcessEngineConfigurationImpl.class);

    plugin.preInit(config);

    ArgumentCaptor<DelegateInterceptor> captor =
        ArgumentCaptor.forClass(DelegateInterceptor.class);
    verify(config).setDelegateInterceptor(captor.capture());
    assertThat(captor.getValue()).isInstanceOf(LogstampDelegateInterceptor.class);
  }
}
