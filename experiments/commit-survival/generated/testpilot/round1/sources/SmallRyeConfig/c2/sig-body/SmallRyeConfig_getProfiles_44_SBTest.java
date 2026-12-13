package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import java.util.List;

public class SmallRyeConfig_getProfiles_44_SBTest {

    @Test
    public void testGetProfiles() {
        // Build a SmallRyeConfig with two explicit profiles
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .setProfile("dev")
                .setProfile("test")
                .build();

        // Retrieve the profiles from the config
        List<String> profiles = config.getProfiles();

        // Verify that the profiles list contains the expected values in order
        assertThat("The profiles list should contain the configured profiles in order",
                profiles, contains("dev", "test"));
    }
}
