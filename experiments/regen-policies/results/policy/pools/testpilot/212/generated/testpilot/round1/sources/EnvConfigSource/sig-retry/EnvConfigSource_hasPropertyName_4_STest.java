package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link EnvConfigSource#hasPropertyName(String)}.
 *
 * The {@code EnvConfigSource} normalises environment variable names by converting them to lower‑case
 * and replacing '_' with '.'. This test creates a source with a known environment map and verifies
 * that {@code hasPropertyName} recognises the normalised name and rejects unknown names.
 */
public class EnvConfigSource_hasPropertyName_4_STest {

    @Test
    public void testHasPropertyName() throws Exception {
        // Prepare a fake environment map
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("MY_VAR", "someValue");   // will be exposed as "my.var"
        fakeEnv.put("ANOTHER_ONE", "42");     // will be exposed as "another.one"

        // Construct the EnvConfigSource using the public constructor that takes an ordinal.
        // The ordinal value is irrelevant for this test.
        EnvConfigSource source = new EnvConfigSource(100);

        // Replace the internal environment map with our fake map via reflection.
        Field envField = EnvConfigSource.class.getDeclaredField("env");
        envField.setAccessible(true);
        envField.set(source, fakeEnv);

        // Positive cases – the normalised property names must be reported as present
        assertTrue("Expected property name 'my.var' to be present", source.hasPropertyName("my.var"));
        assertTrue("Expected property name 'another.one' to be present", source.hasPropertyName("another.one"));

        // Negative cases – unknown or mismatched names must be reported as absent
        assertFalse("Did not expect unknown property name 'missing.prop' to be present",
                source.hasPropertyName("missing.prop"));
        assertFalse("Did not expect raw environment name 'MY_VAR' (without normalisation) to be present",
                source.hasPropertyName("MY_VAR"));
    }
}
