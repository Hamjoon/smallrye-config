package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.mapping.MappingConfigBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests for {@link SmallRyeConfigBuilder#withMappingIgnore(String)}.
 */
public class SmallRyeConfigBuilder_withMappingIgnore_33_SBTest {

    @Test
    public void testWithMappingIgnore() throws Exception {
        // Create a real builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Create a mock for the internal MappingConfigBuilder
        MappingConfigBuilder mockMappingsBuilder = Mockito.mock(MappingConfigBuilder.class);

        // Replace the private field "mappingsBuilder" with our mock
        Field mappingsBuilderField = SmallRyeConfigBuilder.class.getDeclaredField("mappingsBuilder");
        mappingsBuilderField.setAccessible(true);
        mappingsBuilderField.set(builder, mockMappingsBuilder);

        // The path we want to ignore
        String ignoredPath = "my.custom.path";

        // Call the method under test
        SmallRyeConfigBuilder returned = builder.withMappingIgnore(ignoredPath);

        // Verify fluent API (the same instance is returned)
        assertSame("withMappingIgnore should return the same builder instance", builder, returned);

        // Verify that the internal MappingConfigBuilder received the ignored path
        verify(mockMappingsBuilder, times(1)).ignoredPath(ignoredPath);
    }
}
