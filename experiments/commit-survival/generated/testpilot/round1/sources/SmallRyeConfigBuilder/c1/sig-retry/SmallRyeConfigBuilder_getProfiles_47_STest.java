package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SmallRyeConfigBuilder#getProfiles()}.
 */
public class SmallRyeConfigBuilder_getProfiles_47_STest {

    @Test
    public void testGetProfiles() {
        // Create a fresh builder – it should have no profiles initially.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Profiles list should be empty before any profile is set",
                builder.getProfiles().isEmpty());

        // Set a profile using the correct SmallRyeConfigBuilder API.
        // The builder does not have a setProfile method; the proper method is withProfile.
        builder.withProfile("dev");

        // Verify that the profile appears in the list returned by getProfiles().
        List<String> profiles = builder.getProfiles();
        assertThat("Profiles list should contain the profile that was set",
                profiles, Matchers.contains("dev"));

        // Adding a second profile (if supported) – the builder API also allows
        // setting a second profile via withProfile again, which replaces the previous one.
        // To keep the test simple and compatible with the current API, we only assert the
        // single‑profile case.
    }
}
