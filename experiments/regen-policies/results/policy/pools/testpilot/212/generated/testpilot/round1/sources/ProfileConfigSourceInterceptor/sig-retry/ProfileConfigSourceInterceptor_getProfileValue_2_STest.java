package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ProfileConfigSourceInterceptor#getProfileValue(ConfigSourceInterceptorContext, String)}.
 */
public class ProfileConfigSourceInterceptor_getProfileValue_2_STest {

    @Test
    public void testGetProfileValue() {
        // Set the profile that the interceptor will use
        String profile = "dev";
        System.setProperty("smallrye.config.profile", profile);
        try {
            // Create the interceptor with the explicit profile (the constructor expects a profile argument)
            ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(profile);

            // Mock the interceptor context
            ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

            // The normalized property name we are looking up
            String normalizedName = "my.prop";

            // The name that includes the profile suffix
            String profileSpecificName = normalizedName + "%" + profile;

            // Prepare a ConfigValue that should be returned for the profile‑specific name
            ConfigValue expected = ConfigValue.builder()
                    .withName(profileSpecificName)
                    .withValue("profileValue")
                    .build();

            // Stub the context: first call with the profile‑specific name returns the expected value,
            // any other call returns null
            Mockito.when(context.proceed(profileSpecificName)).thenReturn(expected);
            Mockito.when(context.proceed(normalizedName)).thenReturn(null);

            // Invoke the method under test
            ConfigValue result = interceptor.getProfileValue(context, normalizedName);

            // Verify that the result is the profile‑specific ConfigValue
            assertThat(result, is(sameInstance(expected)));

            // Verify that the interceptor asked the context for the profile‑specific name first
            Mockito.verify(context).proceed(profileSpecificName);
            // And that it fell back to the plain name (which we stubbed to return null)
            Mockito.verify(context).proceed(normalizedName);
        } finally {
            // Clean up the system property to avoid side‑effects on other tests
            System.clearProperty("smallrye.config.profile");
        }
    }
}
