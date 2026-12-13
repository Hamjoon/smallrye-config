package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigMappingLoader#getImplementationClass(Class)}.
 */
public class ConfigMappingLoader_getImplementationClass_5_STest {

    // A simple class that already implements ConfigMappingObject – the loader should return it unchanged.
    // It must also be recognised as a ConfigMapping (the annotation is required by the loader).
    @ConfigMapping
    public static class DummyImpl implements ConfigMappingObject {
        // No members needed for the test.
    }

    @Test
    public void testGetImplementationClass() {
        // -----------------------------------------------------------------
        // Success path – the supplied class already implements ConfigMappingObject.
        // The loader must simply return the same class.
        // -----------------------------------------------------------------
        Class<? extends ConfigMappingObject> result = ConfigMappingLoader.getImplementationClass(DummyImpl.class);
        assertEquals(
                "The implementation class should be the class itself when it already implements ConfigMappingObject",
                DummyImpl.class,
                result);

        // -----------------------------------------------------------------
        // Failure path – there is no generated implementation for java.lang.String.
        // The loader is expected to throw an IllegalArgumentException (the exact
        // exception type is implementation‑specific, but SmallRye uses IllegalArgumentException
        // for a missing mapping class). The message must contain the name of the
        // missing class.
        // -----------------------------------------------------------------
        try {
            ConfigMappingLoader.getImplementationClass(String.class);
            fail("Expected an IllegalArgumentException because no implementation class exists for java.lang.String");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the missing class name.
            assertThat(e.getMessage(), Matchers.containsString("java.lang.String"));
        }
    }
}
