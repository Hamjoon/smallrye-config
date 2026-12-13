package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SmallRyeConfigBuilder_withProfile_29_SBTest {

    @Test
    public void testWithProfile() {
        // Single profile
        SmallRyeConfig configSingle = new SmallRyeConfigBuilder()
                .withProfile("dev")
                .build();

        assertNotNull("Config should not be null", configSingle);
        // The builder stores profiles in the order they are added; SmallRyeConfig exposes them via getProfiles()
        assertThat("Single profile should be present", configSingle.getProfiles(),
                Matchers.contains("dev"));

        // Multiple profiles (comma‑separated)
        SmallRyeConfig configMultiple = new SmallRyeConfigBuilder()
                .withProfile("dev,prod")
                .build();

        assertNotNull("Config should not be null", configMultiple);
        // The order of profiles when supplied as a comma‑separated string is not guaranteed;
        // verify that both expected profiles are present, regardless of order.
        assertThat("Both profiles should be present", configMultiple.getProfiles(),
                Matchers.containsInAnyOrder("dev", "prod"));
    }
}
