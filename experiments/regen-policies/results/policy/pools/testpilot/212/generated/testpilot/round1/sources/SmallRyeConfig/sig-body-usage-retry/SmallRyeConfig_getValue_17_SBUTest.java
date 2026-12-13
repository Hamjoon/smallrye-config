package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.PropertiesConfigSource;
import org.junit.Test;

import java.util.Properties;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValue_17_SBUTest {

    @Test
    public void testGetValue() {
        // ----- source with indexed properties (higher ordinal) -----
        Properties indexedProps = new Properties();
        indexedProps.setProperty("my.prop[0]", "alpha");
        indexedProps.setProperty("my.prop[1]", "beta");
        // also define a comma‑separated fallback (lower ordinal will be overridden)
        indexedProps.setProperty("my.prop", "fallback1,fallback2");
        // set explicit ordinal for this source
        indexedProps.setProperty("config_ordinal", "400");
        PropertiesConfigSource indexedSource = new PropertiesConfigSource(indexedProps, "indexed");

        // ----- source with only comma‑separated value (lower ordinal) -----
        Properties commaProps = new Properties();
        commaProps.setProperty("my.prop", "fallback1,fallback2");
        // set explicit ordinal for this source
        commaProps.setProperty("config_ordinal", "300");
        PropertiesConfigSource commaSource = new PropertiesConfigSource(commaProps, "comma");

        // ----- source with a simple scalar value -----
        Properties scalarProps = new Properties();
        scalarProps.setProperty("simple.int", "42");
        // set explicit ordinal for this source
        scalarProps.setProperty("config_ordinal", "350");
        PropertiesConfigSource scalarSource = new PropertiesConfigSource(scalarProps, "scalar");

        // Build the configuration
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(indexedSource)
                .withSources(commaSource)
                .withSources(scalarSource)
                .build();

        // ----- Test array conversion with indexed properties taking precedence -----
        String[] expectedArray = new String[] { "alpha", "beta" };
        String[] actualArray = config.getValue("my.prop", String[].class);
        assertArrayEquals("Indexed properties should be used over comma‑separated values", expectedArray, actualArray);

        // ----- Test simple scalar conversion -----
        Integer expectedInt = 42;
        Integer actualInt = config.getValue("simple.int", Integer.class);
        assertEquals("Scalar integer value should be converted correctly", expectedInt, actualInt);
    }
}
