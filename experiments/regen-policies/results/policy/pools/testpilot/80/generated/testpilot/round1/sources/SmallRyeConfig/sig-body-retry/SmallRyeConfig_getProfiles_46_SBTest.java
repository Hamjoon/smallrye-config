package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getProfiles_46_SBTest {

    private static final String PROFILE_PROPERTY = "smallrye.profile";

    @Before
    public void clearProfileProperty() {
        System.clearProperty(PROFILE_PROPERTY);
    }

    @After
    public void clearProfilePropertyAfter() {
        System.clearProperty(PROFILE_PROPERTY);
    }

    @Test
    public void testGetProfiles() {
        // Config with an explicit profile
        System.setProperty(PROFILE_PROPERTY, "myprofile");
        SmallRyeConfig configWithProfile = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .build();

        List<String> profiles = configWithProfile.getProfiles();
        assertNotNull("Profiles list must not be null", profiles);
        assertEquals("Expected two profiles (explicit + default)", 2, profiles.size());
        assertEquals("First profile should be the explicit one", "myprofile", profiles.get(0));
        assertEquals("Second profile should be the default profile", "default", profiles.get(1));

        // Config without an explicit profile (should only contain the default profile)
        System.clearProperty(PROFILE_PROPERTY);
        SmallRyeConfig configNoProfile = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .build();

        List<String> defaultProfiles = configNoProfile.getProfiles();
        assertNotNull("Profiles list must not be null", defaultProfiles);
        assertEquals("Expected only the default profile", 1, defaultProfiles.size());
        assertEquals("The only profile should be the default profile", "default", defaultProfiles.get(0));
    }
}
