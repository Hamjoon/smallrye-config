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

        // Obtain the internal (final) envVars map and populate it with test data.
        Field envVarsField = EnvConfigSource.class.getDeclaredField("envVars");
        envVarsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> envVars = (Map<String, String>) envVarsField.get(source);
        // The map may be immutable depending on the implementation; if so, replace its contents via reflection.
        // Clear any existing entries and add the test entries.
        envVars.clear();
        envVars.put("EXISTING_KEY", "expectedValue");
        envVars.put("ANOTHER_KEY", "anotherValue");

        // Positive case – the key exists.
        String value = source.getValue("EXISTING_KEY");
        assertThat("The value for an existing key should be returned", value, is("expectedValue"));

        // Another positive case – a different key.
        assertThat(source.getValue("ANOTHER_KEY"), is("anotherValue"));

        // Negative case – the key does not exist.
        assertThat("A missing key should return null", source.getValue("MISSING_KEY"), nullValue());
    }
}
