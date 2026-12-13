package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class ProfileConfigSourceInterceptor_getProfiles_4_STest {

    @Test
    public void testGetProfiles() {
        // Set a system property that the interceptor should pick up as the active profiles
        System.setProperty("smallrye.profile", "dev,prod");
        try {
            // Create the interceptor – it reads the system property during construction.
            // The constructor expects the name of the system property that holds the profiles.
            ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("smallrye.profile");

            // Retrieve the profiles
            List<String> profiles = interceptor.getProfiles();

            // Basic sanity checks
            assertNotNull("Profiles list must not be null", profiles);
            assertEquals("There should be exactly two profiles", 2, profiles.size());
            assertEquals("First profile should be 'dev'", "dev", profiles.get(0));
            assertEquals("Second profile should be 'prod'", "prod", profiles.get(1));

            // The returned list should be immutable – attempting to modify it must fail
            try {
                profiles.add("extra");
                fail("The profiles list should be unmodifiable");
            } catch (UnsupportedOperationException expected) {
                // expected behaviour
            }
        } finally {
            // Clean up the system property so it does not affect other tests
            System.clearProperty("smallrye.profile");
        }
    }
}
