package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.PropertiesConfigSource;
import io.smallrye.config.source.MapConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import static org.junit.Assert.*;

import java.util.*;

public class SmallRyeConfig_getConfigSources_38_SUTest {

    @Test
    public void testGetConfigSources() {
        // ----- prepare two distinct ConfigSource implementations -----
        Map<String, String> map = new HashMap<>();
        map.put("map.key", "mapValue");
        MapConfigSource mapSource = new MapConfigSource(map, "mapSource", 300);

        Properties props = new Properties();
        props.setProperty("prop.key", "propValue");
        PropertiesConfigSource propSource = new PropertiesConfigSource(props, "propSource", 400);

        // ----- build a SmallRyeConfig containing both sources -----
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mapSource, propSource)
                .build();

        // ----- verify that getConfigSources(Class<?>) returns only the matching source -----
        List<ConfigSource> propsSources = new ArrayList<>();
        config.getConfigSources(PropertiesConfigSource.class).forEach(propsSources::add);
        assertEquals("Exactly one PropertiesConfigSource should be returned", 1, propsSources.size());
        assertSame("Returned source must be the one we added", propSource, propsSources.get(0));

        List<ConfigSource> mapSources = new ArrayList<>();
        config.getConfigSources(MapConfigSource.class).forEach(mapSources::add);
        assertEquals("Exactly one MapConfigSource should be returned", 1, mapSources.size());
        assertSame("Returned source must be the one we added", mapSource, mapSources.get(0));
    }
}
