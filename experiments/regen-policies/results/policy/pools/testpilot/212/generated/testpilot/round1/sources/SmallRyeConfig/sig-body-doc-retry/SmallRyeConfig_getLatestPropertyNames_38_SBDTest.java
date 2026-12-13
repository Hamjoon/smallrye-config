package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_getLatestPropertyNames_38_SBDTest {

    /**
     * A mutable {@link ConfigSource} that allows its underlying map to be changed after the
     * {@link SmallRyeConfig} instance has been built. This lets us verify that
     * {@code SmallRyeConfig#getLatestPropertyNames()} returns a *fresh* view of the property
     * names each time it is called.
     */
    private static class MutableConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties = new HashMap<>();

        MutableConfigSource(String name, int ordinal, Map<String, String> initial) {
            this.name = name;
            this.ordinal = ordinal;
            this.properties.putAll(initial);
        }

        @Override
        public Map<String, String> getProperties() {
            // Return the live map so modifications are visible to the config.
            return properties;
        }

        @Override
        public String getValue(String propertyName) {
            return properties.get(propertyName);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public Set<String> getPropertyNames() {
            // Return an unmodifiable view to avoid accidental external mutation.
            return Collections.unmodifiableSet(properties.keySet());
        }
    }

    @Test
    public void testGetLatestPropertyNames() {
        // 1. Create a mutable config source with a single property.
        Map<String, String> initial = Collections.singletonMap("foo", "bar");
        MutableConfigSource mutableSource = new MutableConfigSource("mutable", 100, initial);

        // 2. Build a SmallRyeConfig that uses this source.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource((ConfigSource) mutableSource) // explicit cast for older builder signatures
                .build();

        // 3. Verify the initial set of property names contains only "foo".
        Iterable<String> firstNames = config.getLatestPropertyNames();
        assertThat(firstNames, iterableWithSize(1));
        assertThat(firstNames, hasItem("foo"));

        // 4. Mutate the underlying source by adding a new property.
        mutableSource.getProperties().put("baz", "qux");

        // 5. Retrieve the property names again and verify the new key appears.
        Iterable<String> secondNames = config.getLatestPropertyNames();
        // The iterable should now contain both "foo" and "baz".
        assertThat(secondNames, hasItems("foo", "baz"));
        // Ensure that the iterable reflects the updated size (at least 2 entries).
        assertThat(secondNames, iterableWithSize(greaterThanOrEqualTo(2)));
    }
}
