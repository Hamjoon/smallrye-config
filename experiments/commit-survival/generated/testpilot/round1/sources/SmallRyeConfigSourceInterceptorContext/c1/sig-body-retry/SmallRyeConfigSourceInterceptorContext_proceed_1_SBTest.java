package io.smallrye.config;

import org.eclipse.microprofile.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import io.smallrye.config.SmallRyeConfigSourceInterceptor;

/**
 * Tests for {@link SmallRyeConfigSourceInterceptorContext#proceed(String)}.
 */
public class SmallRyeConfigSourceInterceptorContext_proceed_1_SBTest {

    @Test
    public void testProceed() {
        // Arrange – create mocks for the interceptor, the next ConfigSource and the expected ConfigValue
        SmallRyeConfigSourceInterceptor interceptor = Mockito.mock(SmallRyeConfigSourceInterceptor.class);
        ConfigSource next = Mockito.mock(ConfigSource.class);
        ConfigValue expectedValue = Mockito.mock(ConfigValue.class);
        String propertyName = "my.test.property";

        // Define the behaviour of the interceptor mock
        Mockito.when(interceptor.getValue(next, propertyName)).thenReturn(expectedValue);

        // Create the context under test – the constructor that takes the interceptor and the next source
        SmallRyeConfigSourceInterceptorContext context =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next);

        // Act – invoke the method under test
        ConfigValue actualValue = context.proceed(propertyName);

        // Assert – the returned value must be the one supplied by the interceptor
        assertSame("The ConfigValue returned by proceed() should be the one from the interceptor",
                expectedValue, actualValue);

        // Verify that the interceptor was called exactly once with the correct arguments
        Mockito.verify(interceptor, Mockito.times(1)).getValue(next, propertyName);
        Mockito.verifyNoMoreInteractions(interceptor);
    }
}
