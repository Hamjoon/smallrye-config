package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.ConfigException;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withValidateUnknown_34_STest {

    @Test
    public void testWithValidateUnknown() {
        // a config source that contains a single property "my.prop"
        ConfigSource source = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.prop", "value");

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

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
                return props.keySet();
            }
        };

        // -----------------------------------------------------------------
        // 1. validateUnknown = true  → building must fail because the
        //    property is not known to any config class.
        // -----------------------------------------------------------------
        SmallRyeConfigBuilder builderValidate = new SmallRyeConfigBuilder()
                .withValidateUnknown(true)
                .withSources(source);

        try {
            builderValidate.build();
            fail("Expected ConfigException because unknown properties should be validated");
        } catch (ConfigException expected) {
            // The message is produced by ConfigMessages.msg.  We only assert that it
            // mentions the unknown key to be safe against localisation changes.
            assertTrue("Exception message should contain the unknown property name",
                    expected.getMessage().contains("my.prop"));
        }

        // -----------------------------------------------------------------
        // 2. validateUnknown = false → building must succeed and the value
        //    must be accessible.
        // -----------------------------------------------------------------
        SmallRyeConfigBuilder builderNoValidate = new SmallRyeConfigBuilder()
                .withValidateUnknown(false)
                .withSources(source);

        SmallRyeConfig config = builderNoValidate.build();
        assertNotNull("Config should be built when validation is disabled", config);
        assertEquals("value", config.getValue("my.prop", String.class));
    }
}
