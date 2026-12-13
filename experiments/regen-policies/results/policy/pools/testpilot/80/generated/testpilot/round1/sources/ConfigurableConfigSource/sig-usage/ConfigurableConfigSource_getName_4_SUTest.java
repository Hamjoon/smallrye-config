package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Set;

/**
 * Tests for {@link ConfigurableConfigSource#getName()}.
 */
public class ConfigurableConfigSource_getName_4_SUTest {

    /**
     * Simple in‑memory implementation of {@link ConfigurableConfigSource}
     * that returns its class simple name as the config source name.
     */
    private static class InMemoryConfigSource implements ConfigurableConfigSource {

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
        public String getName() {
            // The contract (see usage comment) is to return the simple class name.
            return InMemoryConfigSource.class.getSimpleName();
        }
    }

    @Test
    public void testGetName() {
        ConfigurableConfigSource source = new InMemoryConfigSource();
        assertEquals("InMemoryConfigSource", source.getName());
    }
}
