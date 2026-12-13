package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link SmallRyeConfigBuilder#withSources(ConfigSourceProvider)}.
 */
public class SmallRyeConfigBuilder_withSources_20_STest {

    @Test
    public void testWithSources() {
        // ----- arrange -------------------------------------------------------
        // a simple ConfigSource that provides a single property
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = new HashMap<String, String>() {{
                put("my.prop", "myValue");
            }};

            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // mock a ConfigSourceProvider that returns the above source
        @SuppressWarnings("unchecked")
        ConfigSourceProvider provider = Mockito.mock(ConfigSourceProvider.class);
        Mockito.when(provider.getConfigSources(Mockito.any(ClassLoader.class)))
               .thenReturn(Collections.singletonList(testSource));

        // ----- act -----------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(provider)
                .build();

        // ----- assert --------------------------------------------------------
        // the property supplied by the test source must be visible in the config
        assertThat(config.getValue("my.prop", String.class), is("myValue"));

        // the provider must have been consulted exactly once
        Mockito.verify(provider, Mockito.times(1))
               .getConfigSources(Mockito.any(ClassLoader.class));
    }
}
