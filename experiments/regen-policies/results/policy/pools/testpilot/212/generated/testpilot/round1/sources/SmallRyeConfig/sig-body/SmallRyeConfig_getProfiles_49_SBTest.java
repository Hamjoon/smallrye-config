package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SmallRyeConfig_getProfiles_49_SBTest {

    @Test
    public void testGetProfiles() {
        // 1. No profile configured – the list should be empty
        SmallRyeConfig configNoProfile = new SmallRyeConfigBuilder()
                .build();
        List<String> noProfiles = configNoProfile.getProfiles();
        assertTrue("Expected no active profiles when none is configured", noProfiles.isEmpty());

        // 2. Explicit profile set – the list should contain exactly that profile
        SmallRyeConfig configWithProfile = new SmallRyeConfigBuilder()
                .setProfile("myprofile")
                .build();
        List<String> profiles = configWithProfile.getProfiles();
        // The spec defines that the active profile list is ordered; we expect a single entry.
        assertThat("Active profiles should contain the configured profile", profiles,
                Matchers.contains("myprofile"));
    }
}
