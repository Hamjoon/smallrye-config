package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import org.mockito.Mockito;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ProfileConfigSourceInterceptor_getValue_1_STest {

    @Test
    public void testGetValue() {
        // Set the active profile to "dev"
        String previous = System.getProperty("smallrye.config.profile");
        System.setProperty("smallrye.config.profile", "dev");

        try {
            // Create the interceptor with the active profile (the constructor expects the profile name)
            ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");

            // Mock the interceptor context
            ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

            // The property we are looking up (without profile prefix)
            String baseName = "my.prop";

            // The profile‑specific name that the interceptor should try first
            String profileName = "%dev." + baseName;

            // Mock a ConfigValue that would be returned for the profile‑specific name
            ConfigValue profileValue = Mockito.mock(ConfigValue.class);
            Mockito.when(profileValue.getName()).thenReturn(profileName);
            Mockito.when(profileValue.getValue()).thenReturn("profileValue");

            // Define the behaviour of the mocked context:
            // - When asked for the profile‑specific name, return the mocked ConfigValue
            // - When asked for the base name, return null (simulating that it is not defined)
            Mockito.when(context.proceed(profileName)).thenReturn(profileValue);
            Mockito.when(context.proceed(baseName)).thenReturn(null);

            // Invoke the method under test
            ConfigValue result = interceptor.getValue(context, baseName);

            // Verify that the interceptor returned the profile‑specific value
            assertThat(result, is(sameInstance(profileValue)));

            // Verify that the context was asked for the profile‑specific name first
            Mockito.verify(context).proceed(profileName);
            // And that it fell back to the base name only after the profile lookup failed
            // (in this test the base lookup returns null, but the interceptor should still call it)
            Mockito.verify(context).proceed(baseName);
        } finally {
            // Restore the original system property to avoid side effects on other tests
            if (previous != null) {
                System.setProperty("smallrye.config.profile", previous);
            } else {
                System.clearProperty("smallrye.config.profile");
            }
        }
    }
}
