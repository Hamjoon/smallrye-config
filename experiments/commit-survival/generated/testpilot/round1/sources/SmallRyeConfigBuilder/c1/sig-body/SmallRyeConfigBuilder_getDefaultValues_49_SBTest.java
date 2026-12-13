package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getDefaultValues_49_SBTest {

    @Test
    public void testGetDefaultValues() {
        // Create a builder and add a couple of default values
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withDefaultValue("my.prop.one", "valueOne")
                .withDefaultValue("my.prop.two", "valueTwo");

        // Retrieve the default values map
        Map<String, String> defaults = builder.getDefaultValues();

        // Verify that the map contains exactly the entries we added
        assertEquals("The default values map should contain exactly 2 entries", 2, defaults.size());
        assertEquals("valueOne", defaults.get("my.prop.one"));
        assertEquals("valueTwo", defaults.get("my.prop.two"));

        // Verify that the map is the same instance on subsequent calls (optional sanity check)
        Map<String, String> defaultsAgain = builder.getDefaultValues();
        assertSame("Subsequent calls should return the same map instance", defaults, defaultsAgain);
    }
}
