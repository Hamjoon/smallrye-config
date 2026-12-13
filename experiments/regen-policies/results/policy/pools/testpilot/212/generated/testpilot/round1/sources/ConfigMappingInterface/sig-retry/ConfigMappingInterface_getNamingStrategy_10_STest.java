package io.smallrye.config;

import io.smallrye.config.ConfigMapping.NamingStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_getNamingStrategy_10_STest {

    @Test
    public void testGetNamingStrategy() {
        /*
         * ConfigMappingInterface is a final class whose constructor requires three arguments:
         *   1) the configuration root type,
         *   2) an array of parent ConfigMappingInterface instances,
         *   3) an array of Property descriptors.
         *
         * For the purpose of this test we only need a concrete instance so that we can call
         * the default implementation of getNamingStrategy().  Supplying empty arrays for the
         * parent interfaces and the property descriptors is sufficient.
         */
        ConfigMappingInterface mapping = new ConfigMappingInterface(
                Object.class,                                 // arbitrary root type
                new ConfigMappingInterface[0],               // no parent interfaces
                new ConfigMappingInterface.Property[0]);      // no properties

        // According to SmallRye Config the default naming strategy is KEBAB_CASE.
        NamingStrategy expected = NamingStrategy.KEBAB_CASE;
        NamingStrategy actual = mapping.getNamingStrategy();

        assertEquals("The default naming strategy should be KEBAB_CASE", expected, actual);
    }
}
