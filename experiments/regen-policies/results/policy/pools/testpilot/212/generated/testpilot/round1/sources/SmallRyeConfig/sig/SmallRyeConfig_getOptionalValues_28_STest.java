package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.Map;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_28_STest {

    @Test
    public void testGetOptionalValues() {
        // Build a SmallRyeConfig with a map‑like property.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addKeyValue("my.map", "one=1,two=2")
                .build();

        // 1. Property is present – should return a populated Optional<Map>.
        Optional<Map<String, Integer>> present = config.getOptionalValues("my.map", String.class, Integer.class);
        assertTrue("Optional should be present for existing property", present.isPresent());

        Map<String, Integer> map = present.get();
        assertEquals("Map should contain exactly two entries", 2, map.size());
        assertEquals("Value for key 'one' should be 1", Integer.valueOf(1), map.get("one"));
        assertEquals("Value for key 'two' should be 2", Integer.valueOf(2), map.get("two"));

        // 2. Property is absent – should return an empty Optional.
        Optional<Map<String, Integer>> absent = config.getOptionalValues("missing.map", String.class, Integer.class);
        assertFalse("Optional should be empty for missing property", absent.isPresent());
    }
}
