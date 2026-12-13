package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getProfiles_49_STest {

    @Test
    public void testGetProfiles() {
        // Build a config with two default profiles and an explicit profile
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultProfiles("default1", "default2")
                .setProfile("myprofile")
                .build();

        // Retrieve the profiles list
        List<String> profiles = config.getProfiles();

        // Verify the size and order of the profiles
        assertEquals("Expected three profiles (2 defaults + 1 explicit)", 3, profiles.size());
        assertEquals("default1", profiles.get(0));
        assertEquals("default2", profiles.get(1));
        assertEquals("myprofile", profiles.get(2));

        // Also verify that the list is immutable (as per SmallRyeConfig contract)
        try {
            profiles.add("shouldFail");
            fail("The profiles list should be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
