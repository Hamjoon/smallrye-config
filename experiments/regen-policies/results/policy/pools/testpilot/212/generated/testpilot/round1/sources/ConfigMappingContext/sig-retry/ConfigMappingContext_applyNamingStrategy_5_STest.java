package io.smallrye.config;

import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConfigMappingContext_applyNamingStrategy_5_STest {

    @Test
    public void testApplyNamingStrategy() throws Exception {
        // Build a minimal configuration – the actual sources are irrelevant for this test
        SmallRyeConfig config = new SmallRyeConfigBuilder().addDefaultSources().build();

        // Create the context that we are going to exercise.
        // The constructor of ConfigMappingContext requires a SmallRyeConfig and a MappingBuilder.
        // For the purpose of this test the MappingBuilder is not used, so we can safely pass null.
        ConfigMappingContext context = new ConfigMappingContext(config, null);

        // Apply a non‑default naming strategy
        context.applyNamingStrategy(NamingStrategy.SNAKE_CASE);

        // Verify that the internal state of the context reflects the change.
        // The field name used by ConfigMappingContext for the strategy is "namingStrategy".
        Field namingStrategyField = ConfigMappingContext.class.getDeclaredField("namingStrategy");
        namingStrategyField.setAccessible(true);
        Object actualStrategy = namingStrategyField.get(context);

        assertEquals("The naming strategy should be set to SNAKE_CASE",
                NamingStrategy.SNAKE_CASE, actualStrategy);
    }
}
