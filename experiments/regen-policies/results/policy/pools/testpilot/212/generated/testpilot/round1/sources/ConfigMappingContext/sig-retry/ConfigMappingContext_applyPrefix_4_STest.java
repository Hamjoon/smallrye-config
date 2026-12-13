package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConfigMappingContext_applyPrefix_4_STest {

    @Test
    public void testApplyPrefix() throws Exception {
        // ---- Scenario 1: initial prefix is null, apply a new prefix
        SmallRyeConfig configMock1 = Mockito.mock(SmallRyeConfig.class);
        SmallRyeConfigBuilder.MappingBuilder builderMock1 = Mockito.mock(SmallRyeConfigBuilder.MappingBuilder.class);

        ConfigMappingContext ctx1 = new ConfigMappingContext(configMock1, builderMock1);
        ctx1.applyPrefix("my.prefix");

        Field prefixField = ConfigMappingContext.class.getDeclaredField("prefix");
        prefixField.setAccessible(true);
        String resultingPrefix1 = (String) prefixField.get(ctx1);
        assertEquals("my.prefix", resultingPrefix1);

        // ---- Scenario 2: initial prefix is already set, apply an additional prefix
        SmallRyeConfig configMock2 = Mockito.mock(SmallRyeConfig.class);
        SmallRyeConfigBuilder.MappingBuilder builderMock2 = Mockito.mock(SmallRyeConfigBuilder.MappingBuilder.class);

        ConfigMappingContext ctx2 = new ConfigMappingContext(configMock2, builderMock2);

        // Manually set the initial prefix to simulate a pre‑existing value
        prefixField.set(ctx2, "base");

        ctx2.applyPrefix("sub");

        String resultingPrefix2 = (String) prefixField.get(ctx2);
        // Expected behaviour: the new prefix is concatenated with a dot separator
        assertEquals("base.sub", resultingPrefix2);
    }
}
