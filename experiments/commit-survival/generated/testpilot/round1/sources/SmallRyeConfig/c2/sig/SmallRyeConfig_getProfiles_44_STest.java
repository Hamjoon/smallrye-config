package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getProfiles_44_STest {

    @Test
    public void testGetProfiles() {
        // Build a config with two explicit profiles
        SmallRyeConfig configWithProfiles = new SmallRyeConfigBuilder()
                .setProfile("dev")      // first (default) profile
                .addProfile("test")     // additional profile
                .build();

        List<String> profiles = configWithProfiles.getProfiles();

        // Verify that the profiles list is not null and contains the expected values in order
        assertNotNull("Profiles list should not be null", profiles);
        assertEquals("There should be exactly two profiles", 2, profiles.size());
        assertEquals("First profile should be 'dev'", "dev", profiles.get(0));
        assertEquals("Second profile should be 'test'", "test", profiles.get(1));

        // Build a config without setting any profile
        SmallRyeConfig configWithoutProfiles = new SmallRyeConfigBuilder().build();
        List<String> emptyProfiles = configWithoutProfiles.getProfiles();

        // Verify that the returned list is empty (not null)
        assertNotNull("Profiles list should never be null", emptyProfiles);
        assertTrue("Profiles list should be empty when no profile is configured", emptyProfiles.isEmpty());
    }
}
