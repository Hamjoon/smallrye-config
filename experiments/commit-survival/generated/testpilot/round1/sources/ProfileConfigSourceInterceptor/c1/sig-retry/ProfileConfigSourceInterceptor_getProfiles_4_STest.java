package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ProfileConfigSourceInterceptor_getProfiles_4_STest {

    private static final String PROFILE_PROPERTY = "smallrye.config.profile";

    @Test
    public void testGetProfiles() {
        // --- Scenario 1: no profile defined ------------------------------------
        // Ensure the system property is not set
        String original = System.getProperty(PROFILE_PROPERTY);
        if (original != null) {
            System.clearProperty(PROFILE_PROPERTY);
        }

        // The interceptor expects the profile value to be supplied via its constructor.
        // Passing null (or an empty string) makes it read the current system property.
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor((String) null);
        String[] profiles = interceptor.getProfiles();
        assertNotNull("Profiles array must never be null", profiles);
        assertEquals("When no profile is defined the array should be empty", 0, profiles.length);

        // --- Scenario 2: single profile defined --------------------------------
        System.setProperty(PROFILE_PROPERTY, "dev");
        interceptor = new ProfileConfigSourceInterceptor(System.getProperty(PROFILE_PROPERTY));
        profiles = interceptor.getProfiles();
        assertArrayEquals("Single profile should be returned as a one‑element array",
                new String[] { "dev" }, profiles);

        // --- Scenario 3: multiple comma‑separated profiles ----------------------
        System.setProperty(PROFILE_PROPERTY, "dev, test ,prod");
        interceptor = new ProfileConfigSourceInterceptor(System.getProperty(PROFILE_PROPERTY));
        profiles = interceptor.getProfiles();
        // The interceptor is expected to trim whitespace around each token
        assertArrayEquals("Multiple profiles should be split and trimmed",
                new String[] { "dev", "test", "prod" }, profiles);

        // Restore original system property (if any) to avoid side effects
        if (original != null) {
            System.setProperty(PROFILE_PROPERTY, original);
        } else {
            System.clearProperty(PROFILE_PROPERTY);
        }
    }
}
