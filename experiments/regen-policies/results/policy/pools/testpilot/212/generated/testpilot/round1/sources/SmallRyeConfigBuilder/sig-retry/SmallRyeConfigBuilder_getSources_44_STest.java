package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Collections;
import java.util.Map;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SmallRyeConfigBuilder_getSources_44_STest {

    @Test
    public void testGetSources() {
        // Create a builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Define two simple ConfigSource implementations
        ConfigSource source1 = new ConfigSource() {
            @Override
            public String getName() {
                return "source1";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }
        };

        ConfigSource source2 = new ConfigSource() {
            @Override
            public String getName() {
                return "source2";
            }

            @Override
            public int getOrdinal() {
                return 200;
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }
        };

        // Register the sources with the builder
        builder.withSources(source1, source2);

        // Retrieve the list of sources from the builder
        List<ConfigSource> sources = builder.getSources();

        // Verify that both sources are present and in the order they were added
        assertEquals("Expected exactly two config sources", 2, sources.size());
        assertThat("Sources should be returned in insertion order", sources, Matchers.contains(source1, source2));

        // Verify that the returned list is unmodifiable
        try {
            sources.add(source1);
            fail("Expected UnsupportedOperationException when modifying the sources list");
        } catch (UnsupportedOperationException expected) {
            // Expected behaviour
        }
    }
}
