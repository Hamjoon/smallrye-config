package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link EnvConfigSource#getValue(String)}.
 */
public class EnvConfigSource_getValue_3_STest {

    @Test
    public void testGetValue() {
        // Prepare a synthetic environment map
        Map<String, String> env = new HashMap<>();
        env.put("MY_PROP", "value1");          // will be matched via conversion
        env.put("ANOTHER", "value2");          // direct match
        env.put("SOME_OTHER_PROP", "value3"); // another conversion case

        // Create the source with the synthetic map
        EnvConfigSource source = new EnvConfigSource(env);

        // 1. Property name with dots should be converted to upper‑case with underscores
        assertEquals("value1", source.getValue("my.prop"));
        // 2. Property name already in upper‑case/underscore form should work as‑is
        assertEquals("value2", source.getValue("another"));
        // 3. Another conversion example
        assertEquals("value3", source.getValue("some.other.prop"));

        // 4. Unknown property should return null
        assertNull(source.getValue("non.existent"));
    }
}
