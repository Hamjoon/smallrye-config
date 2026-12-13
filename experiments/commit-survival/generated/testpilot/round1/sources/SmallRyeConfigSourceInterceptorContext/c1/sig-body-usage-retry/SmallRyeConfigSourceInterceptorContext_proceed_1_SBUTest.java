package io.smallrye.config;

import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests the {@link SmallRyeConfigSourceInterceptorContext#proceed(String)} method.
 */
public class SmallRyeConfigSourceInterceptorContext_proceed_1_SBUTest {

    @Test
    public void testProceed() {
        // Arrange: create mocks for the interceptor, the next context, the config and the ConfigValue to be returned
        ConfigSourceInterceptor interceptor = Mockito.mock(ConfigSourceInterceptor.class);
        ConfigSourceInterceptorContext nextContext = Mockito.mock(ConfigSourceInterceptorContext.class);
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);
        ConfigValue expectedValue = Mockito.mock(ConfigValue.class);
        String propertyName = "my.property";

        // The interceptor should be called with the next context and the property name,
        // and it should return the expected ConfigValue.
        Mockito.when(interceptor.getValue(Mockito.eq(nextContext), Mockito.eq(propertyName)))
               .thenReturn(expectedValue);

        // Create the SmallRyeConfigSourceInterceptorContext under test.
        // The constructor is package‑private, but this test lives in the same package.
        SmallRyeConfigSourceInterceptorContext context =
                new SmallRyeConfigSourceInterceptorContext(interceptor, nextContext, config);

        // Act: invoke the method under test
        ConfigValue actualValue = context.proceed(propertyName);

        // Assert: the value returned is exactly the one supplied by the interceptor
        assertThat(actualValue, is(sameInstance(expectedValue)));

        // Verify that the interceptor was invoked exactly once with the correct arguments
        Mockito.verify(interceptor, Mockito.times(1))
               .getValue(Mockito.eq(nextContext), Mockito.eq(propertyName));
        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(interceptor, nextContext);
    }
}
