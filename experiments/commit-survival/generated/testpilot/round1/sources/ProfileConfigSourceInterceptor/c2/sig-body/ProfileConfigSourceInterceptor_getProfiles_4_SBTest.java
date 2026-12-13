package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class ProfileConfigSourceInterceptor_getProfiles_4_SBTest {

    @Test
    public void testGetProfiles() throws Exception {
        // Create the interceptor instance using the default constructor
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor();

        // Prepare a test array of profiles
        String[] expectedProfiles = new String[] { "dev", "test", "prod" };

        // Use reflection to inject the test array into the private 'profiles' field
        Field profilesField = ProfileConfigSourceInterceptor.class.getDeclaredField("profiles");
        profilesField.setAccessible(true);
        profilesField.set(interceptor, expectedProfiles);

        // Invoke the method under test
        String[] actualProfiles = interceptor.getProfiles();

        // Verify that the returned array matches the injected one
        assertArrayEquals("The profiles returned by getProfiles() should match the injected array",
                expectedProfiles, actualProfiles);
    }
}
