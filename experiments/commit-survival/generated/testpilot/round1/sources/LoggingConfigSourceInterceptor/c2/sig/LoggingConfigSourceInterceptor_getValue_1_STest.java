package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config._private.ConfigLogging;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class LoggingConfigSourceInterceptor_getValue_1_STest {

    @Test
    public void testGetValue() {
        // Arrange
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue expected = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withConfigSourceName("test-source")
                .withOrdinal(100)
                .build();

        Mockito.when(context.proceed("my.prop")).thenReturn(expected);

        // Mock the static logging method
        try (MockedStatic<ConfigLogging> mockedLogging = Mockito.mockStatic(ConfigLogging.class)) {
            LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor();

            // Act
            ConfigValue actual = interceptor.getValue(context, "my.prop");

            // Assert the returned value is the one supplied by the context
            assertThat(actual, is(sameInstance(expected)));

            // Verify that the logging side‑effect was invoked exactly once with the correct arguments
            mockedLogging.verify(() -> ConfigLogging.logValue("my.prop", expected));
        }
    }
}
