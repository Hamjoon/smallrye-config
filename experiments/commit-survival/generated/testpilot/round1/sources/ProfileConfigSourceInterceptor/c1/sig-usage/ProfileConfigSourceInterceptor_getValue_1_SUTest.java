package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ProfileConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class ProfileConfigSourceInterceptor_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        // -----------------------------------------------------------------
        // Scenario 1 – a profile‑specific property exists and should be used
        // -----------------------------------------------------------------
        // Mock the interceptor context
        ConfigSourceInterceptorContext ctxWithProfile = Mockito.mock(ConfigSourceInterceptorContext.class);

        // Mock the ConfigValue that holds the active profile name (e.g. "dev")
        ConfigValue profileName = Mockito.mock(ConfigValue.class);
        Mockito.when(profileName.getValue()).thenReturn("dev");
        // The interceptor looks for both "smallrye.config.profile" and "mp.profile"
        Mockito.when(ctxWithProfile.getValue("smallrye.config.profile")).thenReturn(profileName);
        Mockito.when(ctxWithProfile.getValue("mp.profile")).thenReturn(null);

        // Mock the profile‑specific property value: %dev.my.prop
        ConfigValue devSpecific = Mockito.mock(ConfigValue.class);
        Mockito.when(devSpecific.getValue()).thenReturn("devValue");
        Mockito.when(ctxWithProfile.getValue("%dev.my.prop")).thenReturn(devSpecific);

        // Mock the regular (non‑profile) property value: my.prop
        ConfigValue base = Mockito.mock(ConfigValue.class);
        Mockito.when(base.getValue()).thenReturn("baseValue");
        Mockito.when(ctxWithProfile.getValue("my.prop")).thenReturn(base);

        // Create the interceptor under test
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor();

        // Invoke the method under test
        ConfigValue result = interceptor.getValue(ctxWithProfile, "my.prop");

        // Verify that the profile‑specific value is returned
        assertNotNull("Result must not be null", result);
        assertEquals("devValue", result.getValue());

        // -----------------------------------------------------------------
        // Scenario 2 – no profile‑specific property, fallback to the base value
        // -----------------------------------------------------------------
        ConfigSourceInterceptorContext ctxWithoutProfileSpecific = Mockito.mock(ConfigSourceInterceptorContext.class);

        // Same active profile as before
        Mockito.when(ctxWithoutProfileSpecific.getValue("smallrye.config.profile")).thenReturn(profileName);
        Mockito.when(ctxWithoutProfileSpecific.getValue("mp.profile")).thenReturn(null);

        // No profile‑specific entry this time
        Mockito.when(ctxWithoutProfileSpecific.getValue("%dev.my.prop")).thenReturn(null);

        // Base property is still present
        Mockito.when(ctxWithoutProfileSpecific.getValue("my.prop")).thenReturn(base);

        // Call again with the new context
        ConfigValue fallbackResult = interceptor.getValue(ctxWithoutProfileSpecific, "my.prop");

        // Verify that the base value is returned
        assertNotNull("Fallback result must not be null", fallbackResult);
        assertEquals("baseValue", fallbackResult.getValue());
    }
}
