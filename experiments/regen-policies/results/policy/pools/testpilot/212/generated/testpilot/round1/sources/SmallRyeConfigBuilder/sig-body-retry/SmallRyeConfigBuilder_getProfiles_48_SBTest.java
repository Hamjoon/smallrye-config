package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SmallRyeConfigBuilder_getProfiles_48_SBTest {

    @Test
    public void testGetProfiles() {
        // Create a fresh builder – it should have no profiles initially.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<String> initialProfiles = builder.getProfiles();
        assertTrue("Profiles list should be empty for a new builder", initialProfiles.isEmpty());

        // Add a profile using the public API.
        builder.withProfile("dev");

        // The builder should now expose the added profile.
        List<String> profiles = builder.getProfiles();
        assertThat("Profiles list should contain the configured profile", profiles,
                Matchers.contains("dev"));

        // The returned list must be immutable – attempts to modify it should fail.
        try {
            profiles.add("prod");
            fail("Expected UnsupportedOperationException when modifying the profiles list");
        } catch (UnsupportedOperationException expected) {
            // Expected behaviour.
        }
    }
}
