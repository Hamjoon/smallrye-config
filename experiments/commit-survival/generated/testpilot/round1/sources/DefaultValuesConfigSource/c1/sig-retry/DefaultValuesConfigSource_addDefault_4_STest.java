package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import java.util.Collections;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefaultValuesConfigSource_addDefault_4_STest {

    @Test
    public void testAddDefault() {
        // Create a fresh DefaultValuesConfigSource instance with an empty backing map
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());

        // No value should be present initially
        assertNull("Value should be null before any defaults are added", source.getValue("test.key"));

        // Add a default entry
        source.addDefault("test.key", "testValue");

        // The value should now be retrievable via getValue()
        assertEquals("testValue", source.getValue("test.key"));

        // The internal properties map should contain the new entry
        assertTrue("Properties map should contain the added key", source.getProperties().containsKey("test.key"));
        assertEquals("testValue", source.getProperties().get("test.key"));

        // Add a second default entry to ensure multiple entries are handled correctly
        source.addDefault("another.key", "anotherValue");

        // Verify both entries are present using Hamcrest matchers
        assertThat(source.getProperties(), allOf(
                hasEntry("test.key", "testValue"),
                hasEntry("another.key", "anotherValue")
        ));
    }
}
