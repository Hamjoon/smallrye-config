package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getProfiles_49_STest {

    @Test
    public void testGetProfiles() {
        // Build a config with an explicit profile only (the builder in this version
        // does not expose an addDefaultProfiles method)
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .setProfile("myprofile")
                .build();

        // Retrieve the profiles list
        List<String> profiles = config.getProfiles();

        // Verify the size and content of the profiles list
        assertEquals("Expected a single explicit profile", 1, profiles.size());
        assertEquals("myprofile", profiles.get(0));

        // Also verify that the list is immutable (as per SmallRyeConfig contract)
        try {
            profiles.add("shouldFail");
            fail("The profiles list should be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
