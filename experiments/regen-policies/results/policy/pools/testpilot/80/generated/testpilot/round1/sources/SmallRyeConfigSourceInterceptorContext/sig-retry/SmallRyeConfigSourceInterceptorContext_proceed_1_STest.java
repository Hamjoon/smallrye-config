package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;   // <-- fixed import
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link SmallRyeConfigSourceInterceptorContext#proceed(String)}.
 */
public class SmallRyeConfigSourceInterceptorContext_proceed_1_STest {

    @Test
    public void testProceed() {
        // Arrange ------------------------------------------------------------
        // Mock ConfigValue that the interceptor will return
        ConfigValue expectedValue = Mockito.mock(ConfigValue.class);
        Mockito.when(expectedValue.getName()).thenReturn("my.prop");
        Mockito.when(expectedValue.getValue()).thenReturn("myValue");

        // Mock a ConfigSourceInterceptor that simply returns the mocked ConfigValue
        ConfigSourceInterceptor interceptor = Mockito.mock(ConfigSourceInterceptor.class);
        Mockito.when(interceptor.getValue(Mockito.eq("my.prop"), Mockito.any()))
               .thenReturn(expectedValue);

        // The interceptor list contains the single mock interceptor
        List<ConfigSourceInterceptor> interceptors = Collections.singletonList(interceptor);

        // Mock ConfigSource – it will not be consulted because the interceptor short‑circuits
        ConfigSource configSource = Mockito.mock(ConfigSource.class);

        // Create the context starting at index 0 (first interceptor)
        SmallRyeConfigSourceInterceptorContext context =
                new SmallRyeConfigSourceInterceptorContext(interceptors, configSource, 0);

        // Act ----------------------------------------------------------------
        ConfigValue actual = context.proceed("my.prop");

        // Assert -------------------------------------------------------------
        // The value returned by proceed must be the one supplied by the interceptor
        assertThat(actual, is(sameInstance(expectedValue)));

        // Verify that the interceptor was invoked exactly once with the correct arguments
        Mockito.verify(interceptor, Mockito.times(1))
               .getValue(Mockito.eq("my.prop"), Mockito.same(context));
    }
}
