package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValidator;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_discoverValidator_10_STest {

    @Test
    public void testDiscoverValidator() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ConfigValidator validator = builder.discoverValidator();
        assertNull("When no ConfigValidator implementation is present, discoverValidator() should return null", validator);
    }
}
