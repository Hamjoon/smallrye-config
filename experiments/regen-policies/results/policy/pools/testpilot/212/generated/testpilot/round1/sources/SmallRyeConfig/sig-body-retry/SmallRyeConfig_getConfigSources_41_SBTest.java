package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SmallRyeConfig#getConfigSources(Class)}.
 */
public class SmallRyeConfig_getConfigSources_41_SBTest {

    // Simple ConfigSource implementation used for the test
    static class MyConfigSource implements ConfigSource {
        @Override
        public String getName() {
            return "my";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        // The ConfigSource interface in the version used by the test requires this method.
        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

    // Sub‑class of MyConfigSource – should be returned when querying for MyConfigSource.class
    static class MyOtherConfigSource extends MyConfigSource {
        @Override
        public String getName() {
            return "myOther";
        }
    }

    // Completely unrelated ConfigSource implementation
    static class UnrelatedConfigSource implements ConfigSource {
        @Override
        public String getName() {
            return "unrelated";
        }

        @Override
        public int getOrdinal() {
            return 200;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

    @Test
    public void testGetConfigSources() {
        // Build a SmallRyeConfig containing three distinct ConfigSource instances
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(new MyConfigSource())
                .addConfigSource(new MyOtherConfigSource())
                .addConfigSource(new UnrelatedConfigSource())
                .build();

        // 1. Query for MyConfigSource.class – should return both MyConfigSource and MyOtherConfigSource
        List<ConfigSource> resultForBase = new ArrayList<>();
        config.getConfigSources(MyConfigSource.class).forEach(resultForBase::add);
        assertThat("Expected two config sources assignable to MyConfigSource",
                resultForBase, Matchers.containsInAnyOrder(
                        Matchers.instanceOf(MyConfigSource.class),
                        Matchers.instanceOf(MyOtherConfigSource.class)));
        assertEquals(2, resultForBase.size());

        // 2. Query for MyOtherConfigSource.class – should return only the subclass instance
        List<ConfigSource> resultForSub = new ArrayList<>();
        config.getConfigSources(MyOtherConfigSource.class).forEach(resultForSub::add);
        assertEquals("Expected exactly one config source assignable to MyOtherConfigSource", 1, resultForSub.size());
        assertTrue("Returned config source should be an instance of MyOtherConfigSource",
                resultForSub.get(0) instanceof MyOtherConfigSource);

        // 3. Query for UnrelatedConfigSource.class – should return only that specific source
        List<ConfigSource> resultForUnrelated = new ArrayList<>();
        config.getConfigSources(UnrelatedConfigSource.class).forEach(resultForUnrelated::add);
        assertEquals("Expected exactly one config source assignable to UnrelatedConfigSource", 1, resultForUnrelated.size());
        assertTrue("Returned config source should be an instance of UnrelatedConfigSource",
                resultForUnrelated.get(0) instanceof UnrelatedConfigSource);

        // 4. Query for a type that matches none of the added sources
        List<ConfigSource> resultForNone = new ArrayList<>();
        config.getConfigSources(Object.class).forEach(resultForNone::add);
        assertTrue("Expected no config sources for an unrelated type", resultForNone.isEmpty());
    }
}
