package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class EnvConfigSource_getValue_3_SUTest {

    @Test
    public void testGetValue() throws Exception {
        // -----------------------------------------------------------------
        // 1️⃣  Prepare a fake environment map that mimics System.getenv()
        // -----------------------------------------------------------------
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("MY_APP_PORT", "8080");   // raw env name
        fakeEnv.put("ANOTHER_VAR", "value");  // another entry

        // -----------------------------------------------------------------
        // 2️⃣  Create the source and inject the fake map via reflection.
        //    The internal field in EnvConfigSource is called "env" and is
        //    declared as `private final`.  We therefore have to make it
        //    accessible and clear the FINAL modifier before assigning our
        //    map.
        // -----------------------------------------------------------------
        EnvConfigSource source = new EnvConfigSource();

        Field envField = EnvConfigSource.class.getDeclaredField("env");
        envField.setAccessible(true);

        // Remove the `final` modifier so we can replace the map instance
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(envField, envField.getModifiers() & ~Modifier.FINAL);

        // Inject our fake environment map
        envField.set(source, fakeEnv);

        // -----------------------------------------------------------------
        // 3️⃣  Verify the behaviour of getValue(...)
        // -----------------------------------------------------------------
        // 3.1 Direct lookup using the exact environment variable name
        assertEquals("8080", source.getValue("MY_APP_PORT"));

        // 3.2 Normalised lookup: property name with dots should map to the env variable
        assertEquals("8080", source.getValue("my.app.port"));

        // 3.3 A name that does not exist should return null
        assertNull(source.getValue("non.existent"));
    }
}
