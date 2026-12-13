package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link EnvConfigSource#getProperties()}.
 */
public class EnvConfigSource_getProperties_1_STest {

    @Test
    public void testGetProperties() {
        // Prepare a fake environment map
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("MY_APP_PORT", "8080");
        fakeEnv.put("DATABASE_URL", "jdbc:h2:mem:test");
        fakeEnv.put("SOME__COMPLEX__NAME", "value");

        // Create the EnvConfigSource with the fake environment
        EnvConfigSource source = new EnvConfigSource(fakeEnv);

        // Retrieve the transformed properties
        Map<String, String> props = source.getProperties();

        // Verify that the keys have been converted to lower‑case and '_' replaced by '.'
        assertEquals("8080", props.get("my.app.port"));
        assertEquals("jdbc:h2:mem:test", props.get("database.url"));
        // Double underscores become a single dot per spec (each '_' -> '.')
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
