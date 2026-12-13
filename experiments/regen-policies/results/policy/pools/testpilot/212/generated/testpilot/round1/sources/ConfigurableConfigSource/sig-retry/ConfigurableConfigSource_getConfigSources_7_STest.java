package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;

/**
 * Tests for {@link ConfigurableConfigSource#getConfigSources(ConfigSourceContext)}.
 */
public class ConfigurableConfigSource_getConfigSources_7_STest {

    @Test
    public void testGetConfigSources() {
        // Arrange – create a mock ConfigSourceContext
        ConfigSourceContext mockContext = Mockito.mock(ConfigSourceContext.class);

        // A simple ConfigSource implementation used as the expected element in the list
        ConfigSource dummySource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }

            @Override
            public String getValue(String name) {
                return null;
            }

            @Override
            public String getName() {
                return "dummy";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // An anonymous ConfigurableConfigSource that returns the dummy source
        ConfigurableConfigSource configurable = new ConfigurableConfigSource() {
            @Override
            public List<ConfigSource> getConfigSources(ConfigSourceContext ctx) {
                // Verify that the context received is the same mock we passed
                assertSame("Context instance should be the same as the mock", mockContext, ctx);
                return Collections.singletonList(dummySource);
            }

            // Minimal ConfigSource contract implementation required by ConfigurableConfigSource
            @Override
            public String getName() {
                return "configurable";
            }

            @Override
            public int getOrdinal() {
                return 0;
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }

            @Override
            public String getValue(String name) {
                return null;
            }
        };

        // Act – invoke the method under test
        List<ConfigSource> result = configurable.getConfigSources(mockContext);

        // Assert – the result list contains exactly the dummy source
        assertNotNull("Result list must not be null", result);
        assertThat("Result list should contain exactly one element", result, Matchers.hasSize(1));
        assertEquals("The ConfigSource name should match the dummy source", "dummy", result.get(0).getName());
    }
}
