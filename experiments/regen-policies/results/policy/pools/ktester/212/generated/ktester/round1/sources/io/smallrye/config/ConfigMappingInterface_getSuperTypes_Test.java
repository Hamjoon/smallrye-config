package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Set;
import java.util.Map;
import org.mockito.Mockito;

class ConfigMappingInterface_getSuperTypes_Test {

    /**
     * Simple parent interface used only for the purpose of the test.
     */
    interface ParentInterface {
        // no methods – just a marker
    }

    /**
     * Child interface that extends {@link ParentInterface}.
     */
    interface ChildInterface extends ParentInterface {
        // no methods – just a marker
    }

    /**
     * Additional marker interfaces for multi‑super‑type scenarios.
     */
    interface GrandParentA {
    }

    interface GrandParentB {
    }

    interface GrandParentC {
    }

    /* Helper to set the private final field {@code superTypes} via reflection. */
    private static void setSuperTypesField(ConfigMappingInterface instance, ConfigMappingInterface[] newValue) throws Exception {
        Field f = ConfigMappingInterface.class.getDeclaredField("superTypes");
        f.setAccessible(true);
        f.set(instance, newValue);
    }

    /**
     * Verify that {@link ConfigMappingInterface#getSuperTypes()} returns the
     * exact array of super‑type metadata that was supplied to the constructor.
     */
    @Test
    void testSuperTypesAreReturnedCorrectly() {
        // Create metadata for the parent interface – it has no super‑types.
        ConfigMappingInterface parentMeta = new ConfigMappingInterface(ParentInterface.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        // Create metadata for the child interface, declaring the parent metadata as its sole super‑type.
        ConfigMappingInterface childMeta = new ConfigMappingInterface(ChildInterface.class, new ConfigMappingInterface[] { parentMeta }, ConfigMappingInterface.NO_PROPERTIES);
        // The child should expose exactly one super‑type: the parent metadata instance.
        ConfigMappingInterface[] superTypes = childMeta.getSuperTypes();
        assertNotNull(superTypes, "Super types array must not be null");
        assertEquals(1, superTypes.length, "Child should have exactly one super type");
        assertSame(parentMeta, superTypes[0], "The returned super type must be the same instance supplied to the constructor");
    }

    /**
     * Verify that when no super‑types are supplied the method returns an empty array
     * (the constant {@link ConfigMappingInterface#NO_TYPES}).
     */
    @Test
    void testNoSuperTypes() {
        ConfigMappingInterface rootMeta = new ConfigMappingInterface(ParentInterface.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        ConfigMappingInterface[] superTypes = rootMeta.getSuperTypes();
        assertNotNull(superTypes, "Super types array must not be null");
        assertSame(ConfigMappingInterface.NO_TYPES, superTypes, "When no super types are defined the constant NO_TYPES should be returned");
        assertEquals(0, superTypes.length, "The length of the NO_TYPES array must be zero");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("SuperTypes Retrieval - Empty")
    void testSuperTypesEmpty() {
        ConfigMappingInterface meta = new ConfigMappingInterface(ParentInterface.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        ConfigMappingInterface[] result = meta.getSuperTypes();
        assertNotNull(result, "Result must not be null");
        assertSame(ConfigMappingInterface.NO_TYPES, result, "Empty case must return the constant NO_TYPES");
        assertEquals(0, result.length, "Length of empty array must be 0");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("SuperTypes Retrieval - Single Element")
    void testSuperTypesSingleElement() throws Exception {
        // a mock super‑type (final class, so we need mockito‑inline)
        ConfigMappingInterface mockSuper = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface meta = new ConfigMappingInterface(ChildInterface.class, new ConfigMappingInterface[] { mockSuper }, ConfigMappingInterface.NO_PROPERTIES);
        ConfigMappingInterface[] result = meta.getSuperTypes();
        assertNotNull(result, "Result must not be null");
        assertEquals(1, result.length, "Array length must be 1");
        assertSame(mockSuper, result[0], "Returned element must be the same instance supplied");
        // Verify that the returned array reference is the exact internal field
        Field f = ConfigMappingInterface.class.getDeclaredField("superTypes");
        f.setAccessible(true);
        ConfigMappingInterface[] internal = (ConfigMappingInterface[]) f.get(meta);
        assertSame(internal, result, "Returned array should be the internal field (no copy)");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("SuperTypes Retrieval - Multiple Elements")
    void testSuperTypesMultipleElements() {
        ConfigMappingInterface a = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface b = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface c = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface meta = new ConfigMappingInterface(ChildInterface.class, new ConfigMappingInterface[] { a, b, c }, ConfigMappingInterface.NO_PROPERTIES);
        ConfigMappingInterface[] result = meta.getSuperTypes();
        assertEquals(3, result.length, "Array length must be 3");
        assertSame(a, result[0], "First element must match supplied instance a");
        assertSame(b, result[1], "Second element must match supplied instance b");
        assertSame(c, result[2], "Third element must match supplied instance c");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("SuperTypes Retrieval - Mutability of Returned Array")
    void testReturnedArrayIsMutable() throws Exception {
        ConfigMappingInterface original = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface replacement = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface meta = new ConfigMappingInterface(ChildInterface.class, new ConfigMappingInterface[] { original }, ConfigMappingInterface.NO_PROPERTIES);
        // Retrieve the internal array and modify it
        ConfigMappingInterface[] returned = meta.getSuperTypes();
        // mutate
        returned[0] = replacement;
        // Subsequent call should reflect the change (no defensive copy)
        ConfigMappingInterface[] after = meta.getSuperTypes();
        assertSame(replacement, after[0], "Modification of the returned array must affect the internal state");
    }

    @Test
    @DisplayName("SuperTypes Retrieval - Null Internal Field")
    void testNullInternalFieldViaReflection() throws Exception {
        ConfigMappingInterface meta = new ConfigMappingInterface(ParentInterface.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        // Force the private final field to null
        setSuperTypesField(meta, null);
        assertNull(meta.getSuperTypes(), "When the internal field is null, getSuperTypes() must return null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("SuperTypes Retrieval - Contains Null Elements")
    void testArrayContainsNullElements() throws Exception {
        ConfigMappingInterface mock = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface[] array = new ConfigMappingInterface[] { mock, null };
        ConfigMappingInterface meta = new ConfigMappingInterface(ChildInterface.class, array, ConfigMappingInterface.NO_PROPERTIES);
        ConfigMappingInterface[] result = meta.getSuperTypes();
        assertEquals(2, result.length, "Array length must be 2");
        assertSame(mock, result[0], "First element must be the supplied mock");
        assertNull(result[1], "Second element must be null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("SuperTypes Retrieval - Duplicate Elements")
    void testDuplicateElementsPreserved() {
        ConfigMappingInterface dup = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface meta = new ConfigMappingInterface(ChildInterface.class, new ConfigMappingInterface[] { dup, dup }, ConfigMappingInterface.NO_PROPERTIES);
        ConfigMappingInterface[] result = meta.getSuperTypes();
        assertEquals(2, result.length, "Array length must be 2");
        assertSame(dup, result[0], "First element must be the duplicate instance");
        assertSame(dup, result[1], "Second element must be the same duplicate instance");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("SuperTypes Retrieval - Reference Equality with NO_TYPES Constant")
    void testReferenceEqualityWithNoTypesConstant() {
        ConfigMappingInterface meta = new ConfigMappingInterface(ParentInterface.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        ConfigMappingInterface[] result = meta.getSuperTypes();
        assertSame(ConfigMappingInterface.NO_TYPES, result, "Returned array must be the exact NO_TYPES constant");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("SuperTypes Retrieval - Modified Length via Reflection")
    void testReplaceInternalArrayViaReflection() throws Exception {
        ConfigMappingInterface a = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface b = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface c = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface meta = new ConfigMappingInterface(ChildInterface.class, new ConfigMappingInterface[] { a }, ConfigMappingInterface.NO_PROPERTIES);
        // Replace internal array with a larger one
        setSuperTypesField(meta, new ConfigMappingInterface[] { a, b, c });
        ConfigMappingInterface[] result = meta.getSuperTypes();
        assertEquals(3, result.length, "Array length must be updated to 3");
        assertSame(a, result[0], "Element 0 must be a");
        assertSame(b, result[1], "Element 1 must be b");
        assertSame(c, result[2], "Element 2 must be c");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("SuperTypes Retrieval - Immutability of Returned Reference")
    void testLocalReferenceReassignmentDoesNotAffectInternalField() {
        ConfigMappingInterface original = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface other = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface meta = new ConfigMappingInterface(ChildInterface.class, new ConfigMappingInterface[] { original }, ConfigMappingInterface.NO_PROPERTIES);
        ConfigMappingInterface[] first = meta.getSuperTypes();
        // Reassign the local variable to a new array – this must NOT affect the internal state
        ConfigMappingInterface[] reassigned = new ConfigMappingInterface[] { other };
        // merely changes the local reference
        first = reassigned;
        ConfigMappingInterface[] second = meta.getSuperTypes();
        assertEquals(1, second.length, "Internal array length must stay 1");
        assertSame(original, second[0], "Internal field must still contain the original instance after local reassignment");
    }
}
