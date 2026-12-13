package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.lang.reflect.Field;

/**
 * Tests for {@link EnvConfigSource#getValue(String)}.
 */
public class EnvConfigSource_getValue_3_STest {

    @Test
    public void testGetValue() throws Exception {
        // Prepare a fake environment map
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("MY_PROP", "value1");          // the canonical upper‑case form
        fakeEnv.put("OTHER_PROP", "otherValue");   // an unrelated entry

        // Create the source under test
        EnvConfigSource source = new EnvConfigSource();

        // Inject the fake map into the source.
        // The actual field name may vary between SmallRye Config versions,
        // so we locate the first Map‑typed field via reflection.
        Field envField = null;
        for (Field f : EnvConfigSource.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                envField = f;
                break;
            }
        }
        if (envField == null) {
            throw new IllegalStateException("No Map field found in EnvConfigSource");
        }
        envField.setAccessible(true);
        envField.set(source, fakeEnv);

        // The property name is supplied in the typical config format (lower‑case, dot‑separated)
        // EnvConfigSource should translate it to the upper‑case, underscore form and find the value.
        assertEquals("value1", source.getValue("my.prop"));

        // A property that does not exist in the (fake) environment should yield null.
        assertNull(source.getValue("non.existent"));
    }
}
