package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests {@link ProfileConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class ProfileConfigSourceInterceptor_getValue_1_STest {

    @Test
    public void testGetValue() {
        // Preserve any existing profile setting and activate a known profile for the test
        String originalProfile = System.getProperty("smallrye.profile");
        System.setProperty("smallrye.profile", "dev");

        try {
            // Mock the interceptor context
            ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

            // The ConfigValue we expect to be returned from the underlying source
            ConfigValue expected = new ConfigValue("my.prop", "value", "source", 100);

            // When the underlying context is asked for the plain property name, return the expected value
            Mockito.when(context.proceed("my.prop")).thenReturn(expected);
            // For any other name, return null (simulating a missing property)
            Mockito.when(context.proceed(Mockito.anyString())).thenAnswer(invocation -> {
                String arg = invocation.getArgument(0);
                return "my.prop".equals(arg) ? expected : null;
            });

            // The interceptor under test
            ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor();

            // 1. Non‑profile‑specific name – should be delegated unchanged
            ConfigValue resultPlain = interceptor.getValue(context, "my.prop");
            assertSame("Plain property should be delegated unchanged", expected, resultPlain);

            // 2. Profile‑specific name that matches the active profile – the interceptor should strip the profile
            ConfigValue resultProfile = interceptor.getValue(context, "my.prop%dev");
            assertSame("Profile‑specific property matching active profile should resolve to the same value",
                    expected, resultProfile);

            // Verify that the underlying context was asked for the stripped name exactly twice
            Mockito.verify(context, Mockito.times(2)).proceed("my.prop");
        } finally {
            // Restore the original profile property (or clear it if it was not set)
            if (originalProfile != null) {
                System.setProperty("smallrye.profile", originalProfile);
            } else {
                System.clearProperty("smallrye.profile");
            }
        }
    }
}
