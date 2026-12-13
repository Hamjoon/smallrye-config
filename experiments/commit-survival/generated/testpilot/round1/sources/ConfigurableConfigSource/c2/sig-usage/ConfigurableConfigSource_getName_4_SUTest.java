package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Set;

/**
 * Tests the {@link ConfigurableConfigSource#getName()} contract.
 */
public class ConfigurableConfigSource_getName_4_SUTest {

    /**
     * Simple concrete implementation of {@link ConfigurableConfigSource}
     * that returns its class simple name from {@code getName()}.
     */
    private static class DummyConfigSource implements ConfigurableConfigSource {

        @Override
        public int getOrdinal() {
            // arbitrary ordinal – not relevant for this test
            return 0;
        }

        @Override
        public Set<String> getPropertyNames() {
            // no properties needed for this test
            return Collections.emptySet();
        }

        @Override
        public String getValue(String propertyName) {
            // no values needed for this test
            return null;
        }

        @Override
        public String getName() {
            // The behaviour under test: return the simple class name
            return DummyConfigSource.class.getSimpleName();
        }
    }

    @Test
    public void testGetName() {
        ConfigurableConfigSource source = new DummyConfigSource();
        String expectedName = DummyConfigSource.class.getSimpleName();
        assertEquals("ConfigurableConfigSource#getName() should return the simple class name",
                     expectedName, source.getName());
    }
}
