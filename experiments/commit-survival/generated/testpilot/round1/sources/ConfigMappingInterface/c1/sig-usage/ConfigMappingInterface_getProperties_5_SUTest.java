package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigMappingInterface_getProperties_5_SUTest {

    @ConfigMapping(prefix = "test")
    interface ParentConfig extends ConfigMappingInterface {
        String parentProp();
    }

    @ConfigMapping(prefix = "test")
    interface ChildConfig extends ParentConfig {
        String childProp();
    }

    // Simple concrete implementation – the methods return null because the test
    // only cares about the metadata collected by ConfigMappingInterface#getProperties.
    public static class ChildConfigImpl implements ChildConfig {
        @Override
        public String parentProp() {
            return null;
        }

        @Override
        public String childProp() {
            return null;
        }
    }

    @Test
    public void testGetProperties() {
        ChildConfigImpl impl = new ChildConfigImpl();

        // include super‑interface properties
        ConfigMappingInterface.Property[] withSuper = impl.getProperties(true);
        // exclude super‑interface properties
        ConfigMappingInterface.Property[] withoutSuper = impl.getProperties(false);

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
