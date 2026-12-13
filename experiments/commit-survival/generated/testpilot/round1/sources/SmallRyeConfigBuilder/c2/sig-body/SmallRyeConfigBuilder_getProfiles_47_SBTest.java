package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getProfiles_47_SBTest {

    @Test
    public void testGetProfiles() {
        // Create a new builder and add two profiles
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withProfile("dev")
                .withProfile("test");

        // Retrieve the profiles list
        List<String> profiles = builder.getProfiles();

        // Verify that the list contains exactly the two profiles in the order they were added
        assertNotNull("Profiles list should not be null", profiles);
        assertEquals("There should be exactly two profiles", 2, profiles.size());
        assertEquals("First profile should be 'dev'", "dev", profiles.get(0));
        assertEquals("Second profile should be 'test'", "test", profiles.get(1));
    }
}
