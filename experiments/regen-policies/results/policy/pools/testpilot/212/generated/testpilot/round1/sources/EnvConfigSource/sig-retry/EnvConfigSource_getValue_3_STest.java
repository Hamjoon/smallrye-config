package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link EnvConfigSource#getValue(String)}.
 */
public class EnvConfigSource_getValue_3_STest {

    @Test
    public void testGetValue() throws Exception {
        // Prepare a fake environment map
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("MY_PROP", "value1");
        fakeEnv.put("ANOTHER_PROP", "value2");

        // EnvConfigSource has a constructor that accepts an ordinal.
        // We will inject our fake environment map via reflection.
        EnvConfigSource source = new EnvConfigSource(100);

        // Inject the fake map into the private 'env' field
        Field envField = EnvConfigSource.class.getDeclaredField("env");
        envField.setAccessible(true);
        envField.set(source, fakeEnv);

        // The property name is converted to upper‑case and '.' or '-' are replaced by '_' .
        assertEquals("value1", source.getValue("my.prop"));
        assertEquals("value2", source.getValue("another-prop"));

        // A property that does not exist should return null
        assertNull(source.getValue("non.existent"));
    }
}
