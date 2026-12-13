package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMappingDefaults_35_STest {

    @Test
    public void testWithMappingDefaults() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Enable mapping defaults and verify the internal flag is true
        builder.withMappingDefaults(true);
        Field mappingDefaultsField = SmallRyeConfigBuilder.class.getDeclaredField("mappingDefaults");
        mappingDefaultsField.setAccessible(true);
        assertTrue("Mapping defaults should be enabled after withMappingDefaults(true)",
                (Boolean) mappingDefaultsField.get(builder));

        // Disable mapping defaults and verify the internal flag is false
        builder.withMappingDefaults(false);
        assertFalse("Mapping defaults should be disabled after withMappingDefaults(false)",
                (Boolean) mappingDefaultsField.get(builder));
    }
}
