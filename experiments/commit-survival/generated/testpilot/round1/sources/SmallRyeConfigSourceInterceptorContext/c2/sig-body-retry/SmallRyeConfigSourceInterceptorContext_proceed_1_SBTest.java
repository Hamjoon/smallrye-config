package io.smallrye.config;

import org.eclipse.microprofile.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptor;
import org.junit.Test;

import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.*;

public class SmallRyeConfigSourceInterceptorContext_proceed_1_SBTest {

    @Test
    public void testProceed() {
        // Arrange: create mocks for the interceptor, the next ConfigSource and the expected ConfigValue
        ConfigSourceInterceptor interceptor = mock(ConfigSourceInterceptor.class);
        ConfigSource next = mock(ConfigSource.class);
        ConfigValue expectedValue = mock(ConfigValue.class);
        String propertyName = "my.property";

        // Define the behaviour of the interceptor mock.
        // The interceptor's getValue method receives the ConfigSource, the property name,
        // and the current SmallRyeConfigSourceInterceptorContext (which implements
        // ConfigSourceInterceptorContext). We simply return the expected ConfigValue.
        when(interceptor.getValue(eq(next), eq(propertyName), any()))
                .thenReturn(expectedValue);

        // Create the context under test – the third argument (nextContext) is not used by proceed(String)
        SmallRyeConfigSourceInterceptorContext context =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next, null);

        // Act: invoke the method under test
        ConfigValue actualValue = context.proceed(propertyName);

        // Assert: the returned value is the one supplied by the interceptor and the interceptor was called correctly
        assertSame("The ConfigValue returned by proceed should be the one provided by the interceptor",
                expectedValue, actualValue);
        verify(interceptor, times(1)).getValue(eq(next), eq(propertyName), same(context));
        verifyNoMoreInteractions(interceptor);
        verifyNoInteractions(next);
    }
}
