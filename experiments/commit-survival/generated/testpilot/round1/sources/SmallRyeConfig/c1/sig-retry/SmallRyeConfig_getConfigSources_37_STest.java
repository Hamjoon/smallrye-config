package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigSources_37_STest {

    // Simple ConfigSource implementation used for testing
    static class MyConfigSource implements ConfigSource {
        @Override
        public String getName() {
            return "my-config-source";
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
        public String getValue(String key) {
            return null;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

    // Another ConfigSource implementation (different concrete class)
    static class OtherConfigSource implements ConfigSource {
        @Override
        public String getName() {
            return "other-config-source";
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
        public String getValue(String key) {
            return null;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

    @Test
    public void testGetConfigSources() {
        // Arrange: create two distinct ConfigSource instances and build a SmallRyeConfig with them
        MyConfigSource mySource = new MyConfigSource();
        OtherConfigSource otherSource = new OtherConfigSource();

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mySource, otherSource)
                .build();

        // Act & Assert: request all ConfigSource instances (type ConfigSource.class)
        Iterable<ConfigSource> allSources = config.getConfigSources(ConfigSource.class);
        int total = 0;
        for (ConfigSource cs : allSources) {
            total++;
        }
        assertEquals("There should be exactly two config sources when querying by ConfigSource.class", 2, total);

        // Act & Assert: request only MyConfigSource instances
        Iterable<MyConfigSource> mySources = config.getConfigSources(MyConfigSource.class);
        Iterator<MyConfigSource> iterator = mySources.iterator();

        assertTrue("Iterator should have at least one element for MyConfigSource", iterator.hasNext());
        MyConfigSource found = iterator.next();
        assertSame("The returned ConfigSource must be the MyConfigSource instance we added", mySource, found);
        assertFalse("There should be no further ConfigSource instances of type MyConfigSource", iterator.hasNext());
    }
}
