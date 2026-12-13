package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class EnvConfigSource_getValue_3_SUTest {

    @Test
    public void testGetValue() throws Exception {
        // Prepare a fake environment map
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("MY_APP_PORT", "8080");          // raw env name
        fakeEnv.put("ANOTHER_VAR", "value");         // another entry

        // Create the source and inject the fake map via reflection
        EnvConfigSource source = new EnvConfigSource();
        Field configField = EnvConfigSource.class.getDeclaredField("configuration");
        configField.setAccessible(true);
        configField.set(source, fakeEnv);

        // 1. Direct lookup using the exact environment variable name
        assertEquals("8080", source.getValue("MY_APP_PORT"));

        // 2. Normalised lookup: property name with dots should map to the env variable
        assertEquals("8080", source.getValue("my.app.port"));

        // 3. A name that does not exist should return null
        assertNull(source.getValue("non.existent"));
    }
}
