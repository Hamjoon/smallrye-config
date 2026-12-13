package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link EnvConfigSource#hasPropertyName(String)}.
 */
public class EnvConfigSource_hasPropertyName_4_SBTest {

    @Test
    public void testHasPropertyName() throws Exception {
        // -----------------------------------------------------------------
        // Build a fake environment map that mimics the internal Map<EnvName,String>
        // used by {@link EnvConfigSource}.  The key type (EnvName) is a private
        // static class inside EnvConfigSource, so we create an instance via
        // reflection.
        // -----------------------------------------------------------------
        Map<Object, String> fakeEnv = new HashMap<>();

        // Obtain the private static inner class EnvConfigSource.EnvName
        Class<?> envNameClass = Class.forName("io.smallrye.config.EnvConfigSource$EnvName");
        Constructor<?> ctor = envNameClass.getDeclaredConstructor(String.class);
        ctor.setAccessible(true);

        // Create an EnvName instance for the property that should be found
        Object envNameKey = ctor.newInstance("my.prop");
        fakeEnv.put(envNameKey, "someValue");
        // No entry for "missing.prop" – it should be reported as absent

        // -----------------------------------------------------------------
        // Create the EnvConfigSource instance and inject the fake map.
        // The field that holds the environment map is named "env" in the
        // current SmallRye Config implementation.  If the name changes,
        // we fall back to the first Map‑typed field we can find.
        // -----------------------------------------------------------------
        EnvConfigSource source = new EnvConfigSource();

        Field envField;
        try {
            envField = EnvConfigSource.class.getDeclaredField("env");
        } catch (NoSuchFieldException e) {
            // Fallback: locate any Map field
            envField = null;
            for (Field f : EnvConfigSource.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    envField = f;
                    break;
                }
            }
            if (envField == null) {
                throw new IllegalStateException("Unable to locate the environment map field in EnvConfigSource");
            }
        }
        envField.setAccessible(true);
        envField.set(source, fakeEnv);

        // -----------------------------------------------------------------
        // Positive case – the property exists (after EnvName conversion)
        // -----------------------------------------------------------------
        assertTrue("hasPropertyName should return true for an existing env variable",
                source.hasPropertyName("my.prop"));

        // -----------------------------------------------------------------
        // Negative case – the property does not exist
        // -----------------------------------------------------------------
        assertFalse("hasPropertyName should return false for a missing env variable",
                source.hasPropertyName("missing.prop"));
    }
}
