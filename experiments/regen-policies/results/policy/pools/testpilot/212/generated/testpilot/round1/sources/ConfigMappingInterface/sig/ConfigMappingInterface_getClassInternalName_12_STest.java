package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_getClassInternalName_12_STest {

    /**
     * A minimal implementation of {@link ConfigMappingInterface} that provides a concrete
     * {@link ConfigMapping.NamingStrategy}. The default implementation of
     * {@code getClassInternalName()} (provided by the interface) should return the internal
     * JVM name of the concrete class (i.e. the fully‑qualified class name with '/' as the
     * package separator).
     */
    static class DummyMapping implements ConfigMappingInterface {
        @Override
        public ConfigMapping.NamingStrategy getNamingStrategy() {
            // The actual strategy is irrelevant for this test; we just need a non‑null value.
            return ConfigMapping.NamingStrategy.KEBAB_CASE;
        }
    }

    @Test
    public void testGetClassInternalName() {
        DummyMapping mapping = new DummyMapping();

        // Invoke the method under test.
        String internalName = mapping.getClassInternalName();

        // The result must not be null.
        assertNotNull("The internal name must not be null", internalName);

        // It must correspond to the class name with '.' replaced by '/'.
        String expected = DummyMapping.class.getName().replace('.', '/');
        assertEquals("The internal name should be the JVM internal representation of the class",
                expected, internalName);
    }
}
