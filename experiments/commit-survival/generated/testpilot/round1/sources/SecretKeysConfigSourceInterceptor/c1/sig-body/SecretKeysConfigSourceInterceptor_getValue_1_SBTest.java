package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link SecretKeysConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 * <p>
 * The test verifies that when {@code SecretKeys.isLocked()} is {@code false} (the default state),
 * the interceptor simply delegates to {@code ConfigSourceInterceptorContext#proceed(String)} and
 * returns the value produced by the context.
 * </p>
 */
public class SecretKeysConfigSourceInterceptor_getValue_1_SBTest {

    @Test
    public void testGetValue() {
        // Arrange
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor();

        // Mock the ConfigSourceInterceptorContext
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        // Create a dummy ConfigValue to be returned by the mocked context
        ConfigValue expectedValue = Mockito.mock(ConfigValue.class);
        String propertyName = "my.test.property";

        // Configure the mock to return the dummy ConfigValue when proceed is called
        Mockito.when(context.proceed(propertyName)).thenReturn(expectedValue);

        // Act
        ConfigValue actualValue = interceptor.getValue(context, propertyName);

        // Assert
        // Verify that the interceptor delegated to the context
        Mockito.verify(context, Mockito.times(1)).proceed(propertyName);
        // The value returned by the interceptor must be exactly the one supplied by the context
        assertSame("Interceptor should return the value from context.proceed()", expectedValue, actualValue);
    }
}
