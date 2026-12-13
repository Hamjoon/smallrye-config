package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class SmallRyeConfigBuilder_withInterceptors_25_STest {

    @Test
    public void testWithInterceptors() {
        // Mock a ConfigValue that will be returned by the interceptor
        ConfigValue interceptedValue = mock(ConfigValue.class);
        when(interceptedValue.getValue()).thenReturn("intercepted");

        // Mock the interceptor – it always returns the mocked ConfigValue
        ConfigSourceInterceptor interceptor = mock(ConfigSourceInterceptor.class);
        when(interceptor.getValue(any(ConfigSourceInterceptorContext.class), anyString()))
                .thenReturn(interceptedValue);
        when(interceptor.getConfigSources(any(ConfigSourceInterceptorContext.class)))
                .thenReturn(Collections.emptyList());

        // Build a SmallRyeConfig using the interceptor
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withInterceptors(interceptor)
                .addDefaultSources()          // ensure the builder has at least one source
                .build();

        // The value should come from the interceptor, not from any real source
        String result = config.getValue("any.key", String.class);
        assertEquals("intercepted", result);
    }
}
