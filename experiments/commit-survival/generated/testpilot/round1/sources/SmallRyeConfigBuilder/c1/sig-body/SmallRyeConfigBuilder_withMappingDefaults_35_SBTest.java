package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfigBuilder#withMappingDefaults(boolean)}.
 *
 * The method delegates to {@code mappingsBuilder.registerDefaults(...)}.
 * We replace the internal {@code mappingsBuilder} with a Mockito mock and verify
 * that the correct argument (the builder itself when {@code true}, {@code null}
 * when {@code false}) is passed.
 */
public class SmallRyeConfigBuilder_withMappingDefaults_35_SBTest {

    @Test
    public void testWithMappingDefaults() throws Exception {
        // Create a builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Obtain the private inner class SmallRyeConfigBuilder$MappingsBuilder
        Class<?> mappingsBuilderClass = Class.forName(
                "io.smallrye.config.SmallRyeConfigBuilder$MappingsBuilder");

        // Create a Mockito mock for that inner class
        Object mockMappingsBuilder = mock(mappingsBuilderClass);

        // Replace the private field 'mappingsBuilder' with our mock
        Field field = SmallRyeConfigBuilder.class.getDeclaredField("mappingsBuilder");
        field.setAccessible(true);
        field.set(builder, mockMappingsBuilder);

        // -----------------------------------------------------------------
        // 1. mappingDefaults = true  →  registerDefaults(this) should be called
        // -----------------------------------------------------------------
        builder.withMappingDefaults(true);
        // Verify that registerDefaults was invoked with the builder instance
        verify(mockMappingsBuilder, times(1)).registerDefaults(builder);

        // Reset the mock to verify the next call independently
        reset(mockMappingsBuilder);

        // -----------------------------------------------------------------
        // 2. mappingDefaults = false →  registerDefaults(null) should be called
        // -----------------------------------------------------------------
        builder.withMappingDefaults(false);
        // Verify that registerDefaults was invoked with a null argument
        verify(mockMappingsBuilder, times(1)).registerDefaults(isNull());
    }
}
