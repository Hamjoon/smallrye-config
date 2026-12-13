package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import io.smallrye.config.source.map.MapConfigSource;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.spi.ConfigProviderResolver;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getProperties_6_SDUTest {

    // ----------------------------------------------------------------------
    // A simple ConfigMapping interface used for the test
    // ----------------------------------------------------------------------
    @ConfigMapping(prefix = "my")
    public interface MyConfig extends ConfigMappingInterface {
        String name();

        int count();
    }

    @Test
    public void testGetProperties() {
        // ------------------------------------------------------------------
        // 1. Build a SmallRye Config instance that contains the properties
        // ------------------------------------------------------------------
        Config config = new io.smallrye.config.SmallRyeConfigBuilder()
                .withSources(new MapConfigSource("test-source",
                        Map.of("my.name", "testName",
                               "my.count", "5")))
                .build();

        // ---------------------------------------------------------------
        // 2. Obtain the generated mapping implementation for MyConfig
        // ---------------------------------------------------------------
        MyConfig mapping = ConfigMapping.getMapping(MyConfig.class, config);

        // ---------------------------------------------------------------
        // 3. Call the method under test (inherited from ConfigMappingInterface)
        // ---------------------------------------------------------------
        Property[] properties = ((ConfigMappingInterface) mapping).getProperties();

        // ---------------------------------------------------------------
        // 4. Verify the result
        // ---------------------------------------------------------------
        assertNotNull("The returned Property array must not be null", properties);
        assertEquals("There must be exactly two properties (name and count)", 2, properties.length);

        // collect the property names for easier assertions
        List<String> propNames = Arrays.stream(properties)
                .map(Property::getName)
                .collect(Collectors.toList());

        assertTrue("Property list must contain the 'my.name' entry", propNames.contains("my.name"));
        assertTrue("Property list must contain the 'my.count' entry", propNames.contains("my.count"));
    }
}
