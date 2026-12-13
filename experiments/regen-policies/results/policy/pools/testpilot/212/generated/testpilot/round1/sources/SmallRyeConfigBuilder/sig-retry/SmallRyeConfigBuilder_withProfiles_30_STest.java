package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import java.util.List;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Collections;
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

        // Assert: the config should expose the same profiles, order is not guaranteed
        List<String> actualProfiles = config.getProfiles();

        // Sort copies of both lists before comparison to make the test order‑independent
        List<String> expectedSorted = new ArrayList<>(expectedProfiles);
        List<String> actualSorted = new ArrayList<>(actualProfiles);
        Collections.sort(expectedSorted);
        Collections.sort(actualSorted);

        assertEquals("The profiles returned by the config should match those supplied to the builder (ignoring order)",
                expectedSorted, actualSorted);

        // Additionally verify that the builder method is fluent (returns the same builder instance)
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.withProfiles(expectedProfiles);
        assertSame("withProfiles should return the same builder instance for fluent usage", builder, returned);
    }
}
