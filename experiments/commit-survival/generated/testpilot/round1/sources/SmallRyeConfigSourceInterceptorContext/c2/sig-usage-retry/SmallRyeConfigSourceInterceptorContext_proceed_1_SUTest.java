package io.smallrye.config;

import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;   // <-- corrected import
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.sameInstance;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

/**
 * Tests the {@link SmallRyeConfigSourceInterceptorContext#proceed(String)} method.
 */
public class SmallRyeConfigSourceInterceptorContext_proceed_1_SUTest {

    @Test
    public void testProceed() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the ConfigValue that the ConfigSource will return
        ConfigValue expectedValue = Mockito.mock(ConfigValue.class);

        // Mock a ConfigSource that returns the expected ConfigValue for a given key
        ConfigSource configSource = Mockito.mock(ConfigSource.class);
        Mockito.when(configSource.getValue("myKey")).thenReturn(expectedValue);

        // Mock an interceptor that simply delegates to the next context (i.e. calls proceed)
        ConfigSourceInterceptor interceptor = Mockito.mock(ConfigSourceInterceptor.class);
        Mockito.when(interceptor.getValue(Mockito.any(ConfigSourceInterceptorContext.class), Mockito.eq("myKey")))
                .thenAnswer(invocation -> {
                    ConfigSourceInterceptorContext next = invocation.getArgument(0);
                    return next.proceed("myKey");
                });

        // Build the interceptor chain (single interceptor for this test)
        List<ConfigSourceInterceptor> interceptors = Collections.singletonList(interceptor);

        // Create the SmallRyeConfigSourceInterceptorContext.
        // The public constructor takes the interceptor list and the underlying ConfigSource.
        SmallRyeConfigSourceInterceptorContext context =
                new SmallRyeConfigSourceInterceptorContext(interceptors, configSource);

        // ----- Act -----------------------------------------------------------
        ConfigValue actual = context.proceed("myKey");

        // ----- Assert --------------------------------------------------------
        // The value returned by proceed should be exactly the one supplied by the ConfigSource
        assertThat(actual, is(sameInstance(expectedValue)));

        // Verify that the interceptor was invoked exactly once
        Mockito.verify(interceptor, Mockito.times(1))
                .getValue(Mockito.any(ConfigSourceInterceptorContext.class), Mockito.eq("myKey"));

        // Verify that the ConfigSource was consulted exactly once (after the interceptor delegated)
        Mockito.verify(configSource, Mockito.times(1)).getValue("myKey");
    }
}
