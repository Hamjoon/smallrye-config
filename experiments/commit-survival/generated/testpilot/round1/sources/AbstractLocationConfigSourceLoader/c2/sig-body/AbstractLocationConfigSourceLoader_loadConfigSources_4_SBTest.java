package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_loadConfigSources_4_SBTest {

    /**
     * Concrete subclass that exposes the protected {@code loadConfigSources(String[],int)} method
     * and provides a deterministic implementation of the abstract {@code loadConfigSources(String,int)}.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {
        // expose the protected method for the test
        List<ConfigSource> publicLoad(String[] locations, int ordinal) {
            return super.loadConfigSources(locations, ordinal);
        }

        // concrete implementation used by the protected method under test
        @Override
        protected List<ConfigSource> loadConfigSources(String location, int ordinal) {
            ConfigSource cs = new ConfigSource() {
                @Override
                public Map<String, String> getProperties() {
                    return Collections.emptyMap();
                }

                @Override
                public String getValue(String key) {
                    return null;
                }

                @Override
                public String getName() {
                    return "source-" + location;
                }

                @Override
                public int getOrdinal() {
                    return ordinal;
                }
            };
            return Collections.singletonList(cs);
        }
    }

    @Test
    public void testLoadConfigSources() {
        TestLoader loader = new TestLoader();

        String[] locations = new String[] { "locA", "locB" };
        int ordinal = 250;

        List<ConfigSource> sources = loader.publicLoad(locations, ordinal);

        // Verify that we got a ConfigSource for each location
        assertEquals("Expected one ConfigSource per location", locations.length, sources.size());

        // Verify the content of each ConfigSource
        for (int i = 0; i < locations.length; i++) {
            ConfigSource cs = sources.get(i);
            assertEquals("source-" + locations[i], cs.getName());
            assertEquals(ordinal, cs.getOrdinal());
        }
    }
}
