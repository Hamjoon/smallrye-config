package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMappingDefaults_35_STest {

    @Test
    public void testWithMappingDefaults() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the private field that stores the flag
        Field mappingDefaultsField = SmallRyeConfigBuilder.class.getDeclaredField("mappingDefaults");
        mappingDefaultsField.setAccessible(true);

        // By default the flag should be false
        assertFalse("Default mappingDefaults should be false", (Boolean) mappingDefaultsField.get(builder));

        // Enable mapping defaults and verify the internal state changes
        SmallRyeConfigBuilder returned = builder.withMappingDefaults(true);
        assertSame("withMappingDefaults should return the same builder instance", builder, returned);
        assertTrue("mappingDefaults should be true after enabling", (Boolean) mappingDefaultsField.get(builder));

        // Disable mapping defaults again and verify
        builder.withMappingDefaults(false);
        assertFalse("mappingDefaults should be false after disabling", (Boolean) mappingDefaultsField.get(builder));
    }
}
