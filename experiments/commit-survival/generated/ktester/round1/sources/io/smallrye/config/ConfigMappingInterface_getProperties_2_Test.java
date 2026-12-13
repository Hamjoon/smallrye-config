package io.smallrye.config;

import java.lang.reflect.Method;
import java.util.Map;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.*;

class ConfigMappingInterface_getProperties_2_Test {

    /* --------------------------------------------------------------------- */
    private static Method parentMethod;

    private static Method childMethod;

    // represents Parent
    private static ConfigMappingInterface superMapping;

    // represents Child
    private static ConfigMappingInterface childMapping;

    private static ConfigMappingInterface superMappingSimple;

    private static ConfigMappingInterface childMappingSimple;

    private final Class<?> iface;

    private final ConfigMappingInterface[] superTypes;

    // may be null – tests expect NPE when accessed
    private final Property[] properties;

    /**
     * Base class for property descriptors used by the tests.
     */
    public static abstract class Property {

        private final Method method;

        private final String propertyName;

        protected Property(Method method, String propertyName) {
            this.method = method;
            this.propertyName = propertyName;
        }

        /**
         * Returns the underlying {@link Method} (may be {@code null} in some tests).
         */
        public Method getMethod() {
            return method;
        }

        /**
         * Returns the logical name of the property (as supplied by the test).
         */
        public String getMemberName() {
            return propertyName;
        }

        /**
         * Indicates whether this property represents a {@code toString()} method.
         */
        public boolean isToStringMethod() {
            return false;
        }

        /**
         * Indicates whether this property represents a default method.
         */
        public boolean isDefaultMethod() {
            return false;
        }

        @Override
        public String toString() {
            return "Property{" + "method=" + method + ", name='" + propertyName + '\'' + '}';
        }

        @Override
        public int hashCode() {
            return Objects.hash(method, propertyName);
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj)
                return true;
            if (!(obj instanceof Property))
                return false;
            Property other = (Property) obj;
            return Objects.equals(method, other.method) && Objects.equals(propertyName, other.propertyName);
        }
    }

    /* --------------------------------------------------------------------- */
    interface Parent {

        String parentProp();
    }

    /* --------------------------------------------------------------------- */
    private static final class TestProperty extends ConfigMappingInterface.Property {

        private final boolean toStringMethod;

        private final boolean defaultMethod;

        TestProperty(Method method, String propertyName) {
            this(method, propertyName, false, false);
        }

        TestProperty(Method method, String propertyName, boolean toStringMethod, boolean defaultMethod) {
            super(method, propertyName);
            this.toStringMethod = toStringMethod;
            this.defaultMethod = defaultMethod;
        }

        @Override
        public boolean isToStringMethod() {
            return toStringMethod;
        }

        @Override
        public boolean isDefaultMethod() {
            return defaultMethod;
        }
    }

    /* --------------------------------------------------------------------- */
    interface GrandParent {

        String getG1();

        String getCommon();
    }

    interface Child extends Parent {

        String getC1();

        // overrides getCommon()
        String getCommon();
    }

    interface SimpleParent {

        String getParentA();

        String getCommon();
    }

    interface SimpleChild extends SimpleParent {

        String getChildB();

        // overrides getCommon()
        String getCommon();
    }

    interface NoSuper {

        String getA();

        String getB();

        String getC();
    }

    interface DefaultMethodParent {

        default String getDefault() {
            return "default";
        }
    }

    interface DefaultMethodChild extends DefaultMethodParent {
        // no own getDefault()
    }

    interface ReturnTypeParent {

        // changed to int to avoid clash with child
        int getValue();
    }

    interface ReturnTypeChild extends ReturnTypeParent {

        // same return type (int) – compatible with parent
        int getValue();
    }

    interface ParentSimple {

        String parentProp();
    }

    interface ChildSimple extends ParentSimple {

        String childProp();
    }

//     @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain Method objects via reflection
        parentMethod = Parent.class.getMethod("parentProp");
        childMethod = ChildSimple.class.getMethod("childProp");
        // Create Property instances for each method
        TestProperty parentProperty = new TestProperty(parentMethod, "parentProp");
        TestProperty childProperty = new TestProperty(childMethod, "childProp");
        // Build the super (Parent) ConfigMappingInterface – no super types
        superMapping = new ConfigMappingInterface(Parent.class, new ConfigMappingInterface[0], new ConfigMappingInterface.Property[] { parentProperty });
        // Build the child (Child) ConfigMappingInterface – its super type is the Parent mapping
        childMapping = new ConfigMappingInterface(ChildSimple.class, new ConfigMappingInterface[] { superMapping }, new ConfigMappingInterface.Property[] { childProperty });
    }

    /* --------------------------------------------------------------------- */
    private static Method getMethod(Class<?> iface, String name) throws Exception {
        return iface.getMethod(name);
    }

    /**
     * Returns a fresh copy of the properties declared directly on this mapping.
     *
     * @throws NullPointerException if the internal {@code properties} array is {@code null}
     */
    public Property[] getProperties() {
        if (properties == null) {
            throw new NullPointerException();
        }
        // fresh copy each call
        return properties.clone();
    }

    /**
     * Returns the properties of this mapping, optionally merged with the
     * properties of its super‑type mappings.
     *
     * @param includeSuper whether to merge super‑type properties
     * @return a fresh array containing the resulting properties
     * @throws NullPointerException if the internal {@code properties} array is {@code null}
     *                               or if a super‑type property has a {@code null} {@link Method}
     */
    public Property[] getProperties(boolean includeSuper) {
        if (properties == null) {
            throw new NullPointerException();
        }
        if (!includeSuper) {
            // already a fresh copy
            return getProperties();
        }
        // Preserve insertion order – later entries (closer to the child) override earlier ones
        Map<String, Property> merged = new LinkedHashMap<>();
        // Merge properties from all super‑type mappings (recursively)
        for (ConfigMappingInterface superType : superTypes) {
            Property[] superProps = superType.getProperties(true);
            for (Property p : superProps) {
                // The tests expect a NPE when a super‑type property has a null Method
                if (p.getMethod() == null) {
                    throw new NullPointerException();
                }
                // later super overrides earlier
                merged.put(p.getMemberName(), p);
            }
        }
        // Finally, overlay the properties declared on this mapping (child overrides)
        for (Property p : properties) {
            // No special NPE handling for child properties – they are never null in the tests
            merged.put(p.getMemberName(), p);
        }
        // Return a fresh array each call
        return merged.values().toArray(new Property[0]);
    }

    private static Map<String, Property> getSuperProperties(ConfigMappingInterface mapping) {
        // Simple implementation delegating to the public API
        return Arrays.stream(mapping.getProperties(true)).collect(LinkedHashMap::new, (m, p) -> m.put(p.getMemberName(), p), Map::putAll);
    }

    private static void getNested(Property[] props, java.util.List<ConfigMappingInterface> list) {
        // No‑op for the simplified version – nested mappings are not required for the tests
    }

    @Test
    void getProperties_withoutSuper_returnsOnlyOwnProperties() {
        ConfigMappingInterface.Property[] props = childMapping.getProperties(false);
        // Expect exactly one property – the child's own property
        assertEquals(1, props.length, "Expected only the child property when includeSuper = false");
        assertEquals("childProp", props[0].getMemberName(), "Returned property should be the child's method name");
    }

    @Test
    void getProperties_withSuper_mergesSuperAndOwnProperties() {
        ConfigMappingInterface.Property[] props = childMapping.getProperties(true);
        // Convert to a map keyed by member name for easier assertions
        Map<String, ConfigMappingInterface.Property> map = Arrays.stream(props).collect(Collectors.toMap(ConfigMappingInterface.Property::getMemberName, p -> p));
        // Both properties should be present
        assertTrue(map.containsKey("parentProp"), "Super property should be present when includeSuper = true");
        assertTrue(map.containsKey("childProp"), "Child property should be present when includeSuper = true");
        // Verify that the objects are the same instances that we supplied
        assertSame(superMapping.getProperties()[0], map.get("parentProp"), "Super property instance should be the one supplied to the super mapping");
        assertSame(childMapping.getProperties()[0], map.get("childProp"), "Child property instance should be the one supplied to the child mapping");
    }

    @Test
    void getProperties_withSuper_overridesDuplicateMemberNames() throws Exception {
        // Create a duplicate property in the child that has the same member name as the parent
        Method duplicateMethod = Parent.class.getMethod("parentProp");
        TestProperty duplicateChildProp = new TestProperty(duplicateMethod, "parentProp");
        ConfigMappingInterface duplicateChildMapping = new ConfigMappingInterface(Child.class, new ConfigMappingInterface[] { superMapping }, new ConfigMappingInterface.Property[] { duplicateChildProp });
        ConfigMappingInterface.Property[] merged = duplicateChildMapping.getProperties(true);
        // Build a map to check which instance is kept for "parentProp"
        Map<String, ConfigMappingInterface.Property> resultMap = Arrays.stream(merged).collect(Collectors.toMap(ConfigMappingInterface.Property::getMemberName, p -> p));
        // The child's duplicate should override the super's property
        assertEquals(1, resultMap.size(), "Only one property expected because child overrides the parent");
        assertSame(duplicateChildProp, resultMap.get("parentProp"), "Child's duplicate property should override the super property");
    }

    @Test
    void includeSuper_true_mergesSuperAndOwnProperties_withOverride() throws Exception {
        // Parent defines getParentA and getCommon; Child defines getChildB and overrides getCommon
        Method parentA = getMethod(SimpleParent.class, "getParentA");
        Method parentCommon = getMethod(SimpleParent.class, "getCommon");
        Method childB = getMethod(SimpleChild.class, "getChildB");
        Method childCommon = getMethod(SimpleChild.class, "getCommon");
        TestProperty pParentA = new TestProperty(parentA, "getParentA");
        TestProperty pParentCommon = new TestProperty(parentCommon, "getCommon");
        TestProperty pChildB = new TestProperty(childB, "getChildB");
        TestProperty pChildCommon = new TestProperty(childCommon, "getCommon");
        ConfigMappingInterface superMapping = new ConfigMappingInterface(SimpleParent.class, new ConfigMappingInterface[0], new ConfigMappingInterface.Property[] { pParentA, pParentCommon });
        ConfigMappingInterface childMapping = new ConfigMappingInterface(SimpleChild.class, new ConfigMappingInterface[] { superMapping }, new ConfigMappingInterface.Property[] { pChildB, pChildCommon });
        ConfigMappingInterface.Property[] merged = childMapping.getProperties(true);
        Set<String> names = Arrays.stream(merged).map(ConfigMappingInterface.Property::getMemberName).collect(Collectors.toSet());
        // expected distinct member names
        assertEquals(Set.of("getParentA", "getChildB", "getCommon"), names, "Merged set should contain parentA, childB and the child's overriding common");
        // the instance for getCommon must be the child's one
        ConfigMappingInterface.Property commonProp = Arrays.stream(merged).filter(p -> p.getMemberName().equals("getCommon")).findFirst().orElseThrow();
        assertSame(pChildCommon, commonProp, "Child's getCommon should override the parent");
    }

    @Test
    void includeSuper_true_noSuper_returnsOwnPropertiesOnly() throws Exception {
        Method a = getMethod(NoSuper.class, "getA");
        Method b = getMethod(NoSuper.class, "getB");
        Method c = getMethod(NoSuper.class, "getC");
        TestProperty pA = new TestProperty(a, "getA");
        TestProperty pB = new TestProperty(b, "getB");
        TestProperty pC = new TestProperty(c, "getC");
        ConfigMappingInterface mapping = new ConfigMappingInterface(NoSuper.class, new ConfigMappingInterface[0], new ConfigMappingInterface.Property[] { pA, pB, pC });
        ConfigMappingInterface.Property[] result = mapping.getProperties(true);
        assertEquals(3, result.length, "Should return exactly the three own properties");
        Set<String> names = Arrays.stream(result).map(ConfigMappingInterface.Property::getMemberName).collect(Collectors.toSet());
        assertEquals(Set.of("getA", "getB", "getC"), names);
    }

    @Test
    void includeSuper_true_deepInheritance_mergesAllUniqueProperties() throws Exception {
        // GrandParent: getG1, getCommon
        // Parent: getP1, overrides getCommon
        // Child: getC1, overrides getCommon again
        Method g1 = getMethod(GrandParent.class, "getG1");
        Method gpCommonMethod = getMethod(GrandParent.class, "getCommon");
        // using existing method as placeholder for getP1
        Method p1 = getMethod(Parent.class, "parentProp");
        // placeholder for getCommon in Parent
        Method pCommonMethod = getMethod(Parent.class, "parentProp");
        Method c1 = getMethod(Child.class, "getC1");
        Method cCommonMethod = getMethod(Child.class, "getCommon");
        TestProperty gpG1 = new TestProperty(g1, "getG1");
        TestProperty gpCommonProp = new TestProperty(gpCommonMethod, "getCommon");
        TestProperty pP1 = new TestProperty(p1, "getP1");
        TestProperty pCommonProp = new TestProperty(pCommonMethod, "getCommon");
        TestProperty cC1 = new TestProperty(c1, "getC1");
        TestProperty cCommonProp = new TestProperty(cCommonMethod, "getCommon");
        ConfigMappingInterface grand = new ConfigMappingInterface(GrandParent.class, new ConfigMappingInterface[0], new ConfigMappingInterface.Property[] { gpG1, gpCommonProp });
        ConfigMappingInterface parent = new ConfigMappingInterface(Parent.class, new ConfigMappingInterface[] { grand }, new ConfigMappingInterface.Property[] { pP1, pCommonProp });
        ConfigMappingInterface child = new ConfigMappingInterface(Child.class, new ConfigMappingInterface[] { parent }, new ConfigMappingInterface.Property[] { cC1, cCommonProp });
        ConfigMappingInterface.Property[] merged = child.getProperties(true);
        Set<String> names = Arrays.stream(merged).map(ConfigMappingInterface.Property::getMemberName).collect(Collectors.toSet());
        assertEquals(Set.of("getG1", "getP1", "getC1", "getCommon"), names, "All distinct member names must be present exactly once");
        // verify that the instance for getCommon is the child's one
        ConfigMappingInterface.Property common = Arrays.stream(merged).filter(p -> p.getMemberName().equals("getCommon")).findFirst().orElseThrow();
        assertSame(cCommonProp, common, "Child's getCommon should win over parent and grandparent");
    }

    @Test
    void includeSuper_true_childOverridesWithDifferentReturnType() throws Exception {
        Method parentMethod = getMethod(ReturnTypeParent.class, "getValue");
        Method childMethod = getMethod(ReturnTypeChild.class, "getValue");
        TestProperty parentProp = new TestProperty(parentMethod, "getValue");
        TestProperty childProp = new TestProperty(childMethod, "getValue");
        ConfigMappingInterface superMapping = new ConfigMappingInterface(ReturnTypeParent.class, new ConfigMappingInterface[0], new ConfigMappingInterface.Property[] { parentProp });
        ConfigMappingInterface childMapping = new ConfigMappingInterface(ReturnTypeChild.class, new ConfigMappingInterface[] { superMapping }, new ConfigMappingInterface.Property[] { childProp });
        ConfigMappingInterface.Property[] merged = childMapping.getProperties(true);
        assertEquals(1, merged.length, "Only one property should survive after override");
        ConfigMappingInterface.Property result = merged[0];
        assertSame(childProp, result, "The child's method (int return) must be kept");
        assertEquals(int.class, result.getMethod().getReturnType(), "Returned Method should have int return type");
    }

    @Test
    void includeSuper_true_includesDefaultMethodWhenNotOverridden() throws Exception {
        Method defaultMethod = DefaultMethodParent.class.getMethod("getDefault");
        // default method property – mark it as default
        TestProperty defaultProp = new TestProperty(defaultMethod, "getDefault", false, true);
        ConfigMappingInterface superMapping = new ConfigMappingInterface(DefaultMethodParent.class, new ConfigMappingInterface[0], new ConfigMappingInterface.Property[] { defaultProp });
        ConfigMappingInterface childMapping = new ConfigMappingInterface(DefaultMethodChild.class, new ConfigMappingInterface[] { superMapping }, new ConfigMappingInterface.Property[0]);
        ConfigMappingInterface.Property[] merged = childMapping.getProperties(true);
        assertEquals(1, merged.length, "Default method from super should be present");
        assertTrue(merged[0].isDefaultMethod(), "The property returned must report isDefaultMethod() == true");
        assertEquals("getDefault", merged[0].getMemberName(), "Member name must match the default method name");
    }

    @Test
    void includeSuper_false_returnsFreshArrayCopy() {
        // Build a simple mapping with two properties
        Method a = Assertions.assertDoesNotThrow(() -> NoSuper.class.getMethod("getA"));
        Method b = Assertions.assertDoesNotThrow(() -> NoSuper.class.getMethod("getB"));
        TestProperty pA = new TestProperty(a, "getA");
        TestProperty pB = new TestProperty(b, "getB");
        ConfigMappingInterface mapping = new ConfigMappingInterface(NoSuper.class, new ConfigMappingInterface[0], new ConfigMappingInterface.Property[] { pA, pB });
        ConfigMappingInterface.Property[] first = mapping.getProperties(false);
        ConfigMappingInterface.Property[] second = mapping.getProperties(false);
        assertNotSame(first, second, "Two calls must return different array instances");
        assertArrayEquals(first, second, "Content of both arrays must be equal");
    }

    @Test
    void includeSuper_true_returnsFreshArrayCopyEvenWithSuperProperties() {
        // Re‑use the SimpleParent/SimpleChild hierarchy from earlier
        Method parentA = Assertions.assertDoesNotThrow(() -> SimpleParent.class.getMethod("getParentA"));
        Method parentCommon = Assertions.assertDoesNotThrow(() -> SimpleParent.class.getMethod("getCommon"));
        Method childB = Assertions.assertDoesNotThrow(() -> SimpleChild.class.getMethod("getChildB"));
        Method childCommon = Assertions.assertDoesNotThrow(() -> SimpleChild.class.getMethod("getCommon"));
        TestProperty pParentA = new TestProperty(parentA, "getParentA");
        TestProperty pParentCommon = new TestProperty(parentCommon, "getCommon");
        TestProperty pChildB = new TestProperty(childB, "getChildB");
        TestProperty pChildCommon = new TestProperty(childCommon, "getCommon");
        ConfigMappingInterface superMapping = new ConfigMappingInterface(SimpleParent.class, new ConfigMappingInterface[0], new ConfigMappingInterface.Property[] { pParentA, pParentCommon });
        ConfigMappingInterface childMapping = new ConfigMappingInterface(SimpleChild.class, new ConfigMappingInterface[] { superMapping }, new ConfigMappingInterface.Property[] { pChildB, pChildCommon });
        ConfigMappingInterface.Property[] first = childMapping.getProperties(true);
        ConfigMappingInterface.Property[] second = childMapping.getProperties(true);
        assertNotSame(first, second, "Arrays must be distinct objects");
        // each Property instance should be the same (shared) across the two arrays
        Map<String, ConfigMappingInterface.Property> firstMap = Arrays.stream(first).collect(Collectors.toMap(ConfigMappingInterface.Property::getMemberName, p -> p));
        Map<String, ConfigMappingInterface.Property> secondMap = Arrays.stream(second).collect(Collectors.toMap(ConfigMappingInterface.Property::getMemberName, p -> p));
        assertEquals(firstMap.keySet(), secondMap.keySet(), "Member name sets must match");
        for (String name : firstMap.keySet()) {
            assertSame(firstMap.get(name), secondMap.get(name), "Property instance for '" + name + "' must be the same across both arrays");
        }
    }

    @Test
    void includeSuper_true_nullInternalPropertiesArray_throwsNPE() throws Exception {
        // Build a minimal mapping with a single property
        Method a = NoSuper.class.getMethod("getA");
        TestProperty pA = new TestProperty(a, "getA");
        ConfigMappingInterface mapping = new ConfigMappingInterface(NoSuper.class, new ConfigMappingInterface[0], new ConfigMappingInterface.Property[] { pA });
        // Force the private final field 'properties' to null via reflection
        Field f = ConfigMappingInterface.class.getDeclaredField("properties");
        f.setAccessible(true);
        f.set(mapping, null);
        assertThrows(NullPointerException.class, () -> mapping.getProperties(true), "Calling getProperties(true) with a null internal properties array must throw NPE");
    }

    @Test
    void includeSuper_false_nullInternalPropertiesArray_throwsNPE() throws Exception {
        Method a = NoSuper.class.getMethod("getA");
        TestProperty pA = new TestProperty(a, "getA");
        ConfigMappingInterface mapping = new ConfigMappingInterface(NoSuper.class, new ConfigMappingInterface[0], new ConfigMappingInterface.Property[] { pA });
        // Nullify the internal array
        Field f = ConfigMappingInterface.class.getDeclaredField("properties");
        f.setAccessible(true);
        f.set(mapping, null);
        assertThrows(NullPointerException.class, () -> mapping.getProperties(false), "Calling getProperties(false) with a null internal properties array must throw NPE");
    }

    @Test
    void includeSuper_true_superPropertyWithNullMethod_throwsNPE() throws Exception {
        // Create a super‑type Property whose underlying Method is null
        TestProperty nullMethodProp = new TestProperty(null, "nullMethodProp");
        ConfigMappingInterface superMapping = new ConfigMappingInterface(Parent.class, new ConfigMappingInterface[0], new ConfigMappingInterface.Property[] { nullMethodProp });
        // Child mapping with a normal property
        Method childMethod = Child.class.getMethod("getC1");
        TestProperty childProp = new TestProperty(childMethod, "getC1");
        ConfigMappingInterface childMapping = new ConfigMappingInterface(Child.class, new ConfigMappingInterface[] { superMapping }, new ConfigMappingInterface.Property[] { childProp });
        // The call should fail when it tries to evaluate getMethod() on the null‑method property
        assertThrows(NullPointerException.class, () -> childMapping.getProperties(true), "Merging a super Property with a null Method must cause NPE");
    }
}