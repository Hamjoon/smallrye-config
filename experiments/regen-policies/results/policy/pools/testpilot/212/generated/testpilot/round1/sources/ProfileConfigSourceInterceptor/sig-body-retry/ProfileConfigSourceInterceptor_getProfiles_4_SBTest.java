package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;

/**
 * Tests the {@link ProfileConfigSourceInterceptor#getProfiles()} method.
 */
public class ProfileConfigSourceInterceptor_getProfiles_4_SBTest {

    @Test
    public void testGetProfiles() {
        // Prepare the expected profile list
        List<String> expected = Arrays.asList("dev", "test");

        // Use the constructor that accepts a List<String>
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(expected);

        // Invoke the method under test
        List<String> actual = interceptor.getProfiles();

        // Verify that the returned list matches the one supplied to the constructor
        assertEquals("The profiles returned by getProfiles() should match the supplied list",
                     expected, actual);
    }
}
