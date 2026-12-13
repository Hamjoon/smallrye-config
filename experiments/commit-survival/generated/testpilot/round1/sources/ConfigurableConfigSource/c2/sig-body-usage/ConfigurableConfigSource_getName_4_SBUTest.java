package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ConfigurableConfigSource#getName()}.
 */
public class ConfigurableConfigSource_getName_4_SBUTest {

    /**
     * Simple concrete implementation of {@link ConfigurableConfigSource}
     * used only for testing the {@code getName()} contract.
     */
    private static class TestConfigSource implements ConfigurableConfigSource {

        @Override
        public int getOrdinal() {
            return 100;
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
            // The expected behaviour: return the simple class name.
            return TestConfigSource.class.getSimpleName();
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }
    }

    @Test
    public void testGetName() {
        ConfigurableConfigSource source = new TestConfigSource();
        String expectedName = "TestConfigSource";
        assertEquals("ConfigurableConfigSource#getName() should return the simple class name",
                     expectedName, source.getName());
    }
}
