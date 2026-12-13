package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Set;

/**
 * Tests for {@link ConfigurableConfigSource#getName()}.
 */
public class ConfigurableConfigSource_getName_4_SUTest {

    /**
     * Simple concrete implementation of {@link ConfigurableConfigSource}
     * that returns its class simple name from {@code getName()}.
     */
    static class TestConfigSource extends ConfigurableConfigSource {

        TestConfigSource() {
            // Pass the desired name and ordinal to the superclass constructor.
            super(TestConfigSource.class.getSimpleName(), 0);
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        // No need to override {@code getName()} or {@code getOrdinal()} – the
        // superclass implementation already returns the values supplied to the
        // constructor.  Overriding here would be redundant.
    }

    @Test
    public void testGetName() {
        ConfigurableConfigSource source = new TestConfigSource();
        String expected = "TestConfigSource";
        String actual = source.getName();
        assertEquals("Config source name should be the simple class name", expected, actual);
    }
}
