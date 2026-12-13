package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link EnvConfigSource#getValue(String)}.
 */
public class EnvConfigSource_getValue_3_SBTest {

    @Test
    public void testGetValue() {
        // Prepare a fake environment map
        Map<String, String> env = new HashMap<>();
        env.put("my.prop", "value1");
        env.put("%my.prop", "value2");

        // -----------------------------------------------------------------
        // Scenario 1 – hasProfiledName == false
        // -----------------------------------------------------------------
        EnvConfigSource source = new EnvConfigSource(env, false);

        // A property that starts with '%' must be ignored when profiling is disabled
        assertNull("When hasProfiledName is false, a profiled name should return null",
                source.getValue("%my.prop"));

        // Normal (non‑profiled) property should be resolved from the map
        assertEquals("value1", source.getValue("my.prop"));

        // -----------------------------------------------------------------
        // Scenario 2 – hasProfiledName == true
        // -----------------------------------------------------------------
        EnvConfigSource sourceWithProfile = new EnvConfigSource(env, true);

        // With profiling enabled the same profiled name is resolved like any other key
        assertEquals("value2", sourceWithProfile.getValue("%my.prop"));
    }
}
