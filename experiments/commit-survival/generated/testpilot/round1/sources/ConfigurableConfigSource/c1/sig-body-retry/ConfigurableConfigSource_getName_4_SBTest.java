package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

/**
 * Tests the {@link ConfigurableConfigSource#getName()} implementation.
 */
public class ConfigurableConfigSource_getName_4_SBTest {

    /**
     * Dummy factory class used to verify that {@code getName()} returns the
     * fully‑qualified class name of the factory instance.
     */
    static class DummyFactory implements ConfigSourceFactory {
        // No behaviour needed for this test

        @Override
        public ConfigSource getConfigSource(ConfigSourceContext context) {
            // Not used in the test
            return null;
        }
    }

    /**
     * Minimal concrete subclass of {@link ConfigurableConfigSource} that simply
     * forwards the supplied {@link ConfigSourceFactory} to the superclass
     * constructor. All abstract methods are implemented with trivial stubs because
     * they are irrelevant for the {@code getName()} test.
     */
    static class TestConfigSource extends ConfigurableConfigSource {

        TestConfigSource(ConfigSourceFactory factory) {
            super(factory);
        }

        @Override
        public int getOrdinal() {
            return 0;
        }

        @Override
        public String getValue(String key) {
            return null;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }
    }

    @Test
    public void testGetName() {
        DummyFactory dummyFactory = new DummyFactory();
        TestConfigSource source = new TestConfigSource(dummyFactory);

        String expectedName = DummyFactory.class.getName();
        String actualName = source.getName();

        assertEquals("ConfigurableConfigSource#getName() should return the factory class name",
                expectedName, actualName);
    }
}
