package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;

/**
 * Tests for {@link ProfileConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class ProfileConfigSourceInterceptor_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        // -----------------------------------------------------------------
        // Arrange – create the interceptor and a mocked interceptor context
        // -----------------------------------------------------------------
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor();

        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        // Mock the profile property (smallrye.profile) to be "test"
        ConfigValue profileConfigValue = ConfigValue.builder()
                .withName("smallrye.profile")
                .withValue("test")
                .withConfigSourceName("profile-source")
                .withOrdinal(0)
                .build();
        Mockito.when(context.getValue("smallrye.profile")).thenReturn(profileConfigValue);

        // -----------------------------------------------------------------
        // Scenario 1 – a profile‑specific value exists
        // -----------------------------------------------------------------
        ConfigValue profileSpecific = ConfigValue.builder()
                .withName("%test.my.prop")
                .withValue("profileValue")
                .withConfigSourceName("profile-specific-source")
                .withOrdinal(100)
                .build();

        ConfigValue defaultValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("defaultValue")
                .withConfigSourceName("default-source")
                .withOrdinal(200)
                .build();

        // The interceptor will first try the profile‑specific name, then the plain name
        Mockito.when(context.proceed("%test.my.prop")).thenReturn(profileSpecific);
        Mockito.when(context.proceed("my.prop")).thenReturn(defaultValue);

        ConfigValue result = interceptor.getValue(context, "my.prop");

        // The profile‑specific value should win
        assertNotNull(result);
        assertThat(result.getValue(), is("profileValue"));
        assertThat(result.getName(), is("%test.my.prop"));

        // -----------------------------------------------------------------
        // Scenario 2 – no profile‑specific value, fallback to the default
        // -----------------------------------------------------------------
        // Make the profile‑specific lookup return null
        Mockito.when(context.proceed("%test.my.prop")).thenReturn(null);
        // The default lookup still returns the default value
        Mockito.when(context.proceed("my.prop")).thenReturn(defaultValue);

        ConfigValue fallbackResult = interceptor.getValue(context, "my.prop");

        // The default value should be returned
        assertNotNull(fallbackResult);
        assertThat(fallbackResult.getValue(), is("defaultValue"));
        assertThat(fallbackResult.getName(), is("my.prop"));
    }
}
