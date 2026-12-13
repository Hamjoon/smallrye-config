package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ProfileConfigSourceInterceptor_getProfiles_4_STest {

    @Test
    public void testGetProfiles() {
        // Ensure no profile is defined initially
        System.clearProperty("smallrye.config.profile");

        // The interceptor expects a profile string (or a list) in its constructor.
        // Passing null (or an empty string) mimics the "no profile set" situation.
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor((String) null);
        String[] profiles = interceptor.getProfiles();

        assertNotNull("Profiles array should never be null", profiles);
        assertEquals("When no profile is set, the array should be empty", 0, profiles.length);

        // Define a profile list using the system property
        System.setProperty("smallrye.config.profile", "dev, test ,prod");

        // Re‑create the interceptor so it picks up the new system property value.
        // We pass the system‑property value directly to the constructor.
        interceptor = new ProfileConfigSourceInterceptor(System.getProperty("smallrye.config.profile"));
        profiles = interceptor.getProfiles();

        // Expected result after trimming and splitting on commas
        String[] expected = new String[] { "dev", "test", "prod" };
        assertArrayEquals("Profiles should be split on commas and trimmed", expected, profiles);

        // Clean up the system property for other tests
        System.clearProperty("smallrye.config.profile");
    }
}
