package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link ConfigMappingInterface#getProperties(ConfigMappingInterface)}.
 *
 * The implementation of {@code getProperties} builds a complex nested map based on the
 * structure of the supplied {@link ConfigMappingInterface}.  The most basic contract
 * we can verify without depending on the internal implementation details is that a
 * {@code null} argument results in a {@link NullPointerException}.  This behaviour is
 * documented (or at least implied) by the fact that the method immediately dereferences
 * the argument when constructing the {@code GroupProperty} instance.
 *
 * The test below asserts that the expected exception is thrown.
 */
public class ConfigMappingInterface_getProperties_17_SBDUTest {

    @Test(expected = NullPointerException.class)
    public void testGetProperties_NullArgument() {
        // The static method should reject a null ConfigMappingInterface.
        ConfigMappingInterface.getProperties(null);
    }
}
