package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

/**
 * Tests the {@link ProfileConfigSourceInterceptor#getProfiles()} method.
 */
public class ProfileConfigSourceInterceptor_getProfiles_4_SBTest {

    @Test
    public void testGetProfiles() throws Exception {
        // Create an instance using the default constructor (if present)
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor();

        // Prepare the expected profile list
        List<String> expected = Arrays.asList("dev", "test");

        // Use reflection to inject the expected list into the private 'profiles' field
        Field profilesField = ProfileConfigSourceInterceptor.class.getDeclaredField("profiles");
        profilesField.setAccessible(true);
        profilesField.set(interceptor, expected);

        // Invoke the method under test
        List<String> actual = interceptor.getProfiles();

        // Verify that the returned list matches the injected one
        assertEquals("The profiles returned by getProfiles() should match the injected list",
                     expected, actual);
    }
}
