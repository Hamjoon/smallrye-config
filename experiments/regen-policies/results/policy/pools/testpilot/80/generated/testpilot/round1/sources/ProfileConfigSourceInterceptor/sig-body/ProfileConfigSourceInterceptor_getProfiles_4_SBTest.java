package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;
import org.mockito.Mockito;

public class ProfileConfigSourceInterceptor_getProfiles_4_SBTest {

    @Test
    public void testGetProfiles() {
        // Arrange: create a mock ConfigSource and a list of profiles
        ConfigSource mockConfigSource = Mockito.mock(ConfigSource.class);
        List<String> expectedProfiles = Arrays.asList("dev", "test", "prod");

        // Act: instantiate the interceptor with the mock and the profiles
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(mockConfigSource, expectedProfiles);

        // Assert: getProfiles should return the same list (or an equal list)
        List<String> actualProfiles = interceptor.getProfiles();
        assertNotNull("Profiles list should not be null", actualProfiles);
        assertEquals("Profiles list size should match", expectedProfiles.size(), actualProfiles.size());
        assertEquals("Profiles list content should match", expectedProfiles, actualProfiles);
    }
}
