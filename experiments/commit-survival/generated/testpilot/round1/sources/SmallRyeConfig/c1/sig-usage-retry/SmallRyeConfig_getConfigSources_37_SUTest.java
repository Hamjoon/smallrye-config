package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_getConfigSources_37_SUTest {

    // Simple ConfigSource implementation used for the test
    static class MyConfigSource implements ConfigSource {
        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public String getName() {
            return "my-config-source";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

    @Test
    public void testGetConfigSources() {
        // Arrange: create a SmallRyeConfig with a custom ConfigSource instance
        MyConfigSource mySource = new MyConfigSource();
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(mySource)
                .build();

        // Act: retrieve config sources of the custom type
        Iterable<ConfigSource> result = config.getConfigSources(MyConfigSource.class);

        // Assert: the iterable contains exactly the instance we added
        assertThat("Result should not be null", result, notNullValue());
        assertThat("Result should contain exactly one element", result, iterableWithSize(1));

        Iterator<ConfigSource> iterator = result.iterator();
        assertThat("Iterator should have a next element", iterator.hasNext(), is(true));
        ConfigSource retrieved = iterator.next();
        assertThat("Retrieved ConfigSource should be the same instance we added", retrieved, sameInstance(mySource));
        assertThat("No further elements should be present", iterator.hasNext(), is(false));

        // Additional check: asking for a type that is not present yields an empty iterable
        Iterable<ConfigSource> emptyResult = config.getConfigSources(String.class);
        assertThat("Result for unknown type should be empty", emptyResult, iterableWithSize(0));
    }
}
