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
        SmallRyeConfig configWithoutProfile = new SmallRyeConfigBuilder()
                .addDefaultSources()          // add the usual sources (optional for this test)
                .build();

        List<String> emptyProfiles = configWithoutProfile.getProfiles();
        assertNotNull("Profiles list must never be null", emptyProfiles);
        assertTrue("Profiles list should be empty when no profile is set", emptyProfiles.isEmpty());

        // -----------------------------------------------------------------
        // 2. When profiles are set via the builder they must be returned
        //    in the order they were added.
        // -----------------------------------------------------------------
        SmallRyeConfig configWithProfiles = new SmallRyeConfigBuilder()
                .setProfile("dev")
                .setProfile("test")
                .addDefaultSources()
                .build();

        List<String> profiles = configWithProfiles.getProfiles();
        assertNotNull("Profiles list must never be null", profiles);
        assertEquals("There should be exactly two profiles", 2, profiles.size());
        assertEquals("First profile should be 'dev'", "dev", profiles.get(0));
        assertEquals("Second profile should be 'test'", "test", profiles.get(1));
    }
}
