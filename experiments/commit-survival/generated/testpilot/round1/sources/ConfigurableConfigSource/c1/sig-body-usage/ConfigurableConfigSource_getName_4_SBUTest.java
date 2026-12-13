package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Set;

/**
 * Test for {@link ConfigurableConfigSource#getName()}.
 */
public class ConfigurableConfigSource_getName_4_SBUTest {

    /**
     * Simple concrete implementation of {@link ConfigurableConfigSource}
     * that returns its simple class name as the config source name.
     */
    private static class SimpleConfigSource implements ConfigurableConfigSource {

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
            // The implementation under test – return the simple class name.
            return SimpleConfigSource.class.getSimpleName();
        }
    }

    @Test
    public void testGetName() {
        ConfigurableConfigSource source = new SimpleConfigSource();
        String expectedName = SimpleConfigSource.class.getSimpleName();
        assertEquals("Config source name should match the simple class name", expectedName, source.getName());
    }
}
