package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withProfile_29_STest {

    @Test
    public void testWithProfile() {
        // Arrange: create a builder and define a profile
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        String expectedProfile = "test-profile";

        // Act: set the profile and build the configuration
        builder.withProfile(expectedProfile);
        SmallRyeConfig config = builder.build();

        // Assert: the resulting config must expose the same profile via the "profile" config key
        String actualProfile = config.getValue("profile", String.class);
        assertEquals("The profile set via withProfile should be reflected in the built config",
                     expectedProfile, actualProfile);
    }
}
