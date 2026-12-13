package io.smallrye.config;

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
     * that relies on the default {@code getName()} implementation, which
     * should return the simple class name.
     */
    private static class DummyConfigSource extends ConfigurableConfigSource {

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

        // No override of getName(): we want to test the default implementation
    }

    @Test
    public void testGetName() {
        ConfigurableConfigSource source = new DummyConfigSource();
        String expectedName = DummyConfigSource.class.getSimpleName();
        assertEquals("ConfigurableConfigSource#getName() should return the simple class name",
                     expectedName, source.getName());
    }
}
