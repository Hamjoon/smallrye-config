package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link EnvConfigSource#getValue(String)}.
 */
public class EnvConfigSource_getValue_3_STest {

    @Test
    public void testGetValue() {
        // Prepare a fake environment map.
        Map<String, String> fakeEnv = new HashMap<>();
        // The EnvConfigSource converts property names to upper‑case and replaces
        // '.' and '-' with '_' before looking them up.
        fakeEnv.put("MY_APP_PORT", "8080");
        fakeEnv.put("DATABASE_URL", "jdbc:h2:mem:test");
        fakeEnv.put("SOME_FLAG", "true");

        // Create the source with the fake environment.
        EnvConfigSource source = new EnvConfigSource(fakeEnv);

        // Positive look‑ups – the property name is transformed as described above.
        assertEquals("8080", source.getValue("my.app.port"));
        assertEquals("jdbc:h2:mem:test", source.getValue("database.url"));
        assertEquals("true", source.getValue("some-flag"));

        // A property that does not exist should return null.
        assertNull(source.getValue("non.existent.property"));
    }
}
