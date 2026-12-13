package io.smallrye.config;

import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Collections;

/**
 * Tests for {@link ProfileConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class ProfileConfigSourceInterceptor_getValue_1_SBTest {

    @Test
    public void testGetValue() {
        // -------------------------------------------------
        // Arrange – an interceptor with no active profiles
        // -------------------------------------------------
        // The interceptor requires a list of active profiles; we pass an empty list.
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Collections.emptyList());

        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        // Use a mock ConfigValue – we only need to verify that the same instance is returned.
        ConfigValue expected = Mockito.mock(ConfigValue.class);

        // The context should return the expected ConfigValue for the given name
        Mockito.when(context.proceed("my.prop")).thenReturn(expected);
        // For a different name the context returns null (simulating a missing property)
        Mockito.when(context.proceed("missing.prop")).thenReturn(null);

        // -------------------------------------------------
        // Act – call the method under test
        // -------------------------------------------------
        ConfigValue resultPresent = interceptor.getValue(context, "my.prop");
        ConfigValue resultMissing = interceptor.getValue(context, "missing.prop");

        // -------------------------------------------------
        // Assert – verify the behaviour
        // -------------------------------------------------
        // When a value is present the interceptor should simply forward it
        assertSame(
                "The interceptor should return the original ConfigValue when no profiles are active",
                expected,
                resultPresent);

        // When the underlying context returns null the interceptor must also return null
        assertNull(
                "The interceptor should return null when the underlying context returns null",
                resultMissing);
    }
}
