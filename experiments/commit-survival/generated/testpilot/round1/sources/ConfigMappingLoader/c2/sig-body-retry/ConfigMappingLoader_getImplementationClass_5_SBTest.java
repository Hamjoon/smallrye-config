package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link ConfigMappingLoader#getImplementationClass(Class)}.
 *
 * The test verifies that the method throws the expected exception when the supplied
 * type is not a configuration‑mapping interface. In that situation the internal
 * {@code ConfigMappingInterface#getConfigurationInterface} call returns {@code null}
 * and the method should raise an {@code IllegalArgumentException} (or a subclass)
 * indicating that the class is not a mapping.
 */
public class ConfigMappingLoader_getImplementationClass_5_SBTest {

    @Test
    public void testGetImplementationClassThrowsForNonMapping() {
        try {
            // String is definitely not a configuration‑mapping interface.
            ConfigMappingLoader.getImplementationClass(String.class);
            fail("Expected an exception because the supplied class is not a config mapping");
        } catch (RuntimeException e) {
            // The loader must reject non‑mapping types. The exact exception type is
            // implementation‑specific, but the API contract requires an IllegalArgumentException
            // (or a subclass) to be thrown.
            assertTrue("Expected IllegalArgumentException, but got " + e.getClass(),
                    e instanceof IllegalArgumentException);
        }
    }
}
