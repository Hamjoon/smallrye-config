package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingContext#applyRootPath(String)}.
 *
 * The method is expected to prepend the configured root path (if any) to the supplied
 * property name, using a dot as separator.  If the root path is {@code null} or empty,
 * the original property name should be returned unchanged.
 */
public class ConfigMappingContext_applyRootPath_6_STest {

    @Test
    public void testApplyRootPath() {
        // --------------------------------------------------------------------
        // 1. No root path (null) – the input should be returned unchanged.
        // --------------------------------------------------------------------
        ConfigMappingInterface dummyMapping = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingContext ctxNoRoot = new ConfigMappingContext(dummyMapping,
                ConfigMapping.NamingStrategy.KEBAB_CASE, null);
        assertEquals("my.prop", ctxNoRoot.applyRootPath("my.prop"));

        // --------------------------------------------------------------------
        // 2. Empty root path – the input should also be returned unchanged.
        // --------------------------------------------------------------------
        ConfigMappingContext ctxEmptyRoot = new ConfigMappingContext(dummyMapping,
                ConfigMapping.NamingStrategy.KEBAB_CASE, "");
        assertEquals("my.prop", ctxEmptyRoot.applyRootPath("my.prop"));

        // --------------------------------------------------------------------
        // 3. Normal root path – should be concatenated with a dot.
        // --------------------------------------------------------------------
        ConfigMappingContext ctxRoot = new ConfigMappingContext(dummyMapping,
                ConfigMapping.NamingStrategy.KEBAB_CASE, "my.root");
        assertEquals("my.root.my.prop", ctxRoot.applyRootPath("my.prop"));

        // --------------------------------------------------------------------
        // 4. Root path already ends with a dot – method must not add a second dot.
        // --------------------------------------------------------------------
        ConfigMappingContext ctxTrailingDot = new ConfigMappingContext(dummyMapping,
                ConfigMapping.NamingStrategy.KEBAB_CASE, "my.root.");
        assertEquals("my.root.my.prop", ctxTrailingDot.applyRootPath("my.prop"));

        // --------------------------------------------------------------------
        // 5. Property name already starts with a dot – method must avoid duplicate dot.
        // --------------------------------------------------------------------
        ConfigMappingContext ctxRoot2 = new ConfigMappingContext(dummyMapping,
                ConfigMapping.NamingStrategy.KEBAB_CASE, "my.root");
        assertEquals("my.root.my.prop", ctxRoot2.applyRootPath(".my.prop"));
    }
}
