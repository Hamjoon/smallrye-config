package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.util.Collections;

/**
 * Tests for {@link ProfileConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class ProfileConfigSourceInterceptor_getValue_1_STest {

    @Test
    public void testGetValue() {
        // Arrange ------------------------------------------------------------
        // Mock the interceptor context
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        // Mock the ConfigValue that represents the active profile (e.g. "dev")
        ConfigValue profileValue = Mockito.mock(ConfigValue.class);
        Mockito.when(profileValue.getValue()).thenReturn("dev");
        // The interceptor will ask for the profile using the well‑known key
        Mockito.when(context.proceed("smallrye.config.profile")).thenReturn(profileValue);

        // The property we are interested in
        String propertyName = "my.prop";

        // The profile‑specific key that the interceptor should try first
        String profileSpecificKey = "%dev." + propertyName;

        // Mock the ConfigValue that should be returned for the profile‑specific key
        ConfigValue expectedValue = Mockito.mock(ConfigValue.class);
        Mockito.when(expectedValue.getValue()).thenReturn("profile‑specific‑value");

        // Define the behaviour of the context for the two possible look‑ups
        Mockito.when(context.proceed(profileSpecificKey)).thenReturn(expectedValue);
        // The generic key should not be consulted because the profile‑specific one is present,
        // but we define it anyway to make the mock complete.
        Mockito.when(context.proceed(propertyName)).thenReturn(null);

        // Create the interceptor under test.
        // ProfileConfigSourceInterceptor does not have a no‑arg constructor;
        // we can safely pass an empty list of profiles because the interceptor
        // obtains the active profile from the context (as mocked above).
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Collections.emptyList());

        // Act ----------------------------------------------------------------
        ConfigValue actual = interceptor.getValue(context, propertyName);

        // Assert -------------------------------------------------------------
        // The interceptor must have returned the profile‑specific value
        assertThat(actual, is(sameInstance(expectedValue)));
        // Verify that the interceptor asked for the profile first
        Mockito.verify(context).proceed("smallrye.config.profile");
        // Verify that it tried the profile‑specific key
        Mockito.verify(context).proceed(profileSpecificKey);
        // Verify that it never fell back to the generic key
        Mockito.verify(context, Mockito.never()).proceed(propertyName);
    }
}
