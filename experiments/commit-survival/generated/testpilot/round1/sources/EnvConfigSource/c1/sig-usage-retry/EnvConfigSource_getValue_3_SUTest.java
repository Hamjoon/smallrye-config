package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests the {@link EnvConfigSource#getValue(String)} method.
 *
 * <p>The {@code EnvConfigSource} converts a property name to the corresponding
 * environment variable name by upper‑casing the name and replacing {@code '.'}
 * and {@code '-'} with {@code '_'}.  This test injects a synthetic environment
 * map via reflection into the JDK's internal environment map so that the
 * behaviour can be verified without relying on the real process environment.</p>
 */
public class EnvConfigSource_getValue_3_SUTest {

    /**
     * Replaces the JVM's environment map with the supplied {@code newEnv}.
     *
     * <p>This works on the standard Oracle/OpenJDK implementations where the
     * environment map is stored in {@code java.lang.ProcessEnvironment} in the
     * private static fields {@code theUnmodifiableEnvironment} and
     * {@code theCaseInsensitiveEnvironment} (the latter is used on Windows).</p>
     *
     * @param newEnv the map that should become the new environment
     * @throws Exception if reflection fails
     */
    private static void setJvmEnvironment(Map<String, String> newEnv) throws Exception {
        // For most JDKs the environment map lives in ProcessEnvironment
        Class<?> pe = Class.forName("java.lang.ProcessEnvironment");

        // The mutable map used by System.getenv()
        Field theUnmodifiableEnvField = pe.getDeclaredField("theUnmodifiableEnvironment");
        theUnmodifiableEnvField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> unmodifiableEnv = (Map<String, String>) theUnmodifiableEnvField.get(null);
        unmodifiableEnv.clear();
        unmodifiableEnv.putAll(newEnv);

        // On Windows there is also a case‑insensitive map
        try {
            Field theCaseInsensitiveEnvField = pe.getDeclaredField("theCaseInsensitiveEnvironment");
            theCaseInsensitiveEnvField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> caseInsensitiveEnv = (Map<String, String>) theCaseInsensitiveEnvField.get(null);
            caseInsensitiveEnv.clear();
            caseInsensitiveEnv.putAll(newEnv);
        } catch (NoSuchFieldException ignored) {
            // Not a Windows JDK – nothing to do
        }
    }

    @Test
    public void testGetValue() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a synthetic environment map and inject it into the JVM
        // --------------------------------------------------------------------
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("MY_VAR", "value1");
        fakeEnv.put("ANOTHER_VAR", "value2");

        // Replace the real environment with our fake one
        setJvmEnvironment(fakeEnv);

        // The EnvConfigSource reads System.getenv() on each call, so after the
        // above replacement it will see our synthetic variables.
        EnvConfigSource envSource = new EnvConfigSource();

        // --------------------------------------------------------------
        // Act & Assert – verify correct conversion of property names
        // --------------------------------------------------------------
        // Property name with dot should map to MY_VAR
        assertEquals("value1", envSource.getValue("my.var"));
        // Property name with dash should map to ANOTHER_VAR
        assertEquals("value2", envSource.getValue("another-var"));
        // Direct uppercase name (no conversion needed)
        assertEquals("value1", envSource.getValue("MY_VAR"));
        // Unknown property should return null
        assertNull(envSource.getValue("non.existent"));
    }
}
