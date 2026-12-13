package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigMappingInterface#getProperties(boolean)}.
 *
 * The test defines a simple inheritance hierarchy of configuration mapping
 * interfaces and verifies that the {@code includeSuper} flag correctly
 * includes or excludes properties declared in super‑interfaces.
 */
public class ConfigMappingInterface_getProperties_5_STest {

    // Super‑interface with a single property
    public interface SuperConfig {
        String superProp();
    }

    // Sub‑interface that adds its own property
    public interface SubConfig extends SuperConfig {
        String subProp();
    }

    @Test
    public void testGetProperties() {
        // --------------------------------------------------------------------
        // 1. When includeSuper == false we should see only the property declared
        //    in SubConfig.
        // --------------------------------------------------------------------
        Property[] withoutSuper = ConfigMappingInterface.getProperties(SubConfig.class, false);
        assertThat("Properties without super should contain exactly one element", withoutSuper,
                arrayWithSize(1));
        assertEquals("subProp", withoutSuper[0].name());

        // --------------------------------------------------------------------
        // 2. When includeSuper == true we should see both the SubConfig and
        //    SuperConfig properties.
        // --------------------------------------------------------------------
        Property[] withSuper = ConfigMappingInterface.getProperties(SubConfig.class, true);
        assertThat("Properties with super should contain exactly two elements", withSuper,
                arrayWithSize(2));

        // The order is not guaranteed, so we check that both expected names are present.
        List<String> names = Stream.of(withSuper)
                .map(Property::name)
                .collect(Collectors.toList());

        assertThat("Property names should contain 'subProp' and 'superProp'",
                names,
                containsInAnyOrder("subProp", "superProp"));
    }
}
