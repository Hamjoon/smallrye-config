package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SmallRyeConfig#getProfiles()}.
 *
 * The original test used {@code SmallRyeConfigBuilder#setProfile(String)} which is no longer
 * part of the public API.  The profile can be supplied via the standard configuration
 * property {@code smallrye.profile} (or {@code mp.profile} as defined by the MicroProfile
 * Config specification).  This test sets the system property before building the
 * configuration and restores the original value afterwards.
 */
public class SmallRyeConfig_getProfiles_49_SBTest {

    @Test
    public void testGetProfiles() {
        // 1. No profile configured – the list should be empty
        SmallRyeConfig configNoProfile = new SmallRyeConfigBuilder()
                .build();
        List<String> noProfiles = configNoProfile.getProfiles();
        assertTrue("Expected no active profiles when none is configured", noProfiles.isEmpty());

        // 2. Explicit profile set – the list should contain exactly that profile
        // Save any existing value so we can restore it after the test
        String original = System.getProperty("smallrye.profile");
        try {
            System.setProperty("smallrye.profile", "myprofile");
            SmallRyeConfig configWithProfile = new SmallRyeConfigBuilder()
                    .build();
            List<String> profiles = configWithProfile.getProfiles();
            // The spec defines that the active profile list is ordered; we expect a single entry.
            assertThat("Active profiles should contain the configured profile", profiles,
                    Matchers.contains("myprofile"));
        } finally {
            // Restore the original system property (or clear it if it was not set)
            if (original != null) {
                System.setProperty("smallrye.profile", original);
            } else {
                System.clearProperty("smallrye.profile");
            }
        }
    }
}
