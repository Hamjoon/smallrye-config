package io.smallrye.config;

import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@code iterateNames} method of {@link ProfileConfigSourceInterceptor}.
 */
public class ProfileConfigSourceInterceptor_iterateNames_3_STest {

    @Test
    public void testIterateNames() {
        // Set the active profile to "dev"
        System.setProperty("smallrye.profile", "dev");

        // Mock the interceptor context to return a mixture of generic and profile‑specific names
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        List<String> underlyingNames = Arrays.asList(
                "my.prop",          // generic
                "%dev.my.prop",     // matches active profile
                "%test.my.prop"     // does NOT match active profile
        );
        Mockito.when(context.iterateNames()).thenReturn(underlyingNames.iterator());

        // Create the interceptor under test.
        // The interceptor does not have a no‑arg constructor; we can pass an empty list of
        // additional profiles (the active profile is taken from the system property).
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Collections.emptyList());

        // Invoke the method under test
        Iterator<String> resultIter = interceptor.iterateNames(context);
        List<String> result = new ArrayList<>();
        resultIter.forEachRemaining(result::add);

        // Verify that only the generic name (or the profile‑specific one stripped of its prefix)
        // is present – the interceptor should hide the profile prefix and de‑duplicate.
        assertThat(result, Matchers.contains("my.prop"));
        assertEquals("Only one name should be exposed after profile handling", 1, result.size());

        // Clean up the system property to avoid side effects on other tests
        System.clearProperty("smallrye.profile");
    }
}
