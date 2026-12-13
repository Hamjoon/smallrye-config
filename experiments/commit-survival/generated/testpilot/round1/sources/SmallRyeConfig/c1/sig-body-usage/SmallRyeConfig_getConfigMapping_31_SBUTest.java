package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigMapping_31_SBUTest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String hello();
    }

    @Test
    public void testGetConfigMapping() {
        // Build a SmallRyeConfig instance with a single property that matches the mapping prefix
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addKeyValue("my.hello", "world")
                .build();

        // Retrieve the config mapping for the annotated interface
        MyConfig mapping = config.getConfigMapping(MyConfig.class);

        // Verify that the mapping correctly resolves the property value
        assertNotNull("Mapping should not be null", mapping);
        assertEquals("world", mapping.hello());
    }
}
