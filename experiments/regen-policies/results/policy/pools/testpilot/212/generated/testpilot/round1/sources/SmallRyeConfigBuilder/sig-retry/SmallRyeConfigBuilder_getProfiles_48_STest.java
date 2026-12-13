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

        // The returned list is mutable – verify that modifications are reflected
        profiles.add("prod");
        assertEquals("After adding a profile, the list size should be three", 3, profiles.size());
        assertEquals("Third profile should be 'prod'", "prod", profiles.get(2));

        // Ensure the builder's internal profile list reflects the change as well
        List<String> builderProfiles = builder.getProfiles();
        assertEquals("Builder's profile list should also have three entries", 3, builderProfiles.size());
        assertEquals("Builder's third profile should be 'prod'", "prod", builderProfiles.get(2));
    }
}
