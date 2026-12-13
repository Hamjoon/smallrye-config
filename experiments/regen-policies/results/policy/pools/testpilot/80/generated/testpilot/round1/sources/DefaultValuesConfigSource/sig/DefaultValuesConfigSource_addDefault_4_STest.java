package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefaultValuesConfigSource_addDefault_4_STest {

    @Test
    public void testAddDefault() {
        // Create the config source under test
        DefaultValuesConfigSource source = new DefaultValuesConfigSource();

        String key = "my.test.key";
        String firstValue = "firstValue";

        // Initially the key should not be present
        assertNull("Value should be null before adding a default", source.getValue(key));

        // Add a default value and verify it is stored
        source.addDefault(key, firstValue);
        assertEquals("Value should match the added default", firstValue, source.getValue(key));
        assertThat("Properties map should contain the added entry", source.getProperties(),
                hasEntry(key, firstValue));

        // Adding a second default for the same key should replace the previous value
        String secondValue = "secondValue";
        source.addDefault(key, secondValue);
        assertEquals("Value should be replaced by the new default", secondValue, source.getValue(key));
        assertThat("Properties map should reflect the replaced entry", source.getProperties(),
                hasEntry(key, secondValue));
    }
}
