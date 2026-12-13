package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSources;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigSources#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class SmallRyeConfigSources_getValue_1_STest {

    @Test
    public void testGetValue() {
        // ----- Arrange -------------------------------------------------------
        // Mock the SmallRyeConfig that SmallRyeConfigSources needs.
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);
        // The class under test – package‑private constructor is accessible because the test
        // lives in the same package.
        SmallRyeConfigSources sources = new SmallRyeConfigSources(config);

        // Mock the interceptor context and the ConfigValue it should return.
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue expected = Mockito.mock(ConfigValue.class);
        String propertyName = "my.test.property";

        // When the interceptor proceeds, return the mocked ConfigValue.
        Mockito.when(context.proceed(propertyName)).thenReturn(expected);

        // ----- Act -----------------------------------------------------------
        ConfigValue actual = sources.getValue(context, propertyName);

        // ----- Assert --------------------------------------------------------
        // The method should simply delegate to the interceptor context.
        assertSame("The ConfigValue returned by getValue must be the one supplied by the interceptor context",
                expected, actual);
        // Verify that the interceptor was invoked exactly once with the correct name.
        Mockito.verify(context, Mockito.times(1)).proceed(propertyName);
    }
}
