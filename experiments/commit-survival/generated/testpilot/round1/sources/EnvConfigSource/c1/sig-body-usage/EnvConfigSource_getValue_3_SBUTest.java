package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@link EnvConfigSource#getValue(String)} method.
 */
public class EnvConfigSource_getValue_3_SBUTest {

    @Test
    public void testGetValue() throws Exception {
        // Create the source using the default constructor.
        EnvConfigSource source = new EnvConfigSource();

        // Replace the internal envVars map with a controllable test map.
        Field envVarsField = EnvConfigSource.class.getDeclaredField("envVars");
        envVarsField.setAccessible(true);
        Map<String, String> testEnv = new HashMap<>();
        testEnv.put("EXISTING_KEY", "expectedValue");
        testEnv.put("ANOTHER_KEY", "anotherValue");
        envVarsField.set(source, testEnv);

        // Positive case – the key exists.
        String value = source.getValue("EXISTING_KEY");
        assertThat("The value for an existing key should be returned", value, is("expectedValue"));

        // Another positive case – a different key.
        assertThat(source.getValue("ANOTHER_KEY"), is("anotherValue"));

        // Negative case – the key does not exist.
        assertThat("A missing key should return null", source.getValue("MISSING_KEY"), nullValue());
    }
}
