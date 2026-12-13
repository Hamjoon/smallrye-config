package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link EnvConfigSource#hasPropertyName(String)}.
 *
 * The {@code EnvConfigSource} normalises environment variable names by converting them to lower‑case
 * and replacing '_' with '.'.  This test creates a source with a known environment map and verifies
 * that {@code hasPropertyName} recognises the normalised name and rejects unknown names.
 */
public class EnvConfigSource_hasPropertyName_4_STest {

    @Test
    public void testHasPropertyName() {
        // Prepare a fake environment map
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("MY_VAR", "someValue");   // will be exposed as "my.var"
        fakeEnv.put("ANOTHER_ONE", "42");     // will be exposed as "another.one"

        // Construct the EnvConfigSource with the fake map (the constructor exists for testing)
        EnvConfigSource source = new EnvConfigSource(fakeEnv);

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
