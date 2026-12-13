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
 */
public class SmallRyeConfig_getProfiles_44_SBTest {

    @Test
    public void testGetProfiles() {
        // Build a SmallRyeConfig with two explicit profiles
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                // The builder does not expose a setProfile method in the current version;
                // instead we add the profiles one‑by‑one.
                .addProfile("dev")
                .addProfile("test")
                // Adding default sources ensures the config can be built without
                // needing any external configuration files.
                .addDefaultSources()
                .addDiscoveredSources()
                .build();

        // Retrieve the profiles from the config
        List<String> profiles = config.getProfiles();

        // Verify that the profiles list contains exactly the profiles we set,
        // in the order they were added.
        assertThat("Profiles should contain the configured values in order",
                profiles, Matchers.contains("dev", "test"));

        // The list returned by getProfiles() should be immutable – attempts to
        // modify it must throw an UnsupportedOperationException.
        try {
            profiles.add("extra");
            fail("Expected UnsupportedOperationException when modifying the profiles list");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
