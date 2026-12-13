package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.ConfigException;
import io.smallrye.config.ConfigMapping;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link SmallRyeConfigBuilder#withValidateUnknown(boolean)}.
 */
public class SmallRyeConfigBuilder_withValidateUnknown_38_STest {

    @ConfigMapping(prefix = "my")
    interface MyConfig {
        String prop();
    }

    @Test
    public void testWithValidateUnknown() {
        // Prepare a config source that contains one known property and one unknown property
        Map<String, String> props = new HashMap<>();
        props.put("my.prop", "value");
        props.put("unknown.prop", "oops");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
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

        // -----------------------------------------------------------------
        // 1. Validation enabled – building the config must fail because of the
        //    unknown property.
        // -----------------------------------------------------------------
        SmallRyeConfigBuilder builderValidate = new SmallRyeConfigBuilder()
                .withSources(source)
                .withMapping(MyConfig.class)
                .withValidateUnknown(true);

        try {
            builderValidate.build();
            fail("Expected ConfigException due to unknown configuration property");
        } catch (ConfigException e) {
            // The exception message should contain the unknown key.
            assertThat(e.getMessage(), Matchers.containsString("unknown.prop"));
        }

        // -----------------------------------------------------------------
        // 2. Validation disabled – building the config should succeed and the
        //    known property must be accessible via the mapping.
        // -----------------------------------------------------------------
        SmallRyeConfigBuilder builderNoValidate = new SmallRyeConfigBuilder()
                .withSources(source)
                .withMapping(MyConfig.class)
                .withValidateUnknown(false);

        SmallRyeConfig config = builderNoValidate.build();
        MyConfig myConfig = config.getConfigMapping(MyConfig.class);
        assertEquals("value", myConfig.prop());
    }
}
