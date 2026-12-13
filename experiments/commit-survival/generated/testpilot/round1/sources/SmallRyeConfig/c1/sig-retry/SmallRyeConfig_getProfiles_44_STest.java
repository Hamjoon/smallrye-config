package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getProfiles_44_STest {

    @Test
    public void testGetProfiles() {
        // -----------------------------------------------------------------
        // 1. When no profile is configured the list must be empty.
        // -----------------------------------------------------------------
        // Ensure no profile property is set
        System.clearProperty("smallrye.profile");
        System.clearProperty("mp.profile");

        SmallRyeConfig configWithoutProfile = new SmallRyeConfigBuilder()
                .addDefaultSources()          // add the usual sources (optional for this test)
                .build();

        List<String> emptyProfiles = configWithoutProfile.getProfiles();
        assertNotNull("Profiles list must never be null", emptyProfiles);
        assertTrue("Profiles list should be empty when no profile is set", emptyProfiles.isEmpty());

        // -----------------------------------------------------------------
        // 2. When profiles are set via a system property they must be returned
        //    in the order they were specified (comma‑separated).
        // -----------------------------------------------------------------
        // Set the profile property to a comma‑separated list
        System.setProperty("smallrye.profile", "dev,test");

        SmallRyeConfig configWithProfiles = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .build();

        List<String> profiles = configWithProfiles.getProfiles();
        assertNotNull("Profiles list must never be null", profiles);
        assertEquals("There should be exactly two profiles", 2, profiles.size());
        assertEquals("First profile should be 'dev'", "dev", profiles.get(0));
        assertEquals("Second profile should be 'test'", "test", profiles.get(1));

        // Clean up the system property for other tests
        System.clearProperty("smallrye.profile");
    }
}
