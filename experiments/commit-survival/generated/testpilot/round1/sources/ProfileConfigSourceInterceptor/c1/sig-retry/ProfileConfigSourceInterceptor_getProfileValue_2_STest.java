package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;

/**
 * Tests for {@link ProfileConfigSourceInterceptor#getProfileValue(ConfigSourceInterceptorContext, String)}.
 */
public class ProfileConfigSourceInterceptor_getProfileValue_2_STest {

    @Test
    public void testGetProfileValue() {
        // Preserve any existing profile setting
        String originalProfile = System.getProperty("smallrye.config.profile");
        System.setProperty("smallrye.config.profile", "test");

        try {
            // Mock the interceptor context and the values it may return
            ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
            ConfigValue profileValue = Mockito.mock(ConfigValue.class);
            ConfigValue baseValue = Mockito.mock(ConfigValue.class);

            // -----------------------------------------------------------------
            // Scenario 1: a profile‑specific value exists – it should be returned
            // -----------------------------------------------------------------
            Mockito.when(context.proceed("%test.my.prop")).thenReturn(profileValue);
            // The base value is irrelevant in this scenario but we define it anyway
            Mockito.when(context.proceed("my.prop")).thenReturn(baseValue);

            // The interceptor expects the active profile name (or a list of profiles) in its constructor.
            // Here we pass the profile that we set via the system property.
            ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("test");

            ConfigValue result = interceptor.getProfileValue(context, "my.prop");
            assertSame("When a profile‑specific value is present it must be returned", profileValue, result);
            Mockito.verify(context).proceed("%test.my.prop");

            // -----------------------------------------------------------------
            // Scenario 2: no profile‑specific value – fallback to the base value
            // -----------------------------------------------------------------
            Mockito.reset(context);
            Mockito.when(context.proceed("%test.my.prop")).thenReturn(null);
            Mockito.when(context.proceed("my.prop")).thenReturn(baseValue);

            ConfigValue fallbackResult = interceptor.getProfileValue(context, "my.prop");
            assertSame("When no profile‑specific value exists the base value must be returned",
                    baseValue, fallbackResult);
            Mockito.verify(context).proceed("%test.my.prop");
            Mockito.verify(context).proceed("my.prop");
        } finally {
            // Restore the original profile property (or clear it)
            if (originalProfile != null) {
                System.setProperty("smallrye.config.profile", originalProfile);
            } else {
                System.clearProperty("smallrye.config.profile");
            }
        }
    }
}
