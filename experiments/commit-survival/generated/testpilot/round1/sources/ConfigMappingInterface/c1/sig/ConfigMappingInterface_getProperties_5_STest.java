package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;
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
    public interface SuperConfig extends ConfigMappingInterface {
        String superProp();
    }

    // Sub‑interface that adds its own property
    public interface SubConfig extends SuperConfig {
        String subProp();
    }

    @Test
    public void testGetProperties() {
        // Create a concrete instance of SubConfig (the methods are never called,
        // they only exist so that reflection can discover them).
        SubConfig cfg = new SubConfig() {
            @Override
            public String superProp() {
                return null;
            }

            @Override
            public String subProp() {
                return null;
            }
        };

        // --------------------------------------------------------------------
        // 1. When includeSuper == false we should see only the property declared
        //    in SubConfig.
        // --------------------------------------------------------------------
        Property[] withoutSuper = ((ConfigMappingInterface) cfg).getProperties(false);
        assertThat("Properties without super should contain exactly one element", withoutSuper,
                arrayWithSize(1));
        assertEquals("subProp", withoutSuper[0].getName());

        // --------------------------------------------------------------------
        // 2. When includeSuper == true we should see both the SubConfig and
        //    SuperConfig properties.
        // --------------------------------------------------------------------
        Property[] withSuper = ((ConfigMappingInterface) cfg).getProperties(true);
        assertThat("Properties with super should contain exactly two elements", withSuper,
                arrayWithSize(2));

        // The order is not guaranteed, so we check that both expected names are present.
        assertThat("Property names should contain 'subProp' and 'superProp'",
                new String[]{withSuper[0].getName(), withSuper[1].getName()},
                containsInAnyOrder("subProp", "superProp"));
    }
}
