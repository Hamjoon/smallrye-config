package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getProfiles_46_SBTest {

    @Test
    public void testGetProfiles() {
        // Config with an explicit profile
        SmallRyeConfig configWithProfile = new SmallRyeConfigBuilder()
                .setProfile("myprofile")
                .addDefaultSources()
                .build();

        List<String> profiles = configWithProfile.getProfiles();
        assertNotNull("Profiles list must not be null", profiles);
        assertEquals("Expected two profiles (explicit + default)", 2, profiles.size());
        assertEquals("First profile should be the explicit one", "myprofile", profiles.get(0));
        assertEquals("Second profile should be the default profile", "default", profiles.get(1));

        // Config without an explicit profile (should only contain the default profile)
        SmallRyeConfig configNoProfile = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .build();

        List<String> defaultProfiles = configNoProfile.getProfiles();
        assertNotNull("Profiles list must not be null", defaultProfiles);
        assertEquals("Expected only the default profile", 1, defaultProfiles.size());
        assertEquals("The only profile should be the default profile", "default", defaultProfiles.get(0));
    }
}
