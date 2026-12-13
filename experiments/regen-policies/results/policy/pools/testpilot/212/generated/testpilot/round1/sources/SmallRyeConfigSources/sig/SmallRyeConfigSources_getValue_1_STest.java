package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSources;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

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
        Mockito.when(context.getValue(propertyName)).thenReturn(expected);

        // SmallRyeConfigSources has a public no‑arg constructor (the default behaviour is sufficient for this test).
        SmallRyeConfigSources sources = new SmallRyeConfigSources();

        // Act
        ConfigValue actual = sources.getValue(context, propertyName);

        // Assert
        assertSame("The ConfigValue returned by SmallRyeConfigSources#getValue should be the one supplied by the context",
                expected, actual);
        // Verify that the context was consulted exactly once.
        Mockito.verify(context, Mockito.times(1)).getValue(propertyName);
    }
}
