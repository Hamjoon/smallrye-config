package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withProfiles_30_SBTest {

    @Test
    public void testWithProfiles() {
        // Arrange: create a builder and a list of profiles
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<String> expectedProfiles = Arrays.asList("dev", "test");

        // Act: invoke withProfiles and capture the returned builder
        SmallRyeConfigBuilder returnedBuilder = builder.withProfiles(expectedProfiles);
        SmallRyeConfig config = builder.build();

        // Assert: the method returns the same builder instance (fluent API)
        assertSame("withProfiles should return the same builder instance", builder, returnedBuilder);

        // Assert: the built config contains the supplied profiles (order‑independent)
        List<String> actualProfiles = new ArrayList<>(config.getProfiles());
        List<String> expectedCopy = new ArrayList<>(expectedProfiles);
        Collections.sort(actualProfiles);
        Collections.sort(expectedCopy);
        assertEquals("Config should contain the profiles supplied via withProfiles (order independent)",
                expectedCopy, actualProfiles);
    }
}
