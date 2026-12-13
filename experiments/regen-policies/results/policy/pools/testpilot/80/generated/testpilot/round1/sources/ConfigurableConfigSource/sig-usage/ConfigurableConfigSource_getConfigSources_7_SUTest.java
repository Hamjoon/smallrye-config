package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.junit.Test;

import java.util.Collections;
import java.util.Iterator;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurableConfigSource_getConfigSources_7_SUTest {

    // A minimal ConfigSource implementation used only for the test
    static class DummyConfigSource implements ConfigSource {
        @Override
        public String getName() {
            return "dummy";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }

        @Override
        public java.util.Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String key) {
            return null;
        }
    }

    // A simple ConfigurableConfigSource that always returns a single DummyConfigSource
    static class MyConfigurableConfigSource implements ConfigurableConfigSource {
        @Override
        public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
            return Collections.singletonList(new DummyConfigSource());
        }
    }

    @Test
    public void testGetConfigSources() {
        // Arrange
        ConfigSourceContext mockContext = org.mockito.Mockito.mock(ConfigSourceContext.class);
        ConfigurableConfigSource sut = new MyConfigurableConfigSource();

        // Act
        Iterable<ConfigSource> result = sut.getConfigSources(mockContext);

        // Assert
        assertNotNull("Result should not be null", result);
        // Convert to a collection for easier assertions
        java.util.List<ConfigSource> list = new java.util.ArrayList<>();
        result.forEach(list::add);
        assertThat("Exactly one ConfigSource should be returned", list, hasSize(1));
        assertThat("Returned ConfigSource should be an instance of DummyConfigSource",
                list.get(0), instanceOf(DummyConfigSource.class));
    }
}
