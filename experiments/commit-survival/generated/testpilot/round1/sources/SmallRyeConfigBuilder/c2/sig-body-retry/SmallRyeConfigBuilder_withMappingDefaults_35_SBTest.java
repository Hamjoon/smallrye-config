package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.mapping.ConfigMappingDefaultsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMappingDefaults_35_SBTest {

    @Test
    public void testWithMappingDefaults() throws Exception {
        // --------------------------------------------------------------------
        // 1) Set‑up: create a fresh builder and obtain the internal
        //    MappingsBuilder instance via reflection.
        // --------------------------------------------------------------------
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        Field mappingsBuilderField = SmallRyeConfigBuilder.class
                .getDeclaredField("mappingsBuilder");
        mappingsBuilderField.setAccessible(true);
        Object mappingsBuilder = mappingsBuilderField.get(builder);
        assertNotNull("MappingsBuilder should not be null", mappingsBuilder);

        // --------------------------------------------------------------------
        // 2) Locate the field that holds the defaults builder.
        //    The exact name of the field changed between versions, so we
        //    discover it by type (ConfigMappingDefaultsBuilder) instead of
        //    by hard‑coded name.
        // --------------------------------------------------------------------
        Field defaultsBuilderField = null;
        for (Field f : mappingsBuilder.getClass().getDeclaredFields()) {
            if (ConfigMappingDefaultsBuilder.class.isAssignableFrom(f.getType())) {
                defaultsBuilderField = f;
                break;
            }
        }
        assertNotNull("Could not locate the defaults builder field inside MappingsBuilder", defaultsBuilderField);
        defaultsBuilderField.setAccessible(true);

        // --------------------------------------------------------------------
        // 3) mappingDefaults = true → the builder itself should be registered
        // --------------------------------------------------------------------
        builder.withMappingDefaults(true);
        Object registeredTrue = defaultsBuilderField.get(mappingsBuilder);
        assertSame(
                "When mappingDefaults is true, the builder should be registered as defaults",
                builder,
                registeredTrue
        );

        // --------------------------------------------------------------------
        // 4) mappingDefaults = false → the defaults should be cleared (null)
        // --------------------------------------------------------------------
        builder.withMappingDefaults(false);
        Object registeredFalse = defaultsBuilderField.get(mappingsBuilder);
        assertNull(
                "When mappingDefaults is false, the defaults should be cleared (null)",
                registeredFalse
        );
    }
}
