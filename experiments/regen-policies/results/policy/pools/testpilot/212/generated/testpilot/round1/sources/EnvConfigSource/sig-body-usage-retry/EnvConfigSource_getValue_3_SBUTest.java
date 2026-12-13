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
        // -----------------------------------------------------------------
        // 1. Prepare a fake environment map
        // -----------------------------------------------------------------
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("NORMAL", "normalValue");
        fakeEnv.put("%PROFILED", "profiledValue");

        // -----------------------------------------------------------------
        // 2. Create an instance using the public no‑arg constructor
        // -----------------------------------------------------------------
        EnvConfigSource source = new EnvConfigSource();

        // -----------------------------------------------------------------
        // 3. Replace the internal EnvVars map with our fake map
        // -----------------------------------------------------------------
        // The field is declared as `final EnvVars envVars`, so we cannot assign a
        // plain HashMap. Instead we obtain the existing EnvVars instance and
        // replace its internal delegate map (which is of type Map<String,String>).
        Field envVarsField = EnvConfigSource.class.getDeclaredField("envVars");
        envVarsField.setAccessible(true);
        Object envVarsInstance = envVarsField.get(source); // instance of EnvConfigSource$EnvVars

        // Find the first field inside EnvVars that is a Map and replace it.
        Field delegateMapField = null;
        for (Field f : envVarsInstance.getClass().getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                delegateMapField = f;
                break;
            }
        }
        if (delegateMapField == null) {
            throw new IllegalStateException("Unable to locate the internal map inside EnvVars");
        }
        delegateMapField.setAccessible(true);
        delegateMapField.set(envVarsInstance, fakeEnv);

        // -----------------------------------------------------------------
        // 4. Access the `hasProfiledName` flag
        // -----------------------------------------------------------------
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
