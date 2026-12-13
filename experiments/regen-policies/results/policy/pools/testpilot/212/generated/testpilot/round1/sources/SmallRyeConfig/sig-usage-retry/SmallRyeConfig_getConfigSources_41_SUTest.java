package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.PropertiesConfigSource;
import org.eclipse.microprofile.config.ConfigMapping;   // fixed import
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItem;

/**
 * Tests for {@link SmallRyeConfig#getConfigSources(Class)}.
 */
public class SmallRyeConfig_getConfigSources_41_SUTest {

    @ConfigMapping(prefix = "my")
    interface MyConfig {
        String prop();
    }

    @Test
    public void testGetConfigSources() {
        // Prepare a simple map‑backed config source
        Map<String, String> values = new HashMap<>();
        values.put("my.prop", "value");
        PropertiesConfigSource source = new PropertiesConfigSource(values, 100);

        // Build the SmallRyeConfig with the source and the mapping type
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .withMapping(MyConfig.class)
                .build();

        // Retrieve the config sources that contributed to the mapping type
        Iterable<ConfigSource> iterable = config.getConfigSources(MyConfig.class);
        List<ConfigSource> list = new ArrayList<>();
        iterable.forEach(list::add);

        // Verify that the source we added is present in the returned collection
        assertThat(list, hasItem(source));
    }
}
