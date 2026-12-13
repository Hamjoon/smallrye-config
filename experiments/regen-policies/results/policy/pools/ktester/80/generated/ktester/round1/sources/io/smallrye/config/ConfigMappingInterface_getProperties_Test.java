package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.util.*;
import org.junit.jupiter.api.*;

class ConfigMappingInterface_getProperties_Test {

    /**
     * Cached reflective {@link Method} objects used to build {@link TestProperty} instances.
     */
    private static Method superPropMethod;

    private static Method superCommonMethod;

    private static Method childPropMethod;

    private static Method childCommonMethod;

    private static Method alphaMethod;

    private static Method betaMethod;

    private static Method levelMethod;

    /**
     * Dummy child‑interface extending {@link SuperInterface}.
     */
    interface ChildInterface extends SuperInterface {

        String childProp();

        /**
         * Overrides {@code common()} from {@link SuperInterface}.
         */
        String common();
    }

    /**
     * Simple concrete {@link ConfigMappingInterface.Property} implementation for testing.
     */
    private static final class TestProperty extends ConfigMappingInterface.Property {

        TestProperty(final Method method, final String propertyName) {
            super(method, propertyName);
        }
        // All behaviour required for the test is already provided by the abstract class.
    }

    interface SuperInterface {

        String superProp();

        String common();
    }

    interface GrandParent {

        String alpha();
    }

    interface Parent extends GrandParent {

        String beta();
    }

    interface Leaf extends Parent {

        String level();
    }

    @BeforeAll
    static void setupBeforeAll() throws NoSuchMethodException {
        // Obtain Method objects via reflection – they will be reused in several tests.
        superPropMethod = SuperInterface.class.getMethod("superProp");
        superCommonMethod = SuperInterface.class.getMethod("common");
        childPropMethod = ChildInterface.class.getMethod("childProp");
        childCommonMethod = ChildInterface.class.getMethod("common");
        superPropMethod = SuperInterface.class.getMethod("superProp");
        superCommonMethod = SuperInterface.class.getMethod("common");
        childPropMethod = ChildInterface.class.getMethod("childProp");
        childCommonMethod = ChildInterface.class.getMethod("common");
        alphaMethod = GrandParent.class.getMethod("alpha");
        betaMethod = Parent.class.getMethod("beta");
        levelMethod = Leaf.class.getMethod("level");
    }

    /**
     * Verify that {@code getProperties()} returns exactly the properties supplied to the constructor
     * when there are no super‑types.
     */
    @Test
    void getPropertiesWithoutSuperTypes() {
        // Build a ConfigMappingInterface with two properties.
        ConfigMappingInterface mapping = new ConfigMappingInterface(SuperInterface.class, new ConfigMappingInterface[0], new ConfigMappingInterface.Property[] { new TestProperty(superPropMethod, null), new TestProperty(superCommonMethod, null) });
        ConfigMappingInterface.Property[] result = mapping.getProperties();
        // Expect exactly two properties, matching the ones we supplied.
        assertEquals(2, result.length, "Unexpected number of properties");
        Set<String> memberNames = new HashSet<>();
        for (ConfigMappingInterface.Property p : result) {
            memberNames.add(p.getMemberName());
        }
        assertTrue(memberNames.containsAll(Arrays.asList("superProp", "common")), "Resulting property set does not contain expected member names");
    }

    /**
     * Verify that super‑type properties are merged and that a child property with the same
     * member name overrides the super‑type property.
     */
    @Test
    void getPropertiesWithSuperTypesAndOverride() {
        // --- Super type ---------------------------------------------------------
        ConfigMappingInterface superMapping = new ConfigMappingInterface(SuperInterface.class, new ConfigMappingInterface[0], new ConfigMappingInterface.Property[] { // superProp
        new TestProperty(superPropMethod, null), // common (will be overridden)
        new TestProperty(superCommonMethod, null) });
        // --- Child type ---------------------------------------------------------
        ConfigMappingInterface childMapping = new ConfigMappingInterface(ChildInterface.class, new ConfigMappingInterface[] { superMapping }, new ConfigMappingInterface.Property[] { // childProp
        new TestProperty(childPropMethod, null), // common (overrides)
        new TestProperty(childCommonMethod, null) });
        ConfigMappingInterface.Property[] merged = childMapping.getProperties();
        // Build a map from member name to the Property instance returned.
        Map<String, ConfigMappingInterface.Property> byName = new HashMap<>();
        for (ConfigMappingInterface.Property p : merged) {
            byName.put(p.getMemberName(), p);
        }
        // Expected member names: superProp, childProp, common (from child)
        Set<String> expectedNames = new HashSet<>(Arrays.asList("superProp", "childProp", "common"));
        assertEquals(expectedNames, byName.keySet(), "Merged property names are incorrect");
        // Verify that the 'common' property comes from the child, not the super type.
        ConfigMappingInterface.Property commonProp = byName.get("common");
        assertSame(childCommonMethod, commonProp.getMethod(), "The 'common' property should be the one defined in the child interface");
    }

    @Test
    void ownPropertiesOnly() {
        ConfigMappingInterface mapping = new ConfigMappingInterface(SuperInterface.class, ConfigMappingInterface.NO_TYPES, new ConfigMappingInterface.Property[] { new TestProperty(superPropMethod, null), new TestProperty(superCommonMethod, null) });
        ConfigMappingInterface.Property[] result = mapping.getProperties();
        assertEquals(2, result.length);
        Set<String> names = new HashSet<>();
        for (var p : result) names.add(p.getMemberName());
        assertEquals(Set.of("superProp", "common"), names);
    }

    @Test
    void inheritedPropertiesOnly() {
        ConfigMappingInterface superMapping = new ConfigMappingInterface(SuperInterface.class, ConfigMappingInterface.NO_TYPES, new ConfigMappingInterface.Property[] { new TestProperty(superPropMethod, null), new TestProperty(superCommonMethod, null) });
        ConfigMappingInterface childMapping = new ConfigMappingInterface(ChildInterface.class, new ConfigMappingInterface[] { superMapping }, ConfigMappingInterface.NO_PROPERTIES);
        ConfigMappingInterface.Property[] result = childMapping.getProperties();
        assertEquals(2, result.length);
        Set<String> names = new HashSet<>();
        for (var p : result) names.add(p.getMemberName());
        assertEquals(Set.of("superProp", "common"), names);
    }

    @Test
    void ownOverridesSuperPreserveOthers() {
        // super: size, timeout
        ConfigMappingInterface superMapping = new ConfigMappingInterface(SuperInterface.class, ConfigMappingInterface.NO_TYPES, new ConfigMappingInterface.Property[] { // pretend "size"
        new TestProperty(superPropMethod, null), // pretend "timeout"
        new TestProperty(superCommonMethod, null) });
        // child defines its own "size" (override) and a new "mode"
        ConfigMappingInterface childMapping = new ConfigMappingInterface(ChildInterface.class, new ConfigMappingInterface[] { superMapping }, new ConfigMappingInterface.Property[] { // pretend "size"
        new TestProperty(childPropMethod, null), // pretend "mode"
        new TestProperty(childCommonMethod, null) });
        ConfigMappingInterface.Property[] result = childMapping.getProperties();
        // Expect three distinct member names (size, timeout, mode)
        Set<String> names = new HashSet<>();
        for (var p : result) names.add(p.getMemberName());
        assertEquals(Set.of("superProp", "childProp", "common"), names);
    }

    @Test
    void multipleInheritanceHierarchy() {
        ConfigMappingInterface grandParent = new ConfigMappingInterface(GrandParent.class, ConfigMappingInterface.NO_TYPES, new ConfigMappingInterface.Property[] { new TestProperty(alphaMethod, null) });
        ConfigMappingInterface parent = new ConfigMappingInterface(Parent.class, new ConfigMappingInterface[] { grandParent }, new ConfigMappingInterface.Property[] { new TestProperty(betaMethod, null) });
        ConfigMappingInterface leaf = new ConfigMappingInterface(Leaf.class, new ConfigMappingInterface[] { parent }, new ConfigMappingInterface.Property[] { new TestProperty(levelMethod, null) });
        ConfigMappingInterface.Property[] result = leaf.getProperties();
        Set<String> names = new HashSet<>();
        for (var p : result) names.add(p.getMemberName());
        assertEquals(Set.of("alpha", "beta", "level"), names);
    }

    @Test
    void returnedArrayIndependence() {
        ConfigMappingInterface mapping = new ConfigMappingInterface(SuperInterface.class, ConfigMappingInterface.NO_TYPES, new ConfigMappingInterface.Property[] { new TestProperty(superPropMethod, null) });
        ConfigMappingInterface.Property[] first = mapping.getProperties();
        assertEquals(1, first.length);
        // Mutate the returned array
        first[0] = null;
        // Second call must return a fresh array with the original property still present
        ConfigMappingInterface.Property[] second = mapping.getProperties();
        assertEquals(1, second.length);
        assertNotNull(second[0], "Internal state was corrupted by external mutation");
        assertEquals("superProp", second[0].getMemberName());
    }

    @Test
    void nullOwnPropertiesArray() throws Exception {
        // Construct instance with a null properties array via reflection
        ConfigMappingInterface mapping = new ConfigMappingInterface(SuperInterface.class, ConfigMappingInterface.NO_TYPES, // temporary non‑null
        ConfigMappingInterface.NO_PROPERTIES);
        // Replace the private final field 'properties' with null
        Field f = ConfigMappingInterface.class.getDeclaredField("properties");
        f.setAccessible(true);
        f.set(mapping, null);
        assertThrows(NullPointerException.class, mapping::getProperties, "Calling getProperties() with a null internal array should throw NPE");
    }

    @Test
    void nullElementInPropertiesArray() {
        ConfigMappingInterface mapping = new ConfigMappingInterface(SuperInterface.class, ConfigMappingInterface.NO_TYPES, // array contains a null entry
        new ConfigMappingInterface.Property[] { null });
        assertThrows(NullPointerException.class, mapping::getProperties, "Iterating over a null property should raise NPE");
    }

    @Test
    void propertyWithNullMethod() {
        ConfigMappingInterface.Property badProp = new TestProperty(null, "any");
        ConfigMappingInterface mapping = new ConfigMappingInterface(SuperInterface.class, ConfigMappingInterface.NO_TYPES, new ConfigMappingInterface.Property[] { badProp });
        // The NPE is thrown inside getProperties() when it tries to call
        // property.getMemberName() which delegates to method.getName().
        assertThrows(NullPointerException.class, mapping::getProperties, "Property with null Method should cause NPE during processing");
    }

    @Test
    void superPropertiesMapNullSimulation() throws Exception {
        // Create a mapping with a super‑type array that contains null.
        // The private static getSuperProperties will attempt to iterate over
        // the super‑types and will encounter a null, leading to a NPE.
        ConfigMappingInterface[] badSuper = new ConfigMappingInterface[] { null };
        ConfigMappingInterface mapping = new ConfigMappingInterface(SuperInterface.class, badSuper, new ConfigMappingInterface.Property[] { new TestProperty(superPropMethod, null) });
        assertThrows(NullPointerException.class, mapping::getProperties, "A null entry in super‑types should cause NPE when merging properties");
    }
}
