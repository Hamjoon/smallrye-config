package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link SmallRyeConfig#getConfigSources(Class)}.
 */
public class SmallRyeConfig_getConfigSources_37_SBTest {

    /**
     * Verifies that {@code getConfigSources(Class)} returns only the config sources whose
     * runtime type is assignable to the supplied class.
     */
    @Test
    public void testGetConfigSources() {
        // --------------------------------------------------------------------
        // Arrange – create a config with three sources:
        //   1. DummyConfigSource (base type)
        //   2. AnotherDummyConfigSource (different base type)
        //   3. SubConfigSource (sub‑class of DummyConfigSource)
        // --------------------------------------------------------------------
        DummyConfigSource sourceA = new DummyConfigSource("sourceA");
        AnotherDummyConfigSource sourceB = new AnotherDummyConfigSource("sourceB");
        SubConfigSource sourceC = new SubConfigSource("sourceC");

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(sourceA, sourceB, sourceC)
                .build();

        // --------------------------------------------------------------------
        // Act – query the config for sources of various types
        // --------------------------------------------------------------------
        Iterable<ConfigSource> allDummy = config.getConfigSources(DummyConfigSource.class);
        Iterable<ConfigSource> allSub = config.getConfigSources(SubConfigSource.class);
        Iterable<ConfigSource> allAnother = config.getConfigSources(AnotherDummyConfigSource.class);

        // --------------------------------------------------------------------
        // Assert – verify the returned collections contain the expected elements
        // --------------------------------------------------------------------
        // 1. Asking for DummyConfigSource should return both sourceA (exact) and sourceC (sub‑class)
        assertThat("Number of DummyConfigSource instances", toList(allDummy).size(), is(2));
        assertThat(toList(allDummy), containsInAnyOrder(sourceA, sourceC));

        // 2. Asking for SubConfigSource should return only sourceC
        assertThat("Number of SubConfigSource instances", toList(allSub).size(), is(1));
        assertThat(toList(allSub), contains(sourceC));

        // 3. Asking for AnotherDummyConfigSource should return only sourceB
        assertThat("Number of AnotherDummyConfigSource instances", toList(allAnother).size(), is(1));
        assertThat(toList(allAnother), contains(sourceB));
    }

    // ------------------------------------------------------------------------
    // Helper – convert an Iterable to a java.util.List for easier assertions
    // ------------------------------------------------------------------------
    private static java.util.List<ConfigSource> toList(Iterable<ConfigSource> iterable) {
        java.util.List<ConfigSource> list = new java.util.ArrayList<>();
        iterable.forEach(list::add);
        return list;
    }

    // ------------------------------------------------------------------------
    // Minimal ConfigSource implementations used by the test
    // ------------------------------------------------------------------------
    static class DummyConfigSource implements ConfigSource {
        private final String name;

        DummyConfigSource(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return 100;
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public java.util.Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String toString() {
            return "DummyConfigSource{" + name + '}';
        }
    }

    static class SubConfigSource extends DummyConfigSource {
        SubConfigSource(String name) {
            super(name);
        }

        @Override
        public String toString() {
            return "SubConfigSource{" + getName() + '}';
        }
    }

    static class AnotherDummyConfigSource implements ConfigSource {
        private final String name;

        AnotherDummyConfigSource(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return 200;
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public java.util.Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String toString() {
            return "AnotherDummyConfigSource{" + name + '}';
        }
    }
}
