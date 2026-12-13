package io.smallrye.config;

import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;

import static org.junit.Assert.*;

public class ProfileConfigSourceInterceptor_getValue_1_SBTest {

    @Test
    public void testGetValue() {
        // Arrange – a mock context that returns a predefined ConfigValue for the given name
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue expected = ConfigValue.builder()
                .withName("my.prop")
                .withValue("original")
                .withConfigSourceName("originalSource")
                .withConfigSourceOrdinal(200)   // corrected method name
                .build();
        Mockito.when(context.proceed("my.prop")).thenReturn(expected);

        // The interceptor is created with no active profiles, therefore it should delegate directly
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Collections.emptyList());

        // Act – invoke the method under test
        ConfigValue result = interceptor.getValue(context, "my.prop");

        // Assert – the result must be the same ConfigValue returned by the mock context
        assertSame("The interceptor should return the value supplied by the context when no profiles are active",
                expected, result);
        // Verify that the context was asked exactly once for the original property name
        Mockito.verify(context, Mockito.times(1)).proceed("my.prop");
    }
}
