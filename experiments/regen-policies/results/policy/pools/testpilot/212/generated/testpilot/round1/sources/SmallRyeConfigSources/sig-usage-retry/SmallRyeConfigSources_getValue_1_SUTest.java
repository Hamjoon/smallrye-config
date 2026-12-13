package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSources;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceWithPriority;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

/**
 * Tests the {@code SmallRyeConfigSources#getValue(ConfigSourceInterceptorContext, String)} method.
 * The test verifies that the method simply delegates to the provided {@link ConfigSourceInterceptorContext}
 * and returns the {@link ConfigValue} supplied by that context.
 */
public class SmallRyeConfigSources_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        // Arrange: mock the interceptor context and the ConfigValue it should return
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue expectedValue = Mockito.mock(ConfigValue.class);
        String propertyName = "my.test.property";

        // In the current SmallRye Config API the delegation is done via `proceed`.
        Mockito.when(context.proceed(propertyName)).thenReturn(expectedValue);

        // The class under test – SmallRyeConfigSources – requires a list of sources and a flag.
        List<ConfigSourceWithPriority> emptySources = Collections.emptyList();
        SmallRyeConfigSources sut = new SmallRyeConfigSources(emptySources, false);

        // Act: invoke the method under test
        ConfigValue actualValue = sut.getValue(context, propertyName);

        // Assert: the returned ConfigValue is exactly the one supplied by the context
        assertSame(
                "The ConfigValue returned by SmallRyeConfigSources#getValue should be the one from the context",
                expectedValue,
                actualValue
        );

        // Verify that the context was consulted exactly once with the correct property name
        Mockito.verify(context, Mockito.times(1)).proceed(propertyName);
        Mockito.verifyNoMoreInteractions(context);
    }
}
