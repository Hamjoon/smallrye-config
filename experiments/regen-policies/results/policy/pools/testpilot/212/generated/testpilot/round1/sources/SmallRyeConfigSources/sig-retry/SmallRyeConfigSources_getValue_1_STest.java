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
 * Tests for {@link SmallRyeConfigSources#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class SmallRyeConfigSources_getValue_1_STest {

    @Test
    public void testGetValue() {
        // Arrange
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue expected = Mockito.mock(ConfigValue.class);
        String propertyName = "my.test.property";

        // The interceptor context is expected to return the mocked ConfigValue for the given name.
        Mockito.when(context.proceed(propertyName)).thenReturn(expected);

        // SmallRyeConfigSources requires a list of ConfigSourceWithPriority and a boolean flag.
        List<ConfigSourceWithPriority> emptySources = Collections.emptyList();
        boolean includeOrdinal = false; // the flag value is not relevant for this test
        SmallRyeConfigSources sources = new SmallRyeConfigSources(emptySources, includeOrdinal);

        // Act
        ConfigValue actual = sources.getValue(context, propertyName);

        // Assert
        assertSame(
                "The ConfigValue returned by SmallRyeConfigSources#getValue should be the one supplied by the context",
                expected,
                actual
        );

        // Verify that the context was consulted exactly once.
        Mockito.verify(context, Mockito.times(1)).proceed(propertyName);
    }
}
