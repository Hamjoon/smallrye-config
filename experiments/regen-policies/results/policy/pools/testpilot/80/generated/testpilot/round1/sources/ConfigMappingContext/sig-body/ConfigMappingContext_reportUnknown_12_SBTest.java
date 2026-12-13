package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMappingObject;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingContext_reportUnknown_12_SBTest {

    @Test
    public void testReportUnknown() throws Exception {
        // -----------------------------------------------------------------
        // Mock Config and ConfigValue objects
        // -----------------------------------------------------------------
        Config mockConfig = Mockito.mock(Config.class);
        ConfigValue fooValue = Mockito.mock(ConfigValue.class);
        ConfigValue barValue = Mockito.mock(ConfigValue.class);
        ConfigValue envValue = Mockito.mock(ConfigValue.class);

        // property names returned by the config
        Set<String> propertyNames = new LinkedHashSet<>(Arrays.asList("foo", "bar", "env.PATH"));
        Mockito.when(mockConfig.getPropertyNames()).thenReturn(propertyNames);

        // ConfigValue behaviour
        Mockito.when(fooValue.getSourceName()).thenReturn("Properties");
        Mockito.when(fooValue.getLocation()).thenReturn("locationFoo");
        Mockito.when(barValue.getSourceName()).thenReturn("Properties");
        Mockito.when(barValue.getLocation()).thenReturn("locationBar");
        Mockito.when(envValue.getSourceName()).thenReturn(EnvConfigSource.NAME); // Env source must be ignored
        Mockito.when(envValue.getLocation()).thenReturn("locationEnv");

        Mockito.when(mockConfig.getConfigValue("foo")).thenReturn(fooValue);
        Mockito.when(mockConfig.getConfigValue("bar")).thenReturn(barValue);
        Mockito.when(mockConfig.getConfigValue("env.PATH")).thenReturn(envValue);

        // -----------------------------------------------------------------
        // Create a ConfigMappingContext instance via reflection
        // -----------------------------------------------------------------
        Constructor<ConfigMappingContext> ctor = ConfigMappingContext.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        ConfigMappingContext context = ctor.newInstance();

        // -----------------------------------------------------------------
        // Inject required private fields
        // -----------------------------------------------------------------
        // config
        Field configField = ConfigMappingContext.class.getDeclaredField("config");
        configField.setAccessible(true);
        configField.set(context, mockConfig);

        // roots – empty map (no root mappings)
        Field rootsField = ConfigMappingContext.class.getDeclaredField("roots");
        rootsField.setAccessible(true);
        Map<String, Map<String, ConfigMappingObject>> roots = new HashMap<>();
        rootsField.set(context, roots);

        // usedProperties – empty set (nothing has been used)
        Field usedPropsField = ConfigMappingContext.class.getDeclaredField("usedProperties");
        usedPropsField.setAccessible(true);
        Set<String> usedProperties = new HashSet<>();
        usedPropsField.set(context, usedProperties);

        // problems – a mutable list we can inspect after the call
        Field problemsField = ConfigMappingContext.class.getDeclaredField("problems");
        problemsField.setAccessible(true);
        List<ConfigValidationException.Problem> problems = new ArrayList<>();
        problemsField.set(context, problems);

        // -----------------------------------------------------------------
        // 1) Call without any ignored paths – expect two problems (foo, bar)
        // -----------------------------------------------------------------
        context.reportUnknown(Collections.emptyList());

        assertEquals("Two problems should be reported (foo and bar)", 2, problems.size());
        List<String> reportedNames = new ArrayList<>();
        for (ConfigValidationException.Problem p : problems) {
            // The message contains the property name – extract it for verification
            String msg = p.getMessage();
            if (msg.contains("foo")) reportedNames.add("foo");
            if (msg.contains("bar")) reportedNames.add("bar");
        }
        assertTrue("Problem for 'foo' must be present", reportedNames.contains("foo"));
        assertTrue("Problem for 'bar' must be present", reportedNames.contains("bar"));

        // -----------------------------------------------------------------
        // 2) Clear problems and call with a recursive ignore for "foo"
        // -----------------------------------------------------------------
        problems.clear();
        List<String> ignored = Collections.singletonList("foo.**");
        context.reportUnknown(ignored);

        assertEquals("Only one problem should be reported (bar) after ignoring foo recursively", 1, problems.size());
        ConfigValidationException.Problem onlyProblem = problems.get(0);
        assertTrue("The remaining problem must refer to 'bar'",
                onlyProblem.getMessage().contains("bar"));
    }
}
