package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigSources;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

/**
 * Tests {@link SmallRyeConfigSources#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class SmallRyeConfigSources_getValue_1_STest {

    @Test
    public void testGetValue() {
        // ----- Arrange -------------------------------------------------------
        // Mock a ConfigSource that returns a known value for a given property name.
        ConfigSource mockSource = Mockito.mock(ConfigSource.class);
        Mockito.when(mockSource.getValue("my.prop")).thenReturn("myValue");
        Mockito.when(mockSource.getOrdinal()).thenReturn(300);
        Mockito.when(mockSource.getName()).thenReturn("mock-source");

        // Wrap the mock source with a priority (the constructor only needs the ConfigSource;
        // the priority is derived from the source's ordinal internally).
        SmallRyeConfig.ConfigSourceWithPriority sourceWithPriority =
                new SmallRyeConfig.ConfigSourceWithPriority(mockSource);

        // Build the SmallRyeConfigSources instance containing the single source.
        // The second argument disables the addition of discovered/default sources.
        List<SmallRyeConfig.ConfigSourceWithPriority> sources = Collections.singletonList(sourceWithPriority);
        SmallRyeConfigSources configSources = new SmallRyeConfigSources(sources, false);

        // Mock the interceptor context – it is not used by the implementation under test,
        // but the method signature requires a non‑null value.
        ConfigSourceInterceptorContext mockContext = Mockito.mock(ConfigSourceInterceptorContext.class);

        // ----- Act -----------------------------------------------------------
        ConfigValue result = configSources.getValue(mockContext, "my.prop");

        // ----- Assert --------------------------------------------------------
        assertNotNull("ConfigValue should not be null", result);
        assertThat(result.getName(), is("my.prop"));
        assertThat(result.getValue(), is("myValue"));
        assertThat(result.getSourceName(), is("mock-source"));
        // The ConfigValue should be marked as present (i.e., not a default value).
        assertTrue("ConfigValue should be present", result.getValue() != null);
    }
}
