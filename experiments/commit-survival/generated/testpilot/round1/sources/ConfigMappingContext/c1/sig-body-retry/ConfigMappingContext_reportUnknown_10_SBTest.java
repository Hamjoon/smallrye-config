package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.ConfigValue;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingContext_reportUnknown_10_SBTest {

    @Test
    public void testReportUnknown() throws Exception {
        // -----------------------------------------------------------------
        // Mock Config and ConfigValue objects
        // -----------------------------------------------------------------
        Config mockConfig = Mockito.mock(Config.class);

        ConfigValue fooValue = Mockito.mock(ConfigValue.class);
        Mockito.when(fooValue.getSourceName()).thenReturn("application.properties");
        Mockito.when(fooValue.getLocation()).thenReturn("locationFoo");

        ConfigValue barValue = Mockito.mock(ConfigValue.class);
        Mockito.when(barValue.getSourceName()).thenReturn("application.properties");
        Mockito.when(barValue.getLocation()).thenReturn("locationBar");

        Set<String> propertyNames = new HashSet<>(Arrays.asList("foo", "bar"));
        Mockito.when(mockConfig.getPropertyNames()).thenReturn(propertyNames);
        Mockito.when(mockConfig.getConfigValue("foo")).thenReturn(fooValue);
        Mockito.when(mockConfig.getConfigValue("bar")).thenReturn(barValue);

        // -----------------------------------------------------------------
        // Create a ConfigMappingContext instance.
        // The public constructor in SmallRye Config is:
        //   ConfigMappingContext(Config config, List<ConfigMapping> mappings)
        // -----------------------------------------------------------------
        ConfigMappingContext context = new ConfigMappingContext(mockConfig, Collections.emptyList());

        // -----------------------------------------------------------------
        // Use reflection to initialise the private fields that the method
        // under test relies on: roots, usedProperties and problems.
        // -----------------------------------------------------------------
        // roots – map of root name → map of property name → ConfigMappingObject
        Field rootsField = ConfigMappingContext.class.getDeclaredField("roots");
        rootsField.setAccessible(true);
        // an empty map means there are no defined roots
        rootsField.set(context, new HashMap<String, Map<String, ConfigMappingObject>>());

        // usedProperties – set of property names that have already been mapped
        Field usedPropsField = ConfigMappingContext.class.getDeclaredField("usedProperties");
        usedPropsField.setAccessible(true);
        usedPropsField.set(context, new HashSet<String>());

        // problems – list that will receive the generated Problem objects
        Field problemsField = ConfigMappingContext.class.getDeclaredField("problems");
        problemsField.setAccessible(true);
        List<ConfigValidationException.Problem> problems = new ArrayList<>();
        problemsField.set(context, problems);

        // -----------------------------------------------------------------
        // Call the method under test with an empty ignored‑paths list.
        // -----------------------------------------------------------------
        context.reportUnknown(Collections.emptyList());

        // -----------------------------------------------------------------
        // Verify that a Problem was created for each unknown property.
        // -----------------------------------------------------------------
        assertEquals("Two problems should have been reported (one for each property)",
                2, problems.size());

        // Extract the messages from the Problem objects for easier assertions.
        Set<String> messages = new HashSet<>();
        for (ConfigValidationException.Problem p : problems) {
            messages.add(p.getMessage());
        }

        // The messages are produced by ConfigMessages.msg.propertyDoesNotMapToAnyRoot(...)
        // which includes the property name, so we can simply check that each name appears.
        assertTrue("Message for property 'foo' missing", messages.stream().anyMatch(m -> m.contains("foo")));
        assertTrue("Message for property 'bar' missing", messages.stream().anyMatch(m -> m.contains("bar")));
    }
}
