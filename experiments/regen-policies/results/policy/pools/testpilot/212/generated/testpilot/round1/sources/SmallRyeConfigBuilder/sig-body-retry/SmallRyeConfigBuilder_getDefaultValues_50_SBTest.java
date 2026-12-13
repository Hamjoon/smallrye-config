package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.Map;
import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getDefaultValues_50_SBTest {

    @Test
    public void testGetDefaultValues() {
        // Arrange – create a builder and add a couple of default values
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withDefaultValue("my.prop", "value1");
        builder.withDefaultValue("another.prop", "value2");

        // Act – retrieve the default values map
        Map<String, String> defaults = builder.getDefaultValues();

        // Assert – the map contains exactly the values we added
        assertEquals("Map should contain exactly two entries", 2, defaults.size());
        assertEquals("value1", defaults.get("my.prop"));
        assertEquals("value2", defaults.get("another.prop"));

        // The returned map may be mutable, but modifications must not affect the builder's internal state
        defaults.put("new.prop", "newValue");
        Map<String, String> afterModification = builder.getDefaultValues();
        assertEquals("Builder's default values must remain unchanged after external map modification",
                2, afterModification.size());
        assertNull("Builder should not contain the newly added entry", afterModification.get("new.prop"));
        assertEquals("value1", afterModification.get("my.prop"));
        assertEquals("value2", afterModification.get("another.prop"));

        // Changing the original map after the builder has been configured must not affect the builder
        Map<String, String> external = new HashMap<>();
        external.put("external.prop", "external");
        builder.withDefaultValues(external);
        external.put("should.not.appear", "nope");
        Map<String, String> afterExternal = builder.getDefaultValues();
        assertFalse("Builder's default values must not be affected by later changes to the source map",
                afterExternal.containsKey("should.not.appear"));
        // Verify that the values supplied via withDefaultValues are present
        assertEquals("external", afterExternal.get("external.prop"));
    }
}
