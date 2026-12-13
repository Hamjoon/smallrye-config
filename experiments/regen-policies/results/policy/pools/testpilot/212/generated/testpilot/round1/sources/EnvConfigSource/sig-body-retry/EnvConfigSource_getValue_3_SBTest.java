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

        // EnvConfigSource now expects an {@code int} ordinal as the second argument.
        // The actual ordinal value does not influence the behaviour of {@code getValue}.
        EnvConfigSource source = new EnvConfigSource(env, 300);

        // Normal (non‑profiled) property should be resolved from the map
        assertEquals("value1", source.getValue("my.prop"));

        // Profiled name should also be resolved – profiling is always enabled in the current implementation
        assertEquals("value2", source.getValue("%my.prop"));
    }
}
