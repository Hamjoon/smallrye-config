package io.smallrye.config;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link ConfigurableConfigSource#getConfigSources(ConfigSourceContext)}.
 */
public class ConfigurableConfigSource_getConfigSources_7_STest {

    @Test
    public void testGetConfigSources() {
        // ------------------------------------------------------------
        // Arrange – a mock ConfigSourceContext and a minimal concrete
        // ConfigurableConfigSource implementation.
        // ------------------------------------------------------------
        ConfigSourceContext mockContext = Mockito.mock(ConfigSourceContext.class);
        // The context is not expected to be used by the default implementation,
        // but we stub a harmless method just in case.
        Mockito.when(mockContext.getConfigSources()).thenReturn(Collections.emptyList());

        ConfigurableConfigSource source = new ConfigurableConfigSource() {
            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return new HashSet<>(Collections.singleton("my.prop"));
            }

            @Override
            public String getValue(String propertyName) {
                return "my.prop".equals(propertyName) ? "value" : null;
            }

            @Override
            public String getValue(String propertyName, String defaultValue) {
                String v = getValue(propertyName);
                return v != null ? v : defaultValue;
            }
        };

        // ------------------------------------------------------------
        // Act – invoke the method under test.
        // ------------------------------------------------------------
        List<ConfigSource> result = source.getConfigSources(mockContext);

        // ------------------------------------------------------------
        // Assert – the contract of ConfigurableConfigSource#getConfigSources
        // is that it returns a non‑null list containing at least the source
        // itself.  The list should be immutable (as per the typical
        // implementation) and have size 1 for this minimal case.
        // ------------------------------------------------------------
        assertNotNull("Resulting list must not be null", result);
        assertThat("Resulting list should contain exactly one element", result, hasSize(1));
        assertSame("The element in the list should be the source itself", source, result.get(0));

        // Verify that the context was not used to fetch other sources.
        Mockito.verify(mockContext, Mockito.never()).getConfigSources();
    }
}
