package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigMappingInterface_getProperties_5_SUTest {

    @ConfigMapping(prefix = "test")
    interface ParentConfig {
        String parentProp();
    }

    @ConfigMapping(prefix = "test")
    interface ChildConfig extends ParentConfig {
        String childProp();
    }

    @Test
    public void testGetProperties() {
        // include super‑interface properties
        ConfigMappingInterface.Property[] withSuper = ConfigMappingInterface.getProperties(ChildConfig.class, true);
        // exclude super‑interface properties
        ConfigMappingInterface.Property[] withoutSuper = ConfigMappingInterface.getProperties(ChildConfig.class, false);

        // verify the expected number of properties
        assertEquals(2, withSuper.length);
        assertEquals(1, withoutSuper.length);

        // extract the property names for easier assertions
        String[] withNames = java.util.stream.Stream.of(withSuper)
                .map(ConfigMappingInterface.Property::getName)
                .toArray(String[]::new);
        String[] withoutNames = java.util.stream.Stream.of(withoutSuper)
                .map(ConfigMappingInterface.Property::getName)
                .toArray(String[]::new);

        // when super properties are included we should see both names
        assertThat(withNames, arrayContainingInAnyOrder("parentProp", "childProp"));
        // when super properties are excluded we should see only the child property
        assertThat(withoutNames, arrayContaining("childProp"));
    }
}
