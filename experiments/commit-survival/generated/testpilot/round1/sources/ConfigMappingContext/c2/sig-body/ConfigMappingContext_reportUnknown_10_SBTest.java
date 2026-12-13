package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingContext_reportUnknown_10_SBTest {

    @Test
    public void testReportUnknown() throws Exception {
        // ----- Mock Config and ConfigValue -----
        Config config = Mockito.mock(Config.class);
        ConfigValue fooValue = Mockito.mock(ConfigValue.class);
        ConfigValue barValue = Mockito.mock(ConfigValue.class);

        // Simulate two configuration properties: foo and bar
        Set<String> propertyNames = new HashSet<>(Arrays.asList("foo", "bar"));
        Mockito.when(config.getPropertyNames()).thenReturn(propertyNames);
        Mockito.when(config.getConfigValue("foo")).thenReturn(fooValue);
        Mockito.when(config.getConfigValue("bar")).thenReturn(barValue);

        // Both values come from a non‑environment source (so they are not filtered out)
        Mockito.when(fooValue.getSourceName()).thenReturn("application.properties");
        Mockito.when(barValue.getSourceName()).thenReturn("application.properties");
        Mockito.when(fooValue.getLocation()).thenReturn("location(foo)");
        Mockito.when(barValue.getLocation()).thenReturn("location(bar)");

        // ----- Create a ConfigMappingContext instance -----
        // The public constructor used by the library takes a ConfigMapping, a Config and a parent context.
        // For the purpose of this test we can pass null for the mapping and parent.
        ConfigMappingContext context = new ConfigMappingContext(null, config, null);

        // ----- Initialise internal fields via reflection -----
        // usedProperties – empty set (nothing has been used yet)
        Field usedPropsField = ConfigMappingContext.class.getDeclaredField("usedProperties");
        usedPropsField.setAccessible(true);
        usedPropsField.set(context, new HashSet<String>());

        // roots – empty map (no root mappings defined)
        Field rootsField = ConfigMappingContext.class.getDeclaredField("roots");
        rootsField.setAccessible(true);
        rootsField.set(context, new HashMap<String, Map<String, ConfigMappingObject>>());

        // problems – list that will collect validation problems
        Field problemsField = ConfigMappingContext.class.getDeclaredField("problems");
        problemsField.setAccessible(true);
        List<ConfigValidationException.Problem> problems = new ArrayList<>();
        problemsField.set(context, problems);

        // config – the mocked Config instance
        Field configField = ConfigMappingContext.class.getDeclaredField("config");
        configField.setAccessible(true);
        configField.set(context, config);

        // ----- Call reportUnknown with an ignored path that should suppress 'foo' -----
        List<String> ignored = Collections.singletonList("foo.**");
        context.reportUnknown(ignored);

        // ----- Verify that only 'bar' produced a problem -----
        assertEquals("Exactly one problem should be reported (for 'bar')", 1, problems.size());
        String message = problems.get(0).getMessage();
        assertTrue("Problem message should contain the unknown property name 'bar'", message.contains("bar"));
        assertFalse("Problem message should not contain the ignored property name 'foo'", message.contains("foo"));
    }
}
