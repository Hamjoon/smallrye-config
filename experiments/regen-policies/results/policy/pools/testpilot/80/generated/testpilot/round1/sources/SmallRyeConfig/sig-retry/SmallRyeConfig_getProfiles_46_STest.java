package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Profile;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SmallRyeConfig_getProfiles_46_STest {

    @Test
    public void testGetProfiles() {
        // When no profile is configured, the list should be empty
        SmallRyeConfig configWithoutProfile = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .build();

        List<String> emptyProfiles = configWithoutProfile.getProfiles();
        assertNotNull("Profiles list must not be null", emptyProfiles);
        assertTrue("Profiles list should be empty when no profile is set", emptyProfiles.isEmpty());

        // When a profile is configured, it should appear in the returned list
        String expectedProfile = "my-test-profile";
        SmallRyeConfig configWithProfile = new SmallRyeConfigBuilder()
                .setProfile(Profile.of(expectedProfile))   // <-- fixed
                .addDefaultSources()
                .build();

        List<String> profiles = configWithProfile.getProfiles();
        assertNotNull("Profiles list must not be null", profiles);
        assertThat("Profiles list should contain the configured profile",
                profiles, Matchers.contains(expectedProfile));
    }
}
