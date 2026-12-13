package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link EnvConfigSource#getProperties()}.
 */
public class EnvConfigSource_getProperties_1_STest {

    @Test
    public void testGetProperties() throws Exception {
        // Prepare a fake environment map
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("MY_APP_PORT", "8080");
        fakeEnv.put("DATABASE_URL", "jdbc:h2:mem:test");
        fakeEnv.put("SOME__COMPLEX__NAME", "value");

        // Create the EnvConfigSource with a dummy ordinal (the constructor expects an int)
        EnvConfigSource source = new EnvConfigSource(0);

        // Inject the fake environment map via reflection (the real constructor reads System.getenv())
        Field envField = EnvConfigSource.class.getDeclaredField("env");
        envField.setAccessible(true);
        envField.set(source, fakeEnv);

        // Retrieve the transformed properties
        Map<String, String> props = source.getProperties();

        // Verify that the keys have been converted to lower‑case and '_' replaced by '.'
        assertEquals("8080", props.get("my.app.port"));
        assertEquals("jdbc:h2:mem:test", props.get("database.url"));
        // Double underscores become a double dot per spec (each '_' -> '.')
        assertEquals("value", props.get("some..complex..name"));

        // Ensure no original environment variable names are present
        assertNull(props.get("MY_APP_PORT"));
        assertNull(props.get("DATABASE_URL"));

        // The returned map should be unmodifiable
        try {
            props.put("new.key", "newValue");
            fail("Expected UnsupportedOperationException when modifying the properties map");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // The size should match the number of entries we supplied
        assertEquals(fakeEnv.size(), props.size());
    }
}
