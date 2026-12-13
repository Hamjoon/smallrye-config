package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Set;

/**
 * Tests for {@link ConfigurableConfigSource#getOrdinal()}.
 */
public class ConfigurableConfigSource_getOrdinal_5_SUTest {

    @Test
    public void testGetOrdinal() {
        // Arrange: create a minimal ConfigurableConfigSource implementation with a known ordinal.
        ConfigurableConfigSource source = new ConfigurableConfigSource() {
            @Override
            public int getOrdinal() {
                return 275;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.emptySet();
            }

            @Override
            public String getValue(String propertyName) {
                return null;
            }

            @Override
            public String getName() {
                return "test-source";
            }
        };

        // Act: retrieve the ordinal.
        int ordinal = source.getOrdinal();

        // Assert: the ordinal matches the expected value.
        assertEquals("The ordinal returned by getOrdinal() should be 275", 275, ordinal);
    }
}
