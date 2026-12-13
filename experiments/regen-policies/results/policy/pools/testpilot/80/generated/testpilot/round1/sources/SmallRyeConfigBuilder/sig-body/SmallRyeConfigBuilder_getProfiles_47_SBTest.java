package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getProfiles_47_SBTest {

    @Test
    public void testGetProfiles() {
        // Create a new builder with no profiles configured
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Retrieve the profiles list
        List<String> profiles = builder.getProfiles();

        // The list should never be null
        assertNotNull("Profiles list should not be null", profiles);

        // By default the builder has no profiles configured, so the list must be empty
        assertTrue("Profiles list should be empty when no profile is set", profiles.isEmpty());
    }
}
