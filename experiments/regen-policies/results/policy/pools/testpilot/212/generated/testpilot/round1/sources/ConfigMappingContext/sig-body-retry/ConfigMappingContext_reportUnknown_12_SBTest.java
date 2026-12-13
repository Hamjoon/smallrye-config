package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigValidationException.Problem;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingContext_reportUnknown_12_SBTest {

    @Test
    public void testReportUnknown() throws Exception {
        // -----------------------------------------------------------------
        // Mock Config and ConfigValue
        // -----------------------------------------------------------------
        Config config = Mockito.mock(Config.class);
        ConfigValue unknownValue = Mockito.mock(ConfigValue.class);
        ConfigValue ignoredValue = Mockito.mock(ConfigValue.class);
        ConfigValue envValue = Mockito.mock(ConfigValue.class);

        // property names that the config knows about
        Set<String> propertyNames = new HashSet<>(Arrays.asList(
                "my.prefix.prop",   // used property (should be ignored)
                "unknown.prop",    // unknown – should generate a problem
                "ignored.prop",    // ignored by exact match
                "ignored.something", // ignored by prefix match
                "env.prop"         // ignored because source name starts with EnvConfigSource.NAME
        ));
        Mockito.when(config.getPropertyNames()).thenReturn(propertyNames);

        // usedProperties – only the mapped property is considered used
        Set<String> usedProperties = new HashSet<>(Collections.singletonList("my.prefix.prop"));

        // ConfigValue stubs
        Mockito.when(unknownValue.getSourceName()).thenReturn(null);
        Mockito.when(unknownValue.getLocation()).thenReturn("unknown-location");
        Mockito.when(config.getConfigValue("unknown.prop")).thenReturn(unknownValue);

        Mockito.when(ignoredValue.getSourceName()).thenReturn(null);
        Mockito.when(ignoredValue.getLocation()).thenReturn("ignored-location");
        Mockito.when(config.getConfigValue("ignored.prop")).thenReturn(ignoredValue);
        Mockito.when(config.getConfigValue("ignored.something")).thenReturn(ignoredValue);

        // Simulate an environment source – EnvConfigSource.NAME is "ENV"
        Mockito.when(envValue.getSourceName()).thenReturn("ENV");
        Mockito.when(envValue.getLocation()).thenReturn("env-location");
        Mockito.when(config.getConfigValue("env.prop")).thenReturn(envValue);

        // -----------------------------------------------------------------
        // Prepare mappings – the context only cares about the inner map keys
        // -----------------------------------------------------------------
        Map<String, Map<String, Object>> mappings = new HashMap<>();
        Map<String, Object> inner = new HashMap<>();
        // The key "my.prefix" represents a root prefix that the mapping knows about
        inner.put("my.prefix", new Object());
        mappings.put("dummy", inner);

        // -----------------------------------------------------------------
        // Prepare the problem collector that the context will fill
        // -----------------------------------------------------------------
        List<Problem> problems = new ArrayList<>();

        // -----------------------------------------------------------------
        // Instantiate ConfigMappingContext via reflection (its constructor is package‑private)
        // -----------------------------------------------------------------
        Constructor<ConfigMappingContext> ctor = ConfigMappingContext.class
                .getDeclaredConstructor(Config.class,
                                         Map.class,
                                         Set.class,
                                         List.class);
        ctor.setAccessible(true);
        ConfigMappingContext context = ctor.newInstance(config, mappings, usedProperties, problems);

        // -----------------------------------------------------------------
        // Define ignored paths – an exact property and a prefix wildcard
        // -----------------------------------------------------------------
        Set<String> ignoredPaths = new HashSet<>(Arrays.asList(
                "ignored.prop",   // exact match
                "ignored.**"      // prefix match
        ));

        // -----------------------------------------------------------------
        // Invoke the method under test
        // -----------------------------------------------------------------
        context.reportUnknown(ignoredPaths);

        // -----------------------------------------------------------------
        // Verify that only the truly unknown property generated a problem
        // -----------------------------------------------------------------
        assertEquals("Exactly one problem should be reported", 1, problems.size());
        Problem problem = problems.get(0);
        // The problem message should contain the unknown property name
        assertTrue("Problem message should mention the unknown property",
                problem.getMessage().contains("unknown.prop"));
    }
}
