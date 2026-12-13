package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSource;
import io.smallrye.config.ConfigSourceContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests the default implementation of {@link ConfigurableConfigSource#getConfigSources(ConfigSourceContext)}.
 * The default contract is to return a list containing the source itself.
 */
public class ConfigurableConfigSource_getConfigSources_7_STest {

    // Minimal concrete implementation of ConfigurableConfigSource for testing.
    private static class DummyConfigSource implements ConfigurableConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> props;

        DummyConfigSource(String name, int ordinal, Map<String, String> props) {
            this.name = name;
            this.ordinal = ordinal;
            this.props = props;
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
        public String getValue(String key) {
            return props.get(key);
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(props);
        }
    }

    @Test
    public void testGetConfigSources() {
        // Arrange: create a dummy source and a mock context (the context is not used by the default method)
        Map<String, String> data = new HashMap<>();
        data.put("foo", "bar");
        DummyConfigSource source = new DummyConfigSource("dummy", 100, data);
        ConfigSourceContext mockContext = Mockito.mock(ConfigSourceContext.class);

        // Act: invoke the default method
        List<ConfigSource> result = source.getConfigSources(mockContext);

        // Assert: the result must be a list of size 1 containing the original source instance
        assertNotNull("Result list must not be null", result);
        assertEquals("Result list must contain exactly one element", 1, result.size());
        assertSame("The element in the list must be the source itself", source, result.get(0));
    }
}
