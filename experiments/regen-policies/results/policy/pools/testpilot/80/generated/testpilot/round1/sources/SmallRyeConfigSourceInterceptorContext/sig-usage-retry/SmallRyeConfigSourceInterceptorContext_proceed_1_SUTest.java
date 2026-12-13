package io.smallrye.config;

import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigSourceInterceptorContext;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class SmallRyeConfigSourceInterceptorContext_proceed_1_SUTest {

    @Test
    public void testProceed() {
        // -----------------------------------------------------------------
        // scenario 1 : a single interceptor is present
        // -----------------------------------------------------------------
        // mock the interceptor that will be in the chain
        ConfigSourceInterceptor interceptor = mock(ConfigSourceInterceptor.class);
        ConfigValue interceptedValue = mock(ConfigValue.class);
        String propName = "my.prop";

        // when the interceptor is asked for a value it returns the mocked ConfigValue
        when(interceptor.getValue(any(SmallRyeConfigSourceInterceptorContext.class), eq(propName)))
                .thenReturn(interceptedValue);

        // mock the underlying SmallRyeConfig (it should never be called in this scenario)
        SmallRyeConfig config = mock(SmallRyeConfig.class);

        // we need a “fallback” interceptor that delegates to the config.
        // In the current SmallRyeConfigSourceInterceptorContext implementation the first
        // constructor argument is a ConfigSourceInterceptor that is used when the interceptor
        // list is exhausted.
        ConfigSourceInterceptor configFallback = mock(ConfigSourceInterceptor.class);
        when(configFallback.getValue(any(SmallRyeConfigSourceInterceptorContext.class), eq(propName)))
                .thenAnswer(invocation -> config.getValue(propName, ConfigValue.class));

        // build the interceptor context with the single interceptor
        List<ConfigSourceInterceptor> interceptors = Collections.singletonList(interceptor);
        SmallRyeConfigSourceInterceptorContext ctxWithInterceptor =
                new SmallRyeConfigSourceInterceptorContext(configFallback, interceptors, 0);

        // invoke the method under test
        ConfigValue result1 = ctxWithInterceptor.proceed(propName);

        // verify that the interceptor was invoked exactly once and that the result is the one it returned
        verify(interceptor, times(1)).getValue(eq(ctxWithInterceptor), eq(propName));
        verifyNoMoreInteractions(interceptor);
        // the fallback should never be called because the chain has an element
        verifyNoInteractions(configFallback);
        verifyNoInteractions(config);
        assertSame("proceed should return the value supplied by the interceptor", interceptedValue, result1);

        // -----------------------------------------------------------------
        // scenario 2 : no interceptors, delegate to the config
        // -----------------------------------------------------------------
        // mock the config to return a different value when asked directly
        ConfigValue configValue = mock(ConfigValue.class);
        when(config.getValue(eq(propName), eq(ConfigValue.class))).thenReturn(configValue);

        // build a context with an empty interceptor list (still needs the fallback)
        SmallRyeConfigSourceInterceptorContext ctxWithoutInterceptor =
                new SmallRyeConfigSourceInterceptorContext(configFallback, Collections.emptyList(), 0);

        // invoke proceed again
        ConfigValue result2 = ctxWithoutInterceptor.proceed(propName);

        // verify that the fallback delegated to the config and the returned value is the one from the config
        verify(configFallback, times(1)).getValue(eq(ctxWithoutInterceptor), eq(propName));
        verify(config, times(1)).getValue(eq(propName), eq(ConfigValue.class));
        assertSame("proceed should delegate to the config when no interceptors are present", configValue, result2);
    }
}
