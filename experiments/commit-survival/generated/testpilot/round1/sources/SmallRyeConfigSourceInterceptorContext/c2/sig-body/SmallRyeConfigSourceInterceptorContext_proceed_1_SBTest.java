package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSourceInterceptor;
import io.smallrye.config.SmallRyeConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SmallRyeConfigSourceInterceptorContext_proceed_1_SBTest {

    @Test
    public void testProceed() {
        // Arrange: create mocks for the interceptor, the next ConfigSource and the expected ConfigValue
        SmallRyeConfigSourceInterceptor interceptor = mock(SmallRyeConfigSourceInterceptor.class);
        ConfigSource next = mock(ConfigSource.class);
        ConfigValue expectedValue = mock(ConfigValue.class);
        String propertyName = "my.property";

        // Define the behaviour of the interceptor mock
        when(interceptor.getValue(next, propertyName)).thenReturn(expectedValue);

        // Create the context under test – the third argument (nextContext) is not used by proceed(String)
        SmallRyeConfigSourceInterceptorContext context =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next, null);

        // Act: invoke the method under test
        ConfigValue actualValue = context.proceed(propertyName);

        // Assert: the returned value is the one supplied by the interceptor and the interceptor was called correctly
        assertSame("The ConfigValue returned by proceed should be the one provided by the interceptor",
                expectedValue, actualValue);
        verify(interceptor, times(1)).getValue(next, propertyName);
        verifyNoMoreInteractions(interceptor);
        verifyNoInteractions(next);
    }
}
