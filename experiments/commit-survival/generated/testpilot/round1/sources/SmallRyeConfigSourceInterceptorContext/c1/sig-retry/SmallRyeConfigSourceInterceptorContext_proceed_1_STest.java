package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceInterceptor;               // fixed import
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SmallRyeConfigSourceInterceptorContext_proceed_1_STest {

    @Test
    public void testProceed() {
        // Mock the ConfigValue that the interceptor will return
        ConfigValue interceptorValue = mock(ConfigValue.class);

        // Mock a ConfigSourceInterceptor that simply returns the mocked ConfigValue
        ConfigSourceInterceptor interceptor = mock(ConfigSourceInterceptor.class);
        when(interceptor.getValue(any(SmallRyeConfigSourceInterceptorContext.class), eq("my.prop")))
                .thenReturn(interceptorValue);

        // Mock the underlying SmallRyeConfig – it should NOT be consulted because the interceptor short‑circuits
        SmallRyeConfig config = mock(SmallRyeConfig.class);

        // Build the interceptor list (single interceptor) and create the context
        List<ConfigSourceInterceptor> interceptors = Collections.singletonList(interceptor);
        SmallRyeConfigSourceInterceptorContext context =
                new SmallRyeConfigSourceInterceptorContext(config, interceptors, 0);

        // Invoke the method under test
        ConfigValue result = context.proceed("my.prop");

        // Verify that the interceptor was called and its result is returned
        assertSame("The value returned by proceed should be the one supplied by the interceptor",
                interceptorValue, result);
        verify(interceptor, times(1)).getValue(context, "my.prop");

        // Ensure the underlying config was never consulted
        verifyNoInteractions(config);
    }
}
