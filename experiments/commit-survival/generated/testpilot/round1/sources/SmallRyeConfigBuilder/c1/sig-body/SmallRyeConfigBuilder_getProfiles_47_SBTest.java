package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

public class SmallRyeConfigBuilder_getProfiles_47_SBTest {

    @Test
    public void testGetProfiles() {
        // Default builder – no profiles configured
        SmallRyeConfigBuilder emptyBuilder = new SmallRyeConfigBuilder();
        assertTrue("Profiles list should be empty by default", emptyBuilder.getProfiles().isEmpty());

        // Single profile via setProfile
        SmallRyeConfigBuilder singleProfileBuilder = new SmallRyeConfigBuilder();
        singleProfileBuilder.setProfile("dev");
        assertThat("Profiles list should contain the single configured profile",
                singleProfileBuilder.getProfiles(),
                Matchers.contains("dev"));

        // Multiple profiles via setProfiles
        SmallRyeConfigBuilder multiProfileBuilder = new SmallRyeConfigBuilder();
        multiProfileBuilder.setProfiles(Arrays.asList("dev", "test"));
        assertThat("Profiles list should contain the configured profiles in order",
                multiProfileBuilder.getProfiles(),
                Matchers.contains("dev", "test"));
    }
}
