package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import java.util.List;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withProfiles_30_STest {

    @Test
    public void testWithProfiles() {
        // Arrange: define a list of profiles
        List<String> expectedProfiles = Arrays.asList("dev", "test", "prod");

        // Act: create a builder, set the profiles and build the config
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withProfiles(expectedProfiles)
                .build();

        // Assert: the config should expose the same profiles in the same order
        List<String> actualProfiles = config.getProfiles();
        assertEquals("The profiles returned by the config should match those supplied to the builder",
                expectedProfiles, actualProfiles);

        // Additionally verify that the builder method is fluent (returns the same builder instance)
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.withProfiles(expectedProfiles);
        assertSame("withProfiles should return the same builder instance for fluent usage", builder, returned);
    }
}
