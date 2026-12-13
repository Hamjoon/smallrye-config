package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Set;

import static org.junit.Assert.*;

public class SecretKeysConfigSourceInterceptor_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        // Arrange
        Set<String> secretKeys = Collections.emptySet(); // interceptor expects a Set<String>
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretKeys);

        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue expected = ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .withConfigSourceName("test-source")
                .withConfigSourceOrdinal(100)
                .build();

        Mockito.when(context.proceed("my.prop")).thenReturn(expected);

        // Act
        ConfigValue actual = interceptor.getValue(context, "my.prop");

        // Assert
        assertNotNull("Returned ConfigValue must not be null", actual);
        assertSame("Interceptor should return the ConfigValue supplied by the context", expected, actual);
        // Verify that the context was consulted exactly once
        Mockito.verify(context, Mockito.times(1)).proceed("my.prop");
    }
}
