package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.ConfigException;
import org.eclipse.microprofile.config.inject.ConfigMapping;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Properties;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests for {@link SmallRyeConfigBuilder#withValidateUnknown(boolean)}.
 */
public class SmallRyeConfigBuilder_withValidateUnknown_38_SDTest {

    @ConfigMapping(prefix = "")
    public interface MyConfig {
        String myProp();
    }

    @Test
    public void testWithValidateUnknown() {
        // Prepare a config source that contains a known property (my.prop) and an unknown one (unknown.prop)
        Properties props = new Properties();
        props.put("my.prop", "hello");
        props.put("unknown.prop", "oops");
        ConfigSource source = new io.smallrye.config.PropertiesConfigSource(props, "test-source");

        // -----------------------------------------------------------------
        // 1. Validation enabled (default) – building the config must fail
        // -----------------------------------------------------------------
        SmallRyeConfigBuilder builderWithValidation = new SmallRyeConfigBuilder()
                .withSources(source)
                .withMapping(MyConfig.class)
                .withValidateUnknown(true); // explicitly enable validation

        try {
            builderWithValidation.build();
            fail("Expected ConfigException because of an unknown configuration property");
        } catch (ConfigException e) {
            // The exception message should mention the unknown property
            assertThat(e.getMessage(), containsString("unknown.prop"));
        }

        // -----------------------------------------------------------------
        // 2. Validation disabled – building the config should succeed and the
        //    known property must be accessible via the config mapping
        // -----------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .withMapping(MyConfig.class)
                .withValidateUnknown(false) // disable validation
                .build();

        MyConfig myConfig = config.getConfigMapping(MyConfig.class);
        assertNotNull("Config mapping should be available when validation is disabled", myConfig);
        assertEquals("hello", myConfig.myProp());
    }
}
