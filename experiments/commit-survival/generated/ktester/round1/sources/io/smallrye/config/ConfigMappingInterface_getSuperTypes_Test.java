package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Collections;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import io.smallrye.config.ConfigMappingInterface.Property;

/**
 * Tests for {@link ConfigMappingInterface#getSuperTypes()}.
 *
 * The {@link ConfigMappingInterface} constructor is package‑private, therefore the test class
 * resides in the same package and can instantiate the class ConfigMappingInterface_getSuperTypes_Test{@code Property}
 * instances required by the constructor are mocked – they are not used by {@code getSuperTypes()}
 * and therefore their behaviour is irrelevant for these tests.
 */
@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getSuperTypes_Test {

    /* --------------------------------------------------------------------- */
    /*  Test fixtures                                                       */
    /* --------------------------------------------------------------------- */

    /** A dummy configuration interface used as the {@code interfaceType} argument. */
    interface DummyConfig {}

    /** Another dummy configuration interface used for a second level of inheritance. */
    interface AnotherDummyConfig {}

    @Mock
    Property mockProperty; // reused for all constructor calls

    /* --------------------------------------------------------------------- */
    /*  Lifecycle methods – nothing special is required for this test class */
    /* --------------------------------------------------------------------- */

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mockito will initialise the @Mock fields automatically.
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to release.
    }

    /* --------------------------------------------------------------------- */
    /*  Tests                                                               */
    /* --------------------------------------------------------------------- */

    /**
     * Verify that {@code getSuperTypes()} returns the exact array that was supplied
     * to the constructor, preserving order and reference identity.
     */
    @Test
    void shouldReturnExactSuperTypesArray() {
        // ----- arrange -------------------------------------------------------
        // Create a “parent” mapping with no super‑types.
        ConfigMappingInterface parent = new ConfigMappingInterface(
                DummyConfig.class,
                ConfigMappingInterface.NO_TYPES,
                new Property[] { mockProperty });

        // Child mapping declares the parent as its only super‑type.
        ConfigMappingInterface[] superArray = new ConfigMappingInterface[] { parent };
        ConfigMappingInterface child = new ConfigMappingInterface(
                AnotherDummyConfig.class,
                superArray,
                new Property[] { mockProperty });

        // ----- act -----------------------------------------------------------
        ConfigMappingInterface[] result = child.getSuperTypes();

        // ----- assert --------------------------------------------------------
        assertNotNull(result, "Result must not be null");
        assertSame(superArray, result, "The returned array should be the same instance supplied to the constructor");
        assertEquals(1, result.length, "Exactly one super‑type should be present");
        assertSame(parent, result[0], "The super‑type should be the parent instance created above");
    }

    /**
     * Verify that an empty super‑type array is handled correctly – the method
     * should return the same empty array instance.
     */
    @Test
    void shouldHandleEmptySuperTypes() {
        // ----- arrange -------------------------------------------------------
        ConfigMappingInterface mapping = new ConfigMappingInterface(
                DummyConfig.class,
                ConfigMappingInterface.NO_TYPES, // empty constant
                new Property[] { mockProperty });

        // ----- act -----------------------------------------------------------
        ConfigMappingInterface[] result = mapping.getSuperTypes();

        // ----- assert --------------------------------------------------------
        assertNotNull(result, "Result must not be null even when there are no super‑types");
        assertSame(ConfigMappingInterface.NO_TYPES, result,
                "The empty constant should be returned unchanged");
        assertEquals(0, result.length, "Length of the returned array must be zero");
    }

    /**
     * Demonstrate that the array returned by {@code getSuperTypes()} is not a defensive copy.
     * Modifying the returned array changes the internal state of the instance.
     */
    @Test
    void returnedArrayIsNotDefensiveCopy() {
        // ----- arrange -------------------------------------------------------
        ConfigMappingInterface parent = new ConfigMappingInterface(
                DummyConfig.class,
                ConfigMappingInterface.NO_TYPES,
                new Property[] { mockProperty });

        ConfigMappingInterface[] superArray = new ConfigMappingInterface[] { parent };
        ConfigMappingInterface child = new ConfigMappingInterface(
                AnotherDummyConfig.class,
                superArray,
                new Property[] { mockProperty });

        // ----- act -----------------------------------------------------------
        ConfigMappingInterface[] returned = child.getSuperTypes();
        // corrupt the array – replace the only element with null
        returned[0] = null;

        // ----- assert --------------------------------------------------------
        ConfigMappingInterface[] afterCorruption = child.getSuperTypes();
        assertNull(afterCorruption[0],
                "Because the original array is exposed, mutating the returned array must affect the internal state");
    }
}