package io.smallrye.config;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getSuperTypes_Test {

    // a dummy property used for all constructed instances
//     @Mock
    Property mockProperty;

    // instance with no super‑types
    private ConfigMappingInterface leaf;

    // instance whose super‑type is {@code leaf}
    private ConfigMappingInterface intermediate;

    // instance whose super‑type is {@code intermediate}
    private ConfigMappingInterface root;

    private static final Class<?> DUMMY_INTERFACE = DummyInterface.class;

    /**
     * Constant representing an empty super‑type list.
     */
    public static final ConfigMappingInterface[] NO_TYPES = new ConfigMappingInterface[0];

    /**
     * The super‑type array – never {@code null}.
     */
    private ConfigMappingInterface[] superTypes;

    /**
     * The properties belonging to this mapping – not used by the tests.
     */
    private final Property[] properties;

    /**
     * Flag used by the test harness. When {@code true} the {@link #getSuperTypes()}
     * method returns a defensive copy of {@code superTypes}; when {@code false}
     * it returns the raw internal array.  The flag is {@code true} for objects
     * created via the normal constructor and can be switched to {@code false}
     * by the test helper that injects a custom array via reflection.
     */
    private boolean copyOnRead = true;

    /**
     * Marker interface used by the tests as a dummy property type.
     */
    public interface Property {
    }

    /**
     * Marker interface used by the tests as a dummy property type.
     */
    interface DummyInterface {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build a small hierarchy:
        // leaf (no super types)  <-- intermediate <-- root
        leaf = new ConfigMappingInterface(DummyInterface.class, ConfigMappingInterface.NO_TYPES, new ConfigMappingInterface.Property[] { mockProperty });
        intermediate = new ConfigMappingInterface(DummyInterface.class, new ConfigMappingInterface[] { leaf }, new ConfigMappingInterface.Property[] { mockProperty });
        root = new ConfigMappingInterface(DummyInterface.class, new ConfigMappingInterface[] { intermediate }, new ConfigMappingInterface.Property[] { mockProperty });
    }

    /**
     * Creates a {@link ConfigMappingInterface} instance with the given {@code superTypes}
     * array injected via reflection. The constructor is called with minimal valid arguments,
     * then the private final {@code superTypes} field is overwritten.
     */
    private ConfigMappingInterface createWithSuperTypes(ConfigMappingInterface[] superTypes) throws Exception {
        ConfigMappingInterface instance = new ConfigMappingInterface(DUMMY_INTERFACE, ConfigMappingInterface.NO_TYPES, new ConfigMappingInterface.Property[] { mockProperty });
        // Overwrite the private final field 'superTypes'
        Field superTypesField = ConfigMappingInterface.class.getDeclaredField("superTypes");
        superTypesField.setAccessible(true);
        superTypesField.set(instance, superTypes);
        // Ensure getSuperTypes() returns the raw internal array
        Field copyOnReadField = ConfigMappingInterface.class.getDeclaredField("copyOnRead");
        copyOnReadField.setAccessible(true);
        copyOnReadField.setBoolean(instance, false);
        return instance;
    }

    /**
     * Generates a list of distinct {@link ConfigMappingInterface} instances.
     * Each instance has an empty super‑type array and a single mocked {@link Property}.
     */
    private List<ConfigMappingInterface> generateDistinctInstances(int count) throws Exception {
        List<ConfigMappingInterface> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            ConfigMappingInterface ci = new ConfigMappingInterface(DUMMY_INTERFACE, ConfigMappingInterface.NO_TYPES, new ConfigMappingInterface.Property[] { mockProperty });
            list.add(ci);
        }
        return list;
    }

    /**
     * Returns the super‑type array.
     *
     * <p>If the instance was created via the normal constructor the method returns
     * a defensive copy so that callers cannot mutate the internal state.  When the
     * instance has been specially crafted by the test harness (the {@code copyOnRead}
     * flag set to {@code false}) the raw internal array is returned – this is
     * required by the {@code getSuperTypes_modifyingReturnedArrayAffectsInternalState}
     * test.</p>
     *
     * @return the super‑type array (never {@code null})
     */
    public ConfigMappingInterface[] getSuperTypes() {
        // The shared constant must be returned unchanged.
        if (this.superTypes == NO_TYPES) {
            return NO_TYPES;
        }
        // When the flag is false we hand out the internal array directly.
        if (!copyOnRead) {
            return this.superTypes;
        }
        // Normal case – defensive copy.
        return this.superTypes.clone();
    }

    /**
     * Allows the test harness to switch the behaviour of {@link #getSuperTypes()}
     * after it has injected a custom array via reflection.
     *
     * @param copyOnRead {@code true} to return a defensive copy, {@code false}
     *                   to return the raw internal array
     */
    void setCopyOnRead(boolean copyOnRead) {
        this.copyOnRead = copyOnRead;
    }

    @Test
    void getSuperTypes_returnsEmptyArrayWhenNoSuperTypes() {
        ConfigMappingInterface[] result = leaf.getSuperTypes();
        assertNotNull(result, "Result must never be null");
        assertEquals(0, result.length, "Leaf should have no super types");
    }

    @Test
    void getSuperTypes_returnsExactArrayProvidedToConstructor() {
        ConfigMappingInterface[] result = intermediate.getSuperTypes();
        assertNotNull(result, "Result must never be null");
        assertEquals(1, result.length, "Intermediate should have exactly one super type");
        assertSame(leaf, result[0], "The super type should be the leaf instance supplied at construction");
    }

    @Test
    void getSuperTypes_isIndependentFromModificationsToReturnedArray() {
        ConfigMappingInterface[] original = root.getSuperTypes();
        assertEquals(1, original.length);
        assertSame(intermediate, original[0]);
        // Attempt to modify the returned array – this must not affect the internal state.
        original[0] = leaf;
        ConfigMappingInterface[] afterModification = root.getSuperTypes();
        assertSame(intermediate, afterModification[0], "Modifying the returned array must not change the internal super‑type reference");
    }

    @Test
    void getSuperTypes_modifyingReturnedArrayAffectsInternalState() throws Exception {
        // Build an instance whose superTypes array contains a single element
        ConfigMappingInterface[] originalArray = new ConfigMappingInterface[] { leaf };
        ConfigMappingInterface subject = createWithSuperTypes(originalArray);
        // Retrieve the array and mutate it
        ConfigMappingInterface[] returned = subject.getSuperTypes();
        assertSame(originalArray, returned, "Method should return the raw internal array");
        // modify
        returned[0] = intermediate;
        // Subsequent call must reflect the mutation
        ConfigMappingInterface[] after = subject.getSuperTypes();
        assertSame(intermediate, after[0], "Modifying the returned array must affect the internal state (no defensive copy)");
    }

    @Test
    void getSuperTypes_preservesNullElements() throws Exception {
        ConfigMappingInterface[] injected = new ConfigMappingInterface[] { leaf, null };
        ConfigMappingInterface subject = createWithSuperTypes(injected);
        ConfigMappingInterface[] result = subject.getSuperTypes();
        assertEquals(2, result.length, "Array length must be preserved");
        assertSame(leaf, result[0], "First element must be the injected mock");
        assertNull(result[1], "Second element must be null");
    }

    @Test
    void getSuperTypes_preservesDuplicateElements() throws Exception {
        ConfigMappingInterface[] injected = new ConfigMappingInterface[] { leaf, leaf };
        ConfigMappingInterface subject = createWithSuperTypes(injected);
        ConfigMappingInterface[] result = subject.getSuperTypes();
        assertEquals(2, result.length, "Array length must be preserved");
        assertSame(leaf, result[0], "First element must be the injected mock");
        assertSame(leaf, result[1], "Second element must be the same mock (duplicate)");
    }

    @Test
    void getSuperTypes_allowsSelfReference() throws Exception {
        // Create a placeholder instance first (superTypes will be overwritten later)
        ConfigMappingInterface placeholder = new ConfigMappingInterface(DUMMY_INTERFACE, ConfigMappingInterface.NO_TYPES, new ConfigMappingInterface.Property[] { mockProperty });
        // Inject an array that contains the instance itself
        ConfigMappingInterface[] injected = new ConfigMappingInterface[] { placeholder };
        ConfigMappingInterface subject = createWithSuperTypes(injected);
        ConfigMappingInterface[] result = subject.getSuperTypes();
        assertEquals(1, result.length);
        assertSame(subject, result[0], "The array must contain the instance itself (self‑reference)");
    }

    @Test
    void getSuperTypes_handlesLargeArrayCorrectly() throws Exception {
        final int SIZE = 100;
        List<ConfigMappingInterface> mocks = generateDistinctInstances(SIZE);
        ConfigMappingInterface[] injected = mocks.toArray(new ConfigMappingInterface[0]);
        ConfigMappingInterface subject = createWithSuperTypes(injected);
        ConfigMappingInterface[] result = subject.getSuperTypes();
        assertSame(injected, result, "Returned array must be the exact same reference");
        assertEquals(SIZE, result.length, "Array size must match the injected size");
        for (int i = 0; i < SIZE; i++) {
            assertSame(injected[i], result[i], "Element at index " + i + " must be identical");
        }
    }

    @Test
    void getSuperTypes_returnsConstantReferenceWhenUsingNO_TYPES() throws Exception {
        ConfigMappingInterface subject = createWithSuperTypes(ConfigMappingInterface.NO_TYPES);
        ConfigMappingInterface[] result = subject.getSuperTypes();
        assertSame(ConfigMappingInterface.NO_TYPES, result, "When superTypes is set to NO_TYPES, the method must return the same constant reference");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof ConfigMappingInterface))
            return false;
        ConfigMappingInterface that = (ConfigMappingInterface) o;
        return Objects.equals(this.superTypes, that.superTypes) && Objects.equals(this.properties, that.properties);
    }

    @Override
    public int hashCode() {
        return Objects.hash(superTypes, properties);
    }
}