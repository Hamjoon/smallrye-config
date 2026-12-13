package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withProfiles_30_STest {

    @Test
    public void testWithProfiles() {
        // Arrange: define a list of profiles
        List<String> expectedProfiles = Arrays.asList("dev", "test");

        // Act: create a builder, set the profiles and build the config
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withProfiles(expectedProfiles)
                .build();

        // Assert: the resulting config must expose the same profiles (order‑independent)
        List<String> expectedSorted = new ArrayList<>(expectedProfiles);
        List<String> actualSorted = new ArrayList<>(config.getProfiles());
        Collections.sort(expectedSorted);
        Collections.sort(actualSorted);

        assertEquals("The config should contain the profiles supplied to the builder (order independent)",
                expectedSorted, actualSorted);
    }
}
