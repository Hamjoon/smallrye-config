package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigMapping;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link SmallRyeConfigBuilder#withMappingIgnore(String)}.
 */
public class SmallRyeConfigBuilder_withMappingIgnore_37_SDTest {

    @ConfigMapping(prefix = "my")
    interface MyConfig {
        String foo();
    }

    @Test
    public void testWithMappingIgnore() {
        // Prepare a config source that contains an extra property (my.bar) which is not part of the mapping.
        Map<String, String> props = new HashMap<>();
        props.put("my.foo", "hello");
        props.put("my.bar", "ignored");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String name) {
                return props.get(name);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // Build the configuration, telling the builder to ignore the extra path "my.bar".
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withValidateUnknown(true)          // enable strict validation
                .withMappingIgnore("my.bar")        // the path we want to ignore
                .withMapping(MyConfig.class)        // register the mapping
                .withSources(source);               // add our test source

        SmallRyeConfig config = builder.build();

        // The mapping should be usable and return the expected value.
        MyConfig mapping = config.getConfigMapping(MyConfig.class);
        assertEquals("hello", mapping.foo());

        // The ignored property must still be present in the underlying config.
        assertEquals("ignored", config.getValue("my.bar", String.class));
    }
}
