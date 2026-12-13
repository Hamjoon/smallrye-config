package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link EnvConfigSource#getValue(String)}.
 */
public class EnvConfigSource_getValue_3_STest {

    @Test
    public void testGetValue() throws Exception {
        // Prepare a fake environment map.
        Map<String, String> fakeEnv = new HashMap<>();
        // The EnvConfigSource converts property names to upper‑case and replaces
        // '.' and '-' with '_' before looking them up.
        fakeEnv.put("MY_APP_PORT", "8080");
        fakeEnv.put("DATABASE_URL", "jdbc:h2:mem:test");
        fakeEnv.put("SOME_FLAG", "true");

        // Create the source with the default constructor.
        EnvConfigSource source = new EnvConfigSource();

        // Inject the fake environment map via reflection (the field name in the
        // current SmallRye Config implementation is "env").
        Field envField = EnvConfigSource.class.getDeclaredField("env");
        envField.setAccessible(true);
        envField.set(source, fakeEnv);

        // Positive look‑ups – the property name is transformed as described above.
        assertEquals("8080", source.getValue("my.app.port"));
        assertEquals("jdbc:h2:mem:test", source.getValue("database.url"));
        assertEquals("true", source.getValue("some-flag"));

        // A property that does not exist should return null.
        assertNull(source.getValue("non.existent.property"));
    }
}
