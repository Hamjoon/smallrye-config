package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ConfigurableConfigSource#getOrdinal()}.
 */
public class ConfigurableConfigSource_getOrdinal_5_STest {

    @Test
    public void testGetOrdinal() {
        // Arrange: create a simple properties map
        Map<String, String> properties = new HashMap<>();
        properties.put("some.key", "someValue");

        // The ordinal we want the ConfigurableConfigSource to report
        int expectedOrdinal = 250;

        // Act: instantiate the ConfigurableConfigSource with the given ordinal
        // The ConfigurableConfigSource class provides a static factory method `from`
        // that creates an instance from a name, ordinal and a map of properties.
        ConfigurableConfigSource source = ConfigurableConfigSource.from("test-source", expectedOrdinal, properties);

        // Assert: the ordinal reported by the source matches the one supplied at construction
        assertEquals("The ordinal returned by getOrdinal() should match the constructor argument",
                     expectedOrdinal, source.getOrdinal());
    }
}
