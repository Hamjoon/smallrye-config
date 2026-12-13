package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getProfiles_47_STest {

    @Test
    public void testGetProfiles() {
        // Create a fresh builder – no profile has been configured yet.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // The default list of profiles must be empty.
        List<String> defaultProfiles = builder.getProfiles();
        assertTrue("Expected no profiles by default", defaultProfiles.isEmpty());

        // Configure a single profile using the correct API method.
        builder.addProfile("dev");

        // Now getProfiles() should return a list containing exactly the configured profile.
        List<String> profiles = builder.getProfiles();
        assertEquals("Expected exactly one profile after addProfile", 1, profiles.size());
        assertEquals("dev", profiles.get(0));
    }
}
