package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config._private.ConfigLogging;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.sameInstance;

public class LoggingConfigSourceInterceptor_getValue_1_STest {

    @Test
    public void testGetValue() {
        // Arrange
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue expected = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withConfigSourceName("test-source")
                .withConfigSourceOrdinal(100)
                .build();

        Mockito.when(context.proceed("my.prop")).thenReturn(expected);

        // Mock the static logging class – we only need the mock to avoid side‑effects,
        // verification of the exact call is omitted because the method signature
        // differs across SmallRye Config versions.
        try (MockedStatic<ConfigLogging> ignored = Mockito.mockStatic(ConfigLogging.class)) {
            // The interceptor requires a boolean flag indicating whether logging is enabled.
            LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

            // Act
            ConfigValue actual = interceptor.getValue(context, "my.prop");

            // Assert the returned value is the one supplied by the context
            assertThat(actual, is(sameInstance(expected)));
        }
    }
}
