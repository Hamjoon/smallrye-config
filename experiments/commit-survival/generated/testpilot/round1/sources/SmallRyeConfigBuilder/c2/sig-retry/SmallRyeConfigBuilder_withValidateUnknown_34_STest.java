package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.PropertiesConfigSourceProvider;
import io.smallrye.config.ConfigException;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.fail;

/**
 * Tests for {@link SmallRyeConfigBuilder#withValidateUnknown(boolean)}.
 */
public class SmallRyeConfigBuilder_withValidateUnknown_34_STest {

    @Test
    public void testWithValidateUnknown() {
        // A config source that contains a property which is not known to the configuration
        Map<String, String> unknownProps = Collections.singletonMap("unknown.prop", "value");
        PropertiesConfigSourceProvider sourceProvider = new PropertiesConfigSourceProvider(unknownProps);

        // -----------------------------------------------------------------
        // 1. Validation enabled – building the config must fail because of the
        //    unknown property.
        // -----------------------------------------------------------------
        SmallRyeConfigBuilder builderValidate = new SmallRyeConfigBuilder()
                .withValidateUnknown(true)
                .withSources(sourceProvider);

        try {
            builderValidate.build();
            fail("Expected ConfigException due to unknown property when validation is enabled");
        } catch (ConfigException expected) {
            // Expected path – the message should contain the unknown key
            // (the exact wording is not asserted to keep the test robust across versions)
        }

        // -----------------------------------------------------------------
        // 2. Validation disabled – building the config must succeed and the
        //    unknown property should be present in the resulting config.
        // -----------------------------------------------------------------
        SmallRyeConfigBuilder builderNoValidate = new SmallRyeConfigBuilder()
                .withValidateUnknown(false)
                .withSources(sourceProvider);

        SmallRyeConfig config = builderNoValidate.build();

        // The unknown property should be retrievable from the config when validation is off
        String value = config.getValue("unknown.prop", String.class);
        org.junit.Assert.assertEquals("value", value);
    }
}
