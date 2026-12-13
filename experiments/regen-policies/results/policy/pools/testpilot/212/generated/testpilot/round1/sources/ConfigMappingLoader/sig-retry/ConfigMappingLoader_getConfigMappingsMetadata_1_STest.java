package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappingMetadata;
import io.smallrye.config.ConfigMapping;               // fixed import
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.junit.Test;

import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappingLoader_getConfigMappingsMetadata_1_STest {

    @ConfigMapping(prefix = "my")
    interface MyConfig {
        @ConfigProperty(name = "value")
        String value();
    }

    @Test
    public void testGetConfigMappingsMetadata() {
        // Act: obtain the metadata for the MyConfig mapping interface
        List<ConfigMappingMetadata> metadataList = ConfigMappingLoader.getConfigMappingsMetadata(MyConfig.class);

        // Assert: the list is not null and contains exactly one metadata entry
        assertNotNull("Metadata list should not be null", metadataList);
        assertEquals("There should be exactly one ConfigMappingMetadata entry", 1, metadataList.size());

        ConfigMappingMetadata metadata = metadataList.get(0);

        // Verify the basic mapping information
        assertEquals("Prefix should match the @ConfigMapping annotation", "my", metadata.getPrefix());
        assertEquals("Config class should be the interface we supplied", MyConfig.class, metadata.getConfigClass());

        // Verify that the property metadata contains the expected property
        Map<String, ConfigMappingMetadata.PropertyMetadata> properties = metadata.getProperties();
        assertNotNull("Properties map should not be null", properties);
        assertTrue("Properties should contain the 'value' entry", properties.containsKey("value"));

        ConfigMappingMetadata.PropertyMetadata propMeta = properties.get("value");
        assertEquals("Property name should be 'value'", "value", propMeta.getName());
        // The type of the property should be String (as declared in the interface)
        assertEquals("Property type should be String", String.class, propMeta.getType());
    }
}
