package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMappingDefaults_35_SBTest {

    @Test
    public void testWithMappingDefaults() throws Exception {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the private MappingsBuilder instance inside the builder
        java.lang.reflect.Field mappingsBuilderField = SmallRyeConfigBuilder.class
                .getDeclaredField("mappingsBuilder");
        mappingsBuilderField.setAccessible(true);
        Object mappingsBuilder = mappingsBuilderField.get(builder);
        assertNotNull("MappingsBuilder should not be null", mappingsBuilder);

        // The MappingsBuilder holds a private field that stores the defaults builder.
        // Its name in the current SmallRyeConfigBuilder source is "defaultsBuilder".
        java.lang.reflect.Field defaultsBuilderField = mappingsBuilder.getClass()
                .getDeclaredField("defaultsBuilder");
        defaultsBuilderField.setAccessible(true);

        // --------------------------------------------------------------------
        // 1) mappingDefaults = true  → the builder itself should be registered
        // --------------------------------------------------------------------
        builder.withMappingDefaults(true);
        Object registeredTrue = defaultsBuilderField.get(mappingsBuilder);
        assertSame("When mappingDefaults is true, the builder should be registered as defaults",
                builder, registeredTrue);

        // --------------------------------------------------------------------
        // 2) mappingDefaults = false → the defaults should be cleared (null)
        // --------------------------------------------------------------------
        builder.withMappingDefaults(false);
        Object registeredFalse = defaultsBuilderField.get(mappingsBuilder);
        assertNull("When mappingDefaults is false, the defaults should be cleared (null)",
                registeredFalse);
    }
}
