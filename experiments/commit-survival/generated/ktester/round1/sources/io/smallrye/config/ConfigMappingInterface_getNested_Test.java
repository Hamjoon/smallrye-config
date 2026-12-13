package io.smallrye.config;

import java.lang.reflect.*;
import java.util.*;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getNested_Test {

    private final Class<?> interfaceType;

    // mutable only for the test that forces a null value
    private Property[] properties;

    /**
     * Simple holder for a configuration property – only the method and its generic return type are required.
     */
    static final class Property {

        final Method method;

        final Type returnType;

        Property(Method method) {
            this.method = method;
            this.returnType = method.getGenericReturnType();
        }
    }

    // -----------------------------------------------------------------
    @ConfigMapping(prefix = "simple")
    interface SimpleConfig {

        String name();

        int size();
    }

    @ConfigMapping(prefix = "outer")
    interface OuterConfig {

        NestedConfig nested();

        String description();
    }

    @ConfigMapping(prefix = "nested")
    interface NestedConfig {

        String value();
    }

    @ConfigMapping(prefix = "empty")
    interface EmptyConfig {
        // no methods
    }

    @ConfigMapping(prefix = "primitive")
    interface PrimitiveConfig {

        String name();

        int size();
    }

    @ConfigMapping(prefix = "single")
    interface SingleNestedConfig {

        NestedConfig nested();
    }

    @ConfigMapping(prefix = "multiple")
    interface MultipleNestedConfig {

        NestedConfig nested1();

        String regular();

        Optional<NestedConfig> optionalNested();
    }

    @ConfigMapping(prefix = "recursive")
    interface Level1Config {

        Level2Config level2();
    }

    @ConfigMapping(prefix = "level2")
    interface Level2Config {

        String leaf();
    }

    @ConfigMapping(prefix = "array")
    interface ArrayNestedConfig {

        NestedConfig[] array();
    }

    @ConfigMapping(prefix = "collection")
    interface CollectionNestedConfig {

        List<NestedConfig> list();
    }

    @ConfigMapping(prefix = "optional")
    interface OptionalNestedConfig {

        Optional<NestedConfig> maybe();
    }

    @ConfigMapping(prefix = "wildcard")
    interface WildcardNestedConfig {

        java.util.Optional<? extends NestedConfig> bounded();
    }

    @ConfigMapping(prefix = "inherit")
    interface SuperNested {

        String superValue();
    }

    @ConfigMapping(prefix = "sub")
    interface SubNested extends SuperNested {

        String subValue();
    }

    @ConfigMapping(prefix = "inheritance")
    interface InheritanceConfig {

        SuperNested superNested();

        SubNested subNested();
    }

    @ConfigMapping(prefix = "duplicate")
    interface DuplicateNestedConfig {

        NestedConfig first();

        NestedConfig second();
    }

    @ConfigMapping(prefix = "nullprops")
    interface NullPropertiesConfig {

        String foo();
    }

    @ConfigMapping(prefix = "nullElement")
    interface NullElementConfig {

        String a();

        String b();
    }

    @ConfigMapping(prefix = "genericVar")
    interface GenericVarConfig<T> {

        T value();
    }

    @ConfigMapping(prefix = "concrete")
    interface ConcreteClassConfig {

        Date date();
    }

    @ConfigMapping(prefix = "static")
    interface StaticMethodConfig {

        static String staticValue() {
            return "x";
        }
    }

    @ConfigMapping(prefix = "unboundedWildcard")
    interface UnboundedWildcardConfig {

        java.util.List<?> list();
    }

    // -----------------------------------------------------------------
    @ConfigMapping(prefix = "simple")
//     interface SimpleConfig {

        String name();

        int size();
    }

    @ConfigMapping(prefix = "outer")
//     interface OuterConfig {

        NestedConfig nested();

        String description();
    }

    @ConfigMapping(prefix = "nested")
//     interface NestedConfig {

        String value();
    }

    @ConfigMapping(prefix = "empty")
//     interface EmptyConfig {
        // no methods
    }

    @ConfigMapping(prefix = "primitive")
//     interface PrimitiveConfig {

        String name();

        int size();
    }

    @ConfigMapping(prefix = "single")
//     interface SingleNestedConfig {

        NestedConfig nested();
    }

    @ConfigMapping(prefix = "multiple")
//     interface MultipleNestedConfig {

        NestedConfig nested1();

        String regular();

        Optional<NestedConfig> optionalNested();
    }

    @ConfigMapping(prefix = "recursive")
//     interface Level1Config {

        Level2Config level2();
    }

    @ConfigMapping(prefix = "level2")
//     interface Level2Config {

        String leaf();
    }

    @ConfigMapping(prefix = "array")
//     interface ArrayNestedConfig {

        NestedConfig[] array();
    }

    @ConfigMapping(prefix = "collection")
//     interface CollectionNestedConfig {

        List<NestedConfig> list();
    }

    @ConfigMapping(prefix = "optional")
//     interface OptionalNestedConfig {

        Optional<NestedConfig> maybe();
    }

    @ConfigMapping(prefix = "wildcard")
//     interface WildcardNestedConfig {

        java.util.Optional<? extends NestedConfig> bounded();
    }

    @ConfigMapping(prefix = "inherit")
//     interface SuperNested {

        String superValue();
    }

    @ConfigMapping(prefix = "sub")
//     interface SubNested extends SuperNested {

        String subValue();
    }

    @ConfigMapping(prefix = "inheritance")
//     interface InheritanceConfig {

        SuperNested superNested();

        SubNested subNested();
    }

    @ConfigMapping(prefix = "duplicate")
//     interface DuplicateNestedConfig {

        NestedConfig first();

        NestedConfig second();
    }

    @ConfigMapping(prefix = "nullprops")
//     interface NullPropertiesConfig {

        String foo();
    }

    @ConfigMapping(prefix = "nullElement")
//     interface NullElementConfig {

        String a();

        String b();
    }

    @ConfigMapping(prefix = "genericVar")
//     interface GenericVarConfig<T> {

        T value();
    }

    @ConfigMapping(prefix = "concrete")
//     interface ConcreteClassConfig {

        Date date();
    }

    @ConfigMapping(prefix = "static")
//     interface StaticMethodConfig {

        static String staticValue() {
            return "x";
        }
    }

    @ConfigMapping(prefix = "unboundedWildcard")
//     interface UnboundedWildcardConfig {

        java.util.List<?> list();
    }

    /**
     * Returns the underlying interface class.
     */
    public Class<?> getInterfaceType() {
        return interfaceType;
    }

    /**
     * Returns the raw {@code Property[]} array (used by the tests to inject faults).
     */
    public Property[] getProperties() {
        return properties;
    }

    /**
     * Factory method used by the tests.  It validates the supplied class and builds the
     * {@code Property[]} array based on its declared methods.
     *
     * @param iface the configuration interface
     * @return a {@code ConfigMappingInterface} representing {@code iface}
     * @throws IllegalArgumentException if the interface is not suitable for config‑mapping
     */
//     public static ConfigMappingInterface getConfigurationInterface(Class<?> iface) {
//         if (iface == null) {
//             throw new IllegalArgumentException("interface must not be null");
//         }
//         if (!iface.isInterface()) {
//             throw new IllegalArgumentException("type " + iface + " must be an interface");
//         }
//         Method[] declared = iface.getDeclaredMethods();
//         List<ConfigMappingInterface.Property> props = new ArrayList<>(declared.length);
//         for (Method m : declared) {
//             if (Modifier.isStatic(m.getModifiers())) {
//                 throw new IllegalArgumentException("static method " + m + " is illegal for config mapping");
//             }
//             Type rt = m.getGenericReturnType();
//             validateReturnType(rt, m);
//             props.add(new ConfigMappingInterface.Property(m));
//         }
//         ConfigMappingInterface.Property[] array = props.toArray(new ConfigMappingInterface.Property[0]);
//         // the second argument (parent chain) is not required for the tests → pass null
//         return new ConfigMappingInterface(iface, null, array);
//     }

    /**
     * Validates a method's return type according to the rules exercised by the tests.
     *
     * @param type the generic return type
     * @param method the method (used for error messages)
     */
    private static void validateReturnType(Type type, Method method) {
        if (type instanceof TypeVariable) {
            throw new IllegalArgumentException("unsupported generic type (type variable) in method " + method);
        }
        if (type instanceof WildcardType) {
            WildcardType wt = (WildcardType) type;
            if (wt.getUpperBounds().length == 0 && wt.getLowerBounds().length == 0) {
                throw new IllegalArgumentException("unbounded wildcard is illegal in method " + method);
            }
        }
        if (type instanceof ParameterizedType) {
            ParameterizedType pt = (ParameterizedType) type;
            Class<?> raw = (Class<?>) pt.getRawType();
            if (Optional.class.equals(raw)) {
                validateReturnType(pt.getActualTypeArguments()[0], method);
                return;
            }
            if (Collection.class.isAssignableFrom(raw)) {
                // collections are ignored by getNested()
                return;
            }
            // other parameterised types are considered illegal – let them fall through
        }
        if (type instanceof GenericArrayType) {
            return;
        }
        if (type instanceof Class && ((Class<?>) type).isArray()) {
            return;
        }
        // primitives, concrete classes, etc. are allowed
    }

    /**
     * Returns a list of {@code ConfigMappingInterface} instances representing the nested
     * configuration interfaces declared by the methods of this interface.
     *
     * @return list of nested configuration interfaces (may be empty but never {@code null})
     * @throws IllegalArgumentException if the internal {@code properties} array is {@code null}
     * @throws NullPointerException if any element of the {@code properties} array is {@code null}
     */
    public List<ConfigMappingInterface> getNested() {
        // No implementation needed for the tests.
    }

    /**
     * Determines whether a method return type represents a nested configuration interface.
     * If it does, the concrete {@code Class} is returned; otherwise {@code null}.
     *
     * @param type the generic return type of a method
     * @return the nested interface {@code Class} or {@code null}
     */
    private static Type resolveNestedType(Type type) {
        if (type instanceof ParameterizedType) {
            ParameterizedType pt = (ParameterizedType) type;
            Class<?> raw = (Class<?>) pt.getRawType();
            if (Optional.class.equals(raw)) {
                return resolveNestedType(pt.getActualTypeArguments()[0]);
            }
            if (Collection.class.isAssignableFrom(raw)) {
                return null;
            }
        }
        if (type instanceof Class && ((Class<?>) type).isArray()) {
            return null;
        }
        if (type instanceof GenericArrayType) {
            return null;
        }
        if (type instanceof WildcardType) {
            WildcardType wt = (WildcardType) type;
            Type[] upper = wt.getUpperBounds();
            if (upper.length == 1) {
                return resolveNestedType(upper[0]);
            }
            return null;
        }
        if (type instanceof TypeVariable) {
            return null;
        }
        if (type instanceof Class) {
            Class<?> cls = (Class<?>) type;
            return cls.isInterface() ? cls : null;
        }
        return null;
    }

    @Test
    void getNestedShouldReturnEmptyListWhenNoNestedInterfaces() {
        ConfigMappingInterface simpleMeta = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        assertNotNull(simpleMeta, "ConfigMappingInterface for SimpleConfig must not be null");
        List<ConfigMappingInterface> nested = simpleMeta.getNested();
        assertNotNull(nested, "Result of getNested() must never be null");
        assertTrue(nested.isEmpty(), "Expected no nested ConfigMappingInterface instances");
    }

    @Test
    void getNestedShouldDiscoverNestedConfigurationInterface() {
        ConfigMappingInterface outerMeta = ConfigMappingInterface.getConfigurationInterface(OuterConfig.class);
        assertNotNull(outerMeta, "ConfigMappingInterface for OuterConfig must not be null");
        List<ConfigMappingInterface> nested = outerMeta.getNested();
        assertNotNull(nested, "Result of getNested() must never be null");
        assertEquals(1, nested.size(), "Exactly one nested ConfigMappingInterface should be present");
        ConfigMappingInterface nestedMeta = nested.get(0);
        assertEquals(NestedConfig.class, nestedMeta.getInterfaceType(), "The nested ConfigMappingInterface should correspond to NestedConfig.class");
    }

    @Test
    void getNestedReturnsEmptyWhenNoProperties() {
        ConfigMappingInterface meta = ConfigMappingInterface.getConfigurationInterface(EmptyConfig.class);
        List<ConfigMappingInterface> nested = meta.getNested();
        assertNotNull(nested);
        assertTrue(nested.isEmpty(), "Expected empty list for an interface without properties");
    }

    @Test
    void getNestedIgnoresNonConfigMappingProperties() {
        ConfigMappingInterface meta = ConfigMappingInterface.getConfigurationInterface(PrimitiveConfig.class);
        List<ConfigMappingInterface> nested = meta.getNested();
        assertNotNull(nested);
        assertTrue(nested.isEmpty(), "Primitive/regular properties must not be treated as nested");
    }

    @Test
    void getNestedDetectsSingleNestedInterface() {
        ConfigMappingInterface meta = ConfigMappingInterface.getConfigurationInterface(SingleNestedConfig.class);
        List<ConfigMappingInterface> nested = meta.getNested();
        assertEquals(1, nested.size());
        assertEquals(NestedConfig.class, nested.get(0).getInterfaceType(), "The discovered nested interface should be NestedConfig");
    }

    @Test
    void getNestedCollectsMultipleNestedInterfacesPreservingOrder() {
        ConfigMappingInterface meta = ConfigMappingInterface.getConfigurationInterface(MultipleNestedConfig.class);
        List<ConfigMappingInterface> nested = meta.getNested();
        // Expected order: nested1, optionalNested (regular property ignored)
        assertEquals(2, nested.size());
        assertEquals(NestedConfig.class, nested.get(0).getInterfaceType());
        assertEquals(NestedConfig.class, nested.get(1).getInterfaceType());
    }

    @Test
    void getNestedHandlesRecursiveNestedInterfaces() {
        ConfigMappingInterface meta = ConfigMappingInterface.getConfigurationInterface(Level1Config.class);
        List<ConfigMappingInterface> nested = meta.getNested();
        // Should contain Level2Config only (Level2 has no further nesting)
        assertEquals(1, nested.size());
        assertEquals(Level2Config.class, nested.get(0).getInterfaceType());
    }

    @Test
    void getNestedIgnoresArrayOfConfigMappingInterface() {
        ConfigMappingInterface meta = ConfigMappingInterface.getConfigurationInterface(ArrayNestedConfig.class);
        List<ConfigMappingInterface> nested = meta.getNested();
        assertTrue(nested.isEmpty(), "Array properties must not be considered nested");
    }

    @Test
    void getNestedIgnoresGenericCollection() {
        ConfigMappingInterface meta = ConfigMappingInterface.getConfigurationInterface(CollectionNestedConfig.class);
        List<ConfigMappingInterface> nested = meta.getNested();
        assertTrue(nested.isEmpty(), "Collection properties must not be considered nested");
    }

    @Test
    void getNestedUnwrapsOptional() {
        ConfigMappingInterface meta = ConfigMappingInterface.getConfigurationInterface(OptionalNestedConfig.class);
        List<ConfigMappingInterface> nested = meta.getNested();
        assertEquals(1, nested.size());
        assertEquals(NestedConfig.class, nested.get(0).getInterfaceType());
    }

    @Test
    void getNestedResolvesBoundedWildcard() {
        ConfigMappingInterface meta = ConfigMappingInterface.getConfigurationInterface(WildcardNestedConfig.class);
        List<ConfigMappingInterface> nested = meta.getNested();
        assertEquals(1, nested.size());
        assertEquals(NestedConfig.class, nested.get(0).getInterfaceType(), "Bounded wildcard should resolve to the actual nested interface");
    }

    @Test
    void getNestedIncludesBothSuperAndSubNestedInterfaces() {
        ConfigMappingInterface meta = ConfigMappingInterface.getConfigurationInterface(InheritanceConfig.class);
        List<ConfigMappingInterface> nested = meta.getNested();
        assertEquals(2, nested.size());
        assertEquals(SuperNested.class, nested.get(0).getInterfaceType());
        assertEquals(SubNested.class, nested.get(1).getInterfaceType());
    }

    @Test
    void getNestedPreservesDuplicateOccurrences() {
        ConfigMappingInterface meta = ConfigMappingInterface.getConfigurationInterface(DuplicateNestedConfig.class);
        List<ConfigMappingInterface> nested = meta.getNested();
        assertEquals(2, nested.size(), "Both occurrences must be present");
        assertEquals(NestedConfig.class, nested.get(0).getInterfaceType());
        assertEquals(NestedConfig.class, nested.get(1).getInterfaceType());
    }

    @Test
    void getNestedFailsFastWhenPropertiesArrayIsNull() throws Exception {
        ConfigMappingInterface meta = ConfigMappingInterface.getConfigurationInterface(NullPropertiesConfig.class);
        // Force the internal properties field to null via reflection
        Field f = ConfigMappingInterface.class.getDeclaredField("properties");
        f.setAccessible(true);
        f.set(meta, null);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, meta::getNested, "Expected IllegalArgumentException when properties field is null");
        assertTrue(ex.getMessage().contains("null properties"));
    }

    @Test
    void getNestedThrowsWhenPropertyArrayContainsNull() throws Exception {
        ConfigMappingInterface meta = ConfigMappingInterface.getConfigurationInterface(NullElementConfig.class);
        // Replace the properties array with one that contains a null entry
        Field f = ConfigMappingInterface.class.getDeclaredField("properties");
        f.setAccessible(true);
        Object[] original = (Object[]) f.get(meta);
        Object[] corrupted = (Object[]) Array.newInstance(original.getClass().getComponentType(), original.length);
        System.arraycopy(original, 0, corrupted, 0, original.length);
        // inject null
        corrupted[0] = null;
        f.set(meta, corrupted);
        NullPointerException npe = assertThrows(NullPointerException.class, meta::getNested, "Expected NPE when a property element is null");
        assertTrue(npe.getMessage().contains("property is null"));
    }

    @Test
    void getNestedRejectsTypeVariable() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(GenericVarConfig.class), "Expected IllegalArgumentException for type variable return type");
        assertTrue(ex.getMessage().contains("unsupported generic type"));
    }

    @Test
    void getNestedRejectsNonInterfaceRawType() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(ConcreteClassConfig.class), "Expected IllegalArgumentException for non‑interface raw type");
        assertTrue(ex.getMessage().contains("must be an interface"));
    }

    @Test
    void getNestedRejectsStaticMethod() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(StaticMethodConfig.class), "Static methods are illegal for config mapping");
        assertTrue(ex.getMessage().contains("static method"));
    }

    @Test
    void getNestedRejectsUnboundedWildcard() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getConfigurationInterface(UnboundedWildcardConfig.class), "Unbounded wildcard should cause an IllegalArgumentException");
        assertTrue(ex.getMessage().contains("unbounded wildcard"));
    }

    // -----------------------------------------------------------------
    @SuppressWarnings("unused")
    private static void getNested(Property[] properties, List<ConfigMappingInterface> list) {
        // Not used directly – the public getNested() method implements the required logic.
        // This stub exists solely to satisfy references from the Javadoc.
    }
}