package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SmallRyeConfigBuilder_withProfiles_27_STest {

    @Test
    public void testWithProfiles() {
        // Arrange: define a list of profiles
        List<String> profiles = Arrays.asList("dev", "test");

        // Act: create a builder, set the profiles and build the config
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.withProfiles(profiles);
        // Verify the builder is returned (fluent API)
        assertSame(builder, returned);

        SmallRyeConfig config = builder.build();

        // Assert: the config should expose the same profiles, order is not guaranteed
        assertThat(config.getProfiles(), Matchers.containsInAnyOrder("dev", "test"));
    }
}
