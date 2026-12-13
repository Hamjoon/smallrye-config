package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getProfiles_47_STest {

    @Test
    public void testGetProfiles() {
        // Create a fresh builder – it should have no profiles configured initially.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<String> initialProfiles = builder.getProfiles();
        assertNotNull("Initial profiles list must not be null", initialProfiles);
        assertTrue("Initial profiles list should be empty", initialProfiles.isEmpty());

        // Configure multiple profiles using the public API.
        // The builder does not expose a bulk‑setter, but it provides a
        // setProfile(String) for the first profile and addProfile(String) for
        // subsequent ones.
        builder.setProfile("dev");
        builder.addProfile("test");

        List<String> expected = Arrays.asList("dev", "test");

        // Verify that getProfiles returns exactly the profiles we set, in order.
        List<String> actual = builder.getProfiles();
        assertNotNull("Profiles list after setting must not be null", actual);
        assertEquals("Profiles list should match the one set via setProfile()/addProfile()", expected, actual);

        // Changing the returned list should not affect the builder's internal state.
        // (The contract of getProfiles is to return an immutable snapshot.)
        try {
            actual.add("should-fail");
            fail("The profiles list returned by getProfiles() should be immutable");
        } catch (UnsupportedOperationException expectedException) {
            // Expected – the list is unmodifiable.
        }

        // Ensure that subsequent calls still return the original configured profiles.
        assertEquals("Subsequent call to getProfiles() must return the original list",
                expected, builder.getProfiles());
    }
}
