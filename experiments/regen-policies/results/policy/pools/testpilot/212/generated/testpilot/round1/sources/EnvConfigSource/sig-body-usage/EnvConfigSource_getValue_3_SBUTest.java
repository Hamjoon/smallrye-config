package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.lang.reflect.Field;

/**
 * Tests the {@link EnvConfigSource#getValue(String)} method.
 *
 * The implementation under test is:
 *
 * <pre>
 * public String getValue(final String propertyName) {
 *     if (!hasProfiledName && !propertyName.isEmpty() && propertyName.charAt(0) == '%') {
 *         return null;
 *     }
 *     return envVars.get(propertyName);
 * }
 * </pre>
 *
 * The test verifies the three relevant branches:
 * <ul>
 *   <li>When the name starts with '%' and {@code hasProfiledName} is {@code false},
 *       the method must return {@code null} even if the underlying map contains a value.</li>
 *   <li>When the name does not start with '%', the method must return the value from the map.</li>
 *   <li>When {@code hasProfiledName} is {@code true}, a leading '%' is ignored and the map value is returned.</li>
 * </ul>
 */
public class EnvConfigSource_getValue_3_SBUTest {

    @Test
    public void testGetValue() throws Exception {
        // Prepare a fake environment map
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("NORMAL", "normalValue");
        fakeEnv.put("%PROFILED", "profiledValue");

        // Create an instance using the public no‑arg constructor
        EnvConfigSource source = new EnvConfigSource();

        // Inject the fake map and the hasProfiledName flag via reflection
        Field envVarsField = EnvConfigSource.class.getDeclaredField("envVars");
        envVarsField.setAccessible(true);
        envVarsField.set(source, fakeEnv);

        Field hasProfiledNameField = EnvConfigSource.class.getDeclaredField("hasProfiledName");
        hasProfiledNameField.setAccessible(true);

        // -----------------------------------------------------------------
        // Scenario 1: hasProfiledName == false and name starts with '%'
        // -----------------------------------------------------------------
        hasProfiledNameField.setBoolean(source, false);
        assertNull("Expected null for profiled name when hasProfiledName is false",
                source.getValue("%PROFILED"));

        // -----------------------------------------------------------------
        // Scenario 2: normal (non‑profiled) name
        // -----------------------------------------------------------------
        assertEquals("normalValue", source.getValue("NORMAL"));

        // -----------------------------------------------------------------
        // Scenario 3: hasProfiledName == true, profiled name should be resolved
        // -----------------------------------------------------------------
        hasProfiledNameField.setBoolean(source, true);
        assertEquals("profiledValue", source.getValue("%PROFILED"));
    }
}
