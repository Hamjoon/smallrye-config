package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMappingLoader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConfigMappingContext_applyPrefix_4_STest {

    @Test
    public void testApplyPrefix() throws Exception {
        // ---- Scenario 1: initial prefix is null, apply a new prefix
        ConfigMappingContext ctx1 = new ConfigMappingContext(
                Mockito.mock(ConfigMappingLoader.class), // loader (mocked)
                null,                                   // parent
                null,                                   // initial prefix
                null);                                  // naming strategy (not needed for this test)

        ctx1.applyPrefix("my.prefix");

        Field prefixField = ConfigMappingContext.class.getDeclaredField("prefix");
        prefixField.setAccessible(true);
        String resultingPrefix1 = (String) prefixField.get(ctx1);
        assertEquals("my.prefix", resultingPrefix1);

        // ---- Scenario 2: initial prefix is already set, apply an additional prefix
        ConfigMappingContext ctx2 = new ConfigMappingContext(
                Mockito.mock(ConfigMappingLoader.class),
                null,
                "base",   // initial prefix
                null);

        ctx2.applyPrefix("sub");

        String resultingPrefix2 = (String) prefixField.get(ctx2);
        // Expected behaviour: the new prefix is concatenated with a dot separator
        assertEquals("base.sub", resultingPrefix2);
    }
}
