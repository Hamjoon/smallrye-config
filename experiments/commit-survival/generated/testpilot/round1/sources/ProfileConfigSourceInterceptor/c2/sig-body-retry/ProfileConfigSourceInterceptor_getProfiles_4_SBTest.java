package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;

public class ProfileConfigSourceInterceptor_getProfiles_4_SBTest {

    @Test
    public void testGetProfiles() {
        // Prepare a test list of profiles
        List<String> expectedList = Arrays.asList("dev", "test", "prod");
        String[] expectedArray = expectedList.toArray(new String[0]);

        // Create the interceptor instance using the constructor that accepts a List<String>
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(expectedList);

        // Invoke the method under test
        String[] actualProfiles = interceptor.getProfiles();

        // Verify that the returned array matches the expected one
        assertArrayEquals(
                "The profiles returned by getProfiles() should match the profiles supplied to the constructor",
                expectedArray,
                actualProfiles);
    }
}
