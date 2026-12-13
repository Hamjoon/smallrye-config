package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;

import static org.junit.Assert.*;

public class ProfileConfigSourceInterceptor_getValue_1_SBTest {

    @Test
    public void testGetValue() {
        // Arrange: create the interceptor (no active profiles) and a mock context
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Collections.emptyList());

        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue expectedValue = Mockito.mock(ConfigValue.class);
        String propertyName = "my.prop";

        // The interceptor should delegate directly to the context when no profiles are defined
        Mockito.when(context.proceed(propertyName)).thenReturn(expectedValue);

        // Act: invoke the method under test
        ConfigValue actual = interceptor.getValue(context, propertyName);

        // Assert: the value returned is exactly the one supplied by the context
        assertSame("When no profiles are active, the interceptor must return the value from the context",
                expectedValue, actual);
        // Verify that the context was called exactly once with the original property name
        Mockito.verify(context, Mockito.times(1)).proceed(propertyName);
    }
}
