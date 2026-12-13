package io.smallrye.config;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getProperties_Test {

    // property belonging to the super type
//     @Mock
    Property superProp;

    // property belonging only to the child type
//     @Mock
    Property childProp;

    // property that overrides a super property (same name)
//     @Mock
    Property overridingProp;

    // property that represents a toString method and must be filtered out
//     @Mock
    Property toStringProp;

    ConfigMappingInterface superMapping;

    ConfigMappingInterface childMapping;

    /**
     * Empty array constants used by the tests
     */
    static final ConfigMappingInterface[] NO_TYPES = new ConfigMappingInterface[0];

    static final Property[] NO_PROPERTIES = new Property[0];

    /**
     * The Java type that this mapping represents (not used in the tests).
     */
    private final Class<?> type;

    /**
     * Direct super‑type mappings.
     */
    private final ConfigMappingInterface[] superTypes;

    /**
     * The properties declared directly on this mapping (already filtered to exclude
     * {@code toString} methods). The reference is kept unchanged so that callers can
     * observe mutations on the returned array.
     */
    private Property[] properties;

    /**
     * Simple property contract used by the tests.
     */
    public interface Property {

        /**
         * Returns {@code true} for the synthetic {@code toString()} method.
         */
        boolean isToStringMethod();

        /**
         * Returns the name of the member (used for overriding handling).
         */
        String getMemberName();
    }

    /**
     * Dummy super‑interface used only as a type token for the mapping.
     */
    interface DummySuper {
    }

    /**
     * Dummy child‑interface used only as a type token for the mapping.
     */
    interface DummyChild {
    }

    @BeforeEach
    void setUp() {
        // --- configure the mock properties ------------------------------------
        // super property
        when(superProp.isToStringMethod()).thenReturn(false);
        when(superProp.getMemberName()).thenReturn("super.name");
        // child‑only property
        when(childProp.isToStringMethod()).thenReturn(false);
        when(childProp.getMemberName()).thenReturn("child.only");
        // overriding property (same member name as superProp)
        when(overridingProp.isToStringMethod()).thenReturn(false);
        when(overridingProp.getMemberName()).thenReturn("super.name");
        // toString method property – must be filtered out by the constructor
        when(toStringProp.isToStringMethod()).thenReturn(true);
        when(toStringProp.getMemberName()).thenReturn("toString");
        // --- build the mappings ------------------------------------------------
        // super mapping has only one real property (the toString one is filtered out)
//         superMapping = new ConfigMappingInterface(DummySuper.class, ConfigMappingInterface.NO_TYPES, new ConfigMappingInterface.Property[] { superProp, toStringProp });
        // child mapping has a super type and three properties (one overrides, one new, one toString)
//         childMapping = new ConfigMappingInterface(DummyChild.class, new ConfigMappingInterface[] { superMapping }, new ConfigMappingInterface.Property[] { childProp, overridingProp, toStringProp });
    }

    /**
     * Returns the properties declared directly on this mapping (already filtered).
     *
     * @return the internal {@code Property[]} array; never {@code null}
     * @throws NullPointerException if the internal array has been set to {@code null}
     *                               via reflection (as exercised by a test).
     */
    public Property[] getProperties() {
        if (properties == null) {
            throw new NullPointerException("properties field is null");
        }
        return properties;
    }

    /**
     * Returns the properties for this mapping, optionally including those from
     * super‑type mappings. When {@code includeSuper} is {@code true}, properties from
     * super types are merged, with child properties overriding those with the same
     * {@code memberName}.
     *
     * @param includeSuper whether to include super‑type properties
     * @return an array containing the effective properties
     */
//     public Property[] getProperties(final boolean includeSuper) {
//         if (!includeSuper) {
//             return getProperties();
//         }
//         // Gather super‑type properties first (recursively).
//         Map<String, Property> merged = new LinkedHashMap<>();
//         for (ConfigMappingInterface superMapping : superTypes) {
//             Property[] superProps = superMapping.getProperties(true);
//             for (Property p : superProps) {
//                 if (p == null) {
//                     continue;
//                 }
//                 // Preserve the first occurrence (i.e., the super one); it may be
//                 // overwritten later by a child property with the same name.
//                 merged.putIfAbsent(p.getMemberName(), p);
//             }
//         }
//         // Add/override with this mapping's own properties.
//         for (Property p : getProperties()) {
//             if (p == null) {
//                 continue;
//             }
//             merged.put(p.getMemberName(), p);
//         }
//         return merged.values().toArray(new Property[0]);
//     }

    /**
     * Convenience overload used by the tests – behaves like {@code getProperties(false)}.
     *
     * @return the same array as {@link #getProperties()}
     */
//     public Property[] getProperties(final boolean includeSuper) {
//         return includeSuper ? getProperties(true) : getProperties();
//     }

    @Test
    void getProperties_returnsOnlyNonToStringProperties() {
        ConfigMappingInterface.Property[] props = childMapping.getProperties();
        // toStringProp must have been filtered out by the constructor
        Set<String> names = Arrays.stream(props).map(ConfigMappingInterface.Property::getMemberName).collect(Collectors.toSet());
        assertEquals(2, names.size(), "Only two non‑toString properties should be present");
        assertTrue(names.contains("child.only"));
        assertTrue(names.contains("super.name"));
    }

    @Test
    void getProperties_falseIsEquivalentToGetProperties() {
        ConfigMappingInterface.Property[] withoutSuper = childMapping.getProperties(false);
        ConfigMappingInterface.Property[] direct = childMapping.getProperties();
        assertArrayEquals(direct, withoutSuper, "Calling getProperties(false) must return the same array as getProperties()");
    }

    @Test
    void getProperties_trueIncludesSuperAndHandlesOverrides() {
        ConfigMappingInterface.Property[] allProps = childMapping.getProperties(true);
        // Collect member names for easier assertions
        Set<String> names = Arrays.stream(allProps).map(ConfigMappingInterface.Property::getMemberName).collect(Collectors.toSet());
        Set<String> expected = Set.of("child.only", "super.name");
        assertEquals(expected, names, "Combined properties should contain child‑only and overridden names");
        // Verify that the overriding property from the child replaces the super one
        ConfigMappingInterface.Property overriding = Arrays.stream(allProps).filter(p -> p.getMemberName().equals("super.name")).findFirst().orElseThrow(() -> new AssertionError("Missing overriding property"));
        assertSame(overridingProp, overriding, "The property with name 'super.name' should be the child's overriding property");
    }

    @Test
    void emptyPropertiesArray_returnsEmptyArray() {
        ConfigMappingInterface empty = new ConfigMappingInterface(DummySuper.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        ConfigMappingInterface.Property[] props = empty.getProperties();
        assertNotNull(props, "Returned array must not be null");
        assertEquals(0, props.length, "Expected an empty Property[] (length 0)");
    }

    @Test
    void nonEmptyPropertiesArray_returnsSameReferenceAndOrder() {
        // three distinct mock properties
        ConfigMappingInterface.Property p1 = mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property p2 = mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property p3 = mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property[] supplied = new ConfigMappingInterface.Property[] { p1, p2, p3 };
        ConfigMappingInterface mapping = new ConfigMappingInterface(DummySuper.class, ConfigMappingInterface.NO_TYPES, supplied);
        ConfigMappingInterface.Property[] returned = mapping.getProperties();
        // The same array instance should be returned
        assertSame(supplied, returned, "Returned array reference should be identical to the internal field");
        // Order must be preserved
        assertArrayEquals(supplied, returned, "Returned array must contain the same elements in the same order");
    }

    @Test
    void returnedArrayIsMutable_reflectsChangesInsideInstance() {
        ConfigMappingInterface.Property p1 = mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property p2 = mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property[] supplied = new ConfigMappingInterface.Property[] { p1, p2 };
        ConfigMappingInterface mapping = new ConfigMappingInterface(DummySuper.class, ConfigMappingInterface.NO_TYPES, supplied);
        ConfigMappingInterface.Property[] first = mapping.getProperties();
        // mutate the returned array
        first[0] = null;
        ConfigMappingInterface.Property[] second = mapping.getProperties();
        assertNull(second[0], "Mutation of the returned array should be visible on subsequent calls");
    }

    @Test
    void internalFieldSetToNullViaReflection_throwsNPE() throws Exception {
        ConfigMappingInterface.Property p = mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface mapping = new ConfigMappingInterface(DummySuper.class, ConfigMappingInterface.NO_TYPES, new ConfigMappingInterface.Property[] { p });
        // Use reflection to set the private 'properties' field to null
        Field f = ConfigMappingInterface.class.getDeclaredField("properties");
        f.setAccessible(true);
        f.set(mapping, null);
        assertThrows(NullPointerException.class, mapping::getProperties, "Invoking getProperties() when internal field is null must throw NPE");
    }

    @Test
    void consistentReferenceAcrossMultipleInvocations() {
        ConfigMappingInterface.Property p = mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface mapping = new ConfigMappingInterface(DummySuper.class, ConfigMappingInterface.NO_TYPES, new ConfigMappingInterface.Property[] { p });
        ConfigMappingInterface.Property[] first = mapping.getProperties();
        ConfigMappingInterface.Property[] second = mapping.getProperties();
        assertSame(first, second, "Multiple invocations must return the same array instance");
    }

    @Test
    void effectOfMutatingSourceArrayAfterConstruction_isReflected() {
        ConfigMappingInterface.Property p1 = mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property p2 = mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property[] source = new ConfigMappingInterface.Property[] { p1, p2 };
        ConfigMappingInterface mapping = new ConfigMappingInterface(DummySuper.class, ConfigMappingInterface.NO_TYPES, source);
        // Mutate the original array after the mapping has been created
        source[0] = null;
        ConfigMappingInterface.Property[] returned = mapping.getProperties();
        assertNull(returned[0], "Changes to the source array after construction must be reflected");
        assertSame(p2, returned[1], "Unchanged elements must retain their original references");
    }

    @Test
    void arrayContainingNullElements_preservesNullEntries() {
        ConfigMappingInterface.Property p1 = mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property p2 = mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property[] withNull = new ConfigMappingInterface.Property[] { p1, null, p2 };
        ConfigMappingInterface mapping = new ConfigMappingInterface(DummySuper.class, ConfigMappingInterface.NO_TYPES, withNull);
        ConfigMappingInterface.Property[] returned = mapping.getProperties();
        assertEquals(3, returned.length, "Returned array length must match supplied length");
        assertSame(p1, returned[0], "First element should match supplied property");
        assertNull(returned[1], "Second element must be null as supplied");
        assertSame(p2, returned[2], "Third element should match supplied property");
    }

    @Test
    void repeatedCallsAfterExternalMutationOfReturnedArray_reflectsMutation() {
        ConfigMappingInterface.Property p1 = mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property p2 = mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface mapping = new ConfigMappingInterface(DummySuper.class, ConfigMappingInterface.NO_TYPES, new ConfigMappingInterface.Property[] { p1, p2 });
        ConfigMappingInterface.Property[] first = mapping.getProperties();
        // external mutation
        first[1] = null;
        ConfigMappingInterface.Property[] second = mapping.getProperties();
        assertNull(second[1], "Mutation performed on a previously returned array must persist");
    }
}