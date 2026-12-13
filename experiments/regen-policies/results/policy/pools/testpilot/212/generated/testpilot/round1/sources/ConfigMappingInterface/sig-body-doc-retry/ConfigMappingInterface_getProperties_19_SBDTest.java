package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertNotNull;

/**
 * Tests the {@code ConfigMappingInterface#getProperties(ConfigMappingInterface)} static method.
 */
public class ConfigMappingInterface_getProperties_19_SBDTest {

    // A minimal @ConfigMapping interface used for the test.
    @ConfigMapping(prefix = "test")
    interface TestConfig {
        String greeting();
    }

    @Test
    public void testGetProperties() {
        // -----------------------------------------------------------------
        // Prepare a mock ConfigMappingInterface that represents the TestConfig
        // mapping class and uses the KEBAB_CASE naming strategy.
        // -----------------------------------------------------------------
        ConfigMappingInterface configMapping = Mockito.mock(ConfigMappingInterface.class);
        Mockito.when(configMapping.getMappingClass()).thenReturn(TestConfig.class);
        Mockito.when(configMapping.getNamingStrategy())
               .thenReturn(ConfigMapping.NamingStrategy.KEBAB_CASE);

        // -----------------------------------------------------------------
        // Invoke the method under test.
        // -----------------------------------------------------------------
        Map<Class<?>, Map<String, Map<String, Property>>> result =
                ConfigMappingInterface.getProperties(configMapping);

        // -----------------------------------------------------------------
        // Verify the top‑level map contains an entry for the TestConfig class.
        // -----------------------------------------------------------------
        assertThat("Result must contain the mapping class as a key",
                result.keySet(), hasItem(TestConfig.class));

        Map<String, Map<String, Property>> classMap = result.get(TestConfig.class);
        assertNotNull("Class map must not be null", classMap);

        // -----------------------------------------------------------------
        // The root path for the mapping class is the empty string.
        // -----------------------------------------------------------------
        assertThat("Class map must contain the root path (empty string)",
                classMap.keySet(), hasItem(""));

        Map<String, Property> rootPathMap = classMap.get("");
        assertNotNull("Root path map must not be null", rootPathMap);

        // -----------------------------------------------------------------
        // The property name derived from the method name "greeting" must be
        // present (using KEBAB_CASE it stays "greeting").
        // -----------------------------------------------------------------
        assertThat("Root path map must contain the property name 'greeting'",
                rootPathMap.keySet(), hasItem("greeting"));

        Property greetingProp = rootPathMap.get("greeting");
        assertNotNull("Property object for 'greeting' must not be null", greetingProp);

        // -----------------------------------------------------------------
        // Additional sanity checks – the property should be associated with
        // the correct declaring class and have a non‑null name.
        // -----------------------------------------------------------------
        assertThat(greetingProp.getDeclaringClass(), is(TestConfig.class));
        assertThat(greetingProp.getName(), is("greeting"));
    }
}
