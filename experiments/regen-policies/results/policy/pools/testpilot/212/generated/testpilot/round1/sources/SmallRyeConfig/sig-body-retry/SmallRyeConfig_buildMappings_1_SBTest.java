package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import org.mockito.Mockito;

/**
 * Tests the {@code SmallRyeConfig#buildMappings(SmallRyeConfigBuilder)} method.
 * The test verifies that when the {@link SmallRyeConfigBuilder.MappingBuilder} is empty,
 * the method returns an empty map without performing any further processing.
 */
public class SmallRyeConfig_buildMappings_1_SBTest {

    @Test
    public void testBuildMappings() {
        // Mock the builder and its MappingBuilder
        SmallRyeConfigBuilder builder = Mockito.mock(SmallRyeConfigBuilder.class);
        SmallRyeConfigBuilder.MappingBuilder mappingsBuilder = Mockito.mock(SmallRyeConfigBuilder.MappingBuilder.class);

        // Configure the mocks: the mappings builder reports that it is empty
        Mockito.when(builder.getMappingsBuilder()).thenReturn(mappingsBuilder);
        Mockito.when(mappingsBuilder.isEmpty()).thenReturn(true);

        // Create the SmallRyeConfig instance using the mocked builder
        SmallRyeConfig config = new SmallRyeConfig(builder);

        // Invoke the method under test
        Map<Class<?>, Map<String, Object>> result = config.buildMappings(builder);

        // Verify that an empty map is returned
        assertNotNull("Result map should not be null", result);
        assertTrue("Result map should be empty when no mappings are defined", result.isEmpty());

        // Verify interactions
        // The implementation calls getMappingsBuilder() twice (once for the null‑check and once for the actual processing),
        // so we allow exactly two invocations.
        Mockito.verify(builder, Mockito.times(2)).getMappingsBuilder();
        Mockito.verify(mappingsBuilder).isEmpty();

        // No other interactions should happen
        Mockito.verifyNoMoreInteractions(mappingsBuilder);
        // Builder may have only the allowed getMappingsBuilder calls
        Mockito.verifyNoMoreInteractions(builder);
    }
}
