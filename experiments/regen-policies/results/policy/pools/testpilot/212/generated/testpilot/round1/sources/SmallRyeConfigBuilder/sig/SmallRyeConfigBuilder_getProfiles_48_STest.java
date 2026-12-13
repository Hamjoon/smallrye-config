package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getProfiles_48_STest {

    @Test
    public void testGetProfiles() {
        // Create a fresh builder – it should have no profiles by default
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<String> defaultProfiles = builder.getProfiles();
        assertTrue("Default profiles list should be empty", defaultProfiles.isEmpty());

        // Add a couple of profiles using the builder API
        builder.withProfile("dev");
        builder.withProfile("test");

        // Retrieve the profiles and verify order and content
        List<String> profiles = builder.getProfiles();
        assertEquals("There should be exactly two profiles", 2, profiles.size());
        assertEquals("First profile should be 'dev'", "dev", profiles.get(0));
        assertEquals("Second profile should be 'test'", "test", profiles.get(1));

        // The returned list must be immutable – attempts to modify it should fail
        try {
            profiles.add("prod");
            fail("Expected UnsupportedOperationException when modifying the profiles list");
        } catch (UnsupportedOperationException expected) {
            // Expected behaviour
        }
    }
}
