package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import java.util.List;

/**
 * Test that {@link SmallRyeConfig#getProfiles()} returns the profiles that were
 * supplied via the {@code smallrye.config.profile} system property.
 *
 * The original test used a non‑existent {@code setProfile} method on
 * {@link SmallRyeConfigBuilder}.  The SmallRye Config API does not expose a
 * builder method for adding profiles directly; instead profiles are read from
 * the {@code smallrye.config.profile} system property (or the equivalent
 * environment variable).  This test sets that property before building the
 * configuration and clears it afterwards.
 */
public class SmallRyeConfig_getProfiles_44_SBTest {

    private static final String PROFILE_PROPERTY = "smallrye.config.profile";

    private String originalProfileProperty;

    @Before
    public void setUp() {
        // Preserve any existing value so we can restore it after the test
        originalProfileProperty = System.getProperty(PROFILE_PROPERTY);
    }

    @After
    public void tearDown() {
        // Restore the original property (or clear it if it was not set)
        if (originalProfileProperty != null) {
            System.setProperty(PROFILE_PROPERTY, originalProfileProperty);
        } else {
            System.clearProperty(PROFILE_PROPERTY);
        }
    }

    @Test
    public void testGetProfiles() {
        // Define the profiles via the system property (comma‑separated)
        System.setProperty(PROFILE_PROPERTY, "dev,test");

        // Build the configuration – the builder will read the system property
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // Retrieve the profiles from the config
        List<String> profiles = config.getProfiles();

        // Verify that the profiles list contains the expected values in order
        assertThat("The profiles list should contain the configured profiles in order",
                profiles, contains("dev", "test"));
    }
}
