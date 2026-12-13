package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@link ConfigurableConfigSource#getName()} contract.
 */
public class ConfigurableConfigSource_getName_4_SBUTest {

    /**
     * Simple concrete implementation of {@link ConfigurableConfigSource}
     * that returns its class simple name from {@code getName()}.
     */
    private static class DummyConfigSource implements ConfigurableConfigSource {

        @Override
        public String getName() {
            // The contract of ConfigurableConfigSource#getName() is to return a
            // human‑readable identifier for the source. Here we simply return the
            // simple class name.
            return DummyConfigSource.class.getSimpleName();
        }

        @Override
        public int getOrdinal() {
            return 0;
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
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public void setProperties(Map<String, String> properties) {
            // no‑op for this dummy implementation
        }
    }

    @Test
    public void testGetName() {
        ConfigurableConfigSource source = new DummyConfigSource();
        String expectedName = "DummyConfigSource";
        String actualName = source.getName();

        assertEquals("ConfigurableConfigSource#getName() should return the class simple name",
                     expectedName, actualName);
    }
}
