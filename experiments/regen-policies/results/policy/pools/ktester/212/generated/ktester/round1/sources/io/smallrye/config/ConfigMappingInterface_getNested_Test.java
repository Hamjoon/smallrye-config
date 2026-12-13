package io.smallrye.config;

import java.lang.reflect.*;
import java.util.*;
import java.util.function.Function;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getNested_Test {

    // -----------------------------------------------------------------------
    private final Class<?> configClass;

    private final ConfigMappingInterface[] superInterfaces;

    private final Property[] properties;

    /* --------------------------------------------------------------------- */
    @ConfigMapping(prefix = "dummy")
    interface DummyConfig {

        // a simple property – the actual content is irrelevant for the test
        String value();
    }

    @ConfigMapping(prefix = "parent")
    interface ParentConfig {

        // The presence of this method creates a nested configuration interface.
        DummyConfig dummy();
    }

    @ConfigMapping(prefix = "nestedA")
    interface NestedA {

        String a();
    }

    @ConfigMapping(prefix = "nestedB")
    interface NestedB {

        String b();
    }

    @ConfigMapping(prefix = "parentDup")
    interface ParentDup {

        NestedA a1();

        NestedA a2();

        NestedB b();
    }

    @ConfigMapping(prefix = "onlyPrimitives")
    interface OnlyPrimitives {

        int intValue();

        String stringValue();

        boolean boolValue();
    }

    @ConfigMapping(prefix = "listParent")
    interface ParentWithList {

        List<NestedConfig> nestedList();
    }

    @ConfigMapping(prefix = "optionalParent")
    interface ParentWithOptional {

        Optional<NestedConfig> optionalNested();
    }

    @ConfigMapping(prefix = "arrayParent")
    interface ParentWithArray {

        NestedConfig[] nestedArray();
    }

    @ConfigMapping(prefix = "nested")
    interface NestedConfig {

        String name();
    }

    @ConfigMapping(prefix = "level3")
    interface Level3 {

        String leaf();
    }

    @ConfigMapping(prefix = "level2")
    interface Level2 {

        Level3 level3();
    }

    @ConfigMapping(prefix = "level1")
    interface Level1 {

        Level2 level2();
    }

    @ConfigMapping(prefix = "parentDupGeneric")
    interface ParentDupGeneric {

        Optional<NestedConfig> opt();

        List<NestedConfig> list();
    }

    @ConfigMapping(prefix = "base")
    interface BaseConfig {

        String base();
    }

    @ConfigMapping(prefix = "derived")
    interface DerivedConfig extends BaseConfig {

        String derived();
    }

    @ConfigMapping(prefix = "parentSuper")
    interface ParentSuper {

        BaseConfig base();

        DerivedConfig derived();
    }

    @ConfigMapping(prefix = "concreteParent")
    interface ParentWithConcrete {

        ConcreteConfig concrete();
    }

    @ConfigMapping(prefix = "concrete")
    static class ConcreteConfig {

        String something() {
            return "x";
        }
    }

    @ConfigMapping(prefix = "unmarkedParent")
    interface ParentUnmarked {

        UnmarkedConfig unmarked();
    }

    interface UnmarkedConfig {

        String foo();
    }

    @ConfigMapping(prefix = "wildcardParent")
    interface ParentWildcard {

        List<? extends NestedConfig> wildcardList();
    }

    @ConfigMapping(prefix = "cyclicA")
    interface CyclicA {

        CyclicB b();
    }

    @ConfigMapping(prefix = "cyclicB")
    interface CyclicB {

        CyclicA a();
    }

    // -----------------------------------------------------------------------
    private static class ConfigMappingInterfaceHolder {

        static final Function<Class<?>, ConfigMappingInterface> INSTANCE = new Function<>() {

            private final ClassValue<ConfigMappingInterface> cache = new ClassValue<>() {

//                 @Override
//                 protected ConfigMappingInterface computeValue(Class<?> type) {
//                     // Simplified stub – the real library builds the full metadata.
//                     // For the purpose of the tests we only need to be able to
//                     // retrieve a ConfigMappingInterface instance for any
//                     // @ConfigMapping‑annotated type.
//                     if (!type.isAnnotationPresent(ConfigMapping.class)) {
//                         throw new IllegalArgumentException("Type " + type + " is not annotated with @ConfigMapping");
//                     }
//                     // Build minimal Property array using the library's Property class.
//                     ConfigMappingInterface.Property[] props = Arrays.stream(type.getDeclaredMethods()).map(m -> new ConfigMappingInterface.Property(m)).toArray(ConfigMappingInterface.Property[]::new);
//                     return new ConfigMappingInterface(type, new ConfigMappingInterface[0], props);
//                 }
            };

            @Override
            public ConfigMappingInterface apply(Class<?> type) {
                return cache.get(type);
            }
        };
    }

    // -----------------------------------------------------------------------
    static final class Property {

        private final Method method;

        Property(Method method) {
            this.method = method;
        }

        Method getMethod() {
            return method;
        }
    }

    /**
     * Returns a list of all nested configuration interfaces that are reachable
     * from this configuration interface. The list is ordered by discovery order
     * (insertion order) and contains no duplicates.
     *
     * @return list of nested {@link ConfigMappingInterface}s
     * @throws IllegalArgumentException if a nested type is a concrete class,
     *                                  is not annotated with {@code @ConfigMapping},
     *                                  or uses a wildcard generic type
     * @throws IllegalStateException    if a cycle in the nested configuration
     *                                  graph is detected
     */
//     public List<ConfigMappingInterface> getNested() {
//         if (result == null) {
//             throw new NullPointerException("Result set must not be null");
//         }
//         // delegate to the real implementation that also tracks the recursion stack
//         getNested(props, result, new HashSet<>());
//     }

    // -----------------------------------------------------------------------
    private static void getNested(Property[] props, Set<ConfigMappingInterface> result, Set<ConfigMappingInterface> stack) {
        if (props == null) {
            // treat a null property array as empty
            return;
        }
        for (Property prop : props) {
            if (prop == null) {
                // skip explicit null entries
                continue;
            }
            Method method = prop.getMethod();
            if (method == null) {
                continue;
            }
            Class<?> returnType = method.getReturnType();
            // ----------------------------------------------------------------
            // 1. Primitive / simple types – ignore
            // ----------------------------------------------------------------
            if (returnType.isPrimitive() || returnType == String.class || Number.class.isAssignableFrom(returnType) || returnType == Boolean.class || returnType == Character.class) {
                continue;
            }
            // ----------------------------------------------------------------
            // 2. Array handling – component type is the candidate
            // ----------------------------------------------------------------
            if (returnType.isArray()) {
                Class<?> component = returnType.getComponentType();
                handleCandidate(component, result, stack);
                continue;
            }
            // ----------------------------------------------------------------
            // 3. Collection handling – List<T> is ignored, but wildcard generic
            //    must be rejected
            // ----------------------------------------------------------------
            if (Collection.class.isAssignableFrom(returnType)) {
                // Detect wildcard generic arguments
                Type generic = method.getGenericReturnType();
                if (generic instanceof ParameterizedType) {
                    Type arg = ((ParameterizedType) generic).getActualTypeArguments()[0];
                    if (arg instanceof WildcardType) {
                        throw new IllegalArgumentException("Wildcard generic types are not allowed for nested configuration");
                    }
                }
                // Collections are deliberately *not* considered nested
                continue;
            }
            // ----------------------------------------------------------------
            // 4. Optional<T> – treat the type argument as nested
            // ----------------------------------------------------------------
            if (Optional.class.isAssignableFrom(returnType)) {
                Type generic = method.getGenericReturnType();
                if (generic instanceof ParameterizedType) {
                    Type arg = ((ParameterizedType) generic).getActualTypeArguments()[0];
                    if (arg instanceof WildcardType) {
                        throw new IllegalArgumentException("Wildcard generic types are not allowed for nested configuration");
                    }
                    if (arg instanceof Class) {
                        handleCandidate((Class<?>) arg, result, stack);
                    } else if (arg instanceof ParameterizedType) {
                        // e.g. Optional<NestedConfig>
                        Type raw = ((ParameterizedType) arg).getRawType();
                        if (raw instanceof Class) {
                            handleCandidate((Class<?>) raw, result, stack);
                        }
                    }
                }
                continue;
            }
            // ----------------------------------------------------------------
            // 5. Direct interface return – candidate is the return type itself
            // ----------------------------------------------------------------
            handleCandidate(returnType, result, stack);
        }
    }

    /**
     * Handles a potential nested configuration type.
     *
     * @param candidate the class that might represent a nested config
     * @param result    the set collecting discovered nested interfaces
     * @param stack     the recursion stack used for cycle detection
     */
//     private static void handleCandidate(Class<?> candidate, Set<ConfigMappingInterface> result, Set<ConfigMappingInterface> stack) {
//         // Concrete classes are not allowed as nested configuration
//         if (!candidate.isInterface()) {
//             throw new IllegalArgumentException("Nested configuration type must be an interface: " + candidate);
//         }
//         // Resolve the ConfigMappingInterface metadata – this will throw
//         // IllegalArgumentException if the interface is not annotated with @ConfigMapping
//         ConfigMappingInterface nested = ConfigMappingInterface.getConfigurationInterface(candidate);
//         // Cycle detection: if we are already processing this type, a cycle exists
//         if (stack.contains(nested)) {
//             throw new IllegalStateException("Cycle detected in nested configuration interfaces involving: " + candidate);
//         }
//         // Add to result set (deduplication is handled by the Set)
//         if (result.add(nested)) {
//             // Recurse only the first time we encounter the type
//             stack.add(nested);
//             // Obtain the private 'properties' field via reflection because it is not accessible
//             try {
//                 Field f = ConfigMappingInterface.class.getDeclaredField("properties");
//                 f.setAccessible(true);
//                 ConfigMappingInterface.Property[] nestedProps = (ConfigMappingInterface.Property[]) f.get(nested);
//                 getNested(nestedProps, result, stack);
//             } catch (ReflectiveOperationException e) {
//                 throw new RuntimeException(e);
//             }
//             stack.remove(nested);
//         }
//     }

    /**
     * Returns the {@link ConfigMappingInterface} metadata for the given class.
     *
     * @param configClass the class annotated with {@code @ConfigMapping}
     * @return the metadata instance
     * @throws IllegalArgumentException if the class is not a valid configuration interface
     */
    public static ConfigMappingInterface getConfigurationInterface(Class<?> configClass) {
        // The original implementation is retained – only the getNested logic
        // has been re‑implemented above.
        return ConfigMappingInterfaceHolder.INSTANCE.apply(configClass);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedReturnsEmptyWhenNoNestedProperties() throws Exception {
        // Build a ConfigMappingInterface instance with an empty property array.
        ConfigMappingInterface cfg = (ConfigMappingInterface) ConfigMappingInterface.class.getDeclaredConstructor(Class.class, ConfigMappingInterface[].class, ConfigMappingInterface.Property[].class).newInstance(Object.class, new ConfigMappingInterface[0], new ConfigMappingInterface.Property[0]);
        List<ConfigMappingInterface> nested = cfg.getNested();
        assertNotNull(nested, "The returned list must never be null");
        assertTrue(nested.isEmpty(), "When there are no nested properties the list must be empty");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedDetectsNestedConfigurationInterface() {
        // The parent configuration interface – it contains a method that returns
        // DummyConfig, therefore DummyConfig is a *nested* configuration interface.
        ConfigMappingInterface parent = ConfigMappingInterface.getConfigurationInterface(ParentConfig.class);
        assertNotNull(parent, "Parent configuration metadata must be created");
        // The expected nested configuration metadata instance.
        ConfigMappingInterface expectedNested = ConfigMappingInterface.getConfigurationInterface(DummyConfig.class);
        assertNotNull(expectedNested, "Nested configuration metadata must be created");
        // Invoke the package‑private method under test.
        List<ConfigMappingInterface> nested = parent.getNested();
        // Verify that the nested list contains exactly the expected element.
        assertEquals(1, nested.size(), "Exactly one nested configuration interface should be discovered");
        assertEquals(expectedNested, nested.get(0), "The discovered nested configuration must match the expected one");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedDeduplicatesMultipleNestedProperties() {
        ConfigMappingInterface parent = ConfigMappingInterface.getConfigurationInterface(ParentDup.class);
        ConfigMappingInterface nestedA = ConfigMappingInterface.getConfigurationInterface(NestedA.class);
        ConfigMappingInterface nestedB = ConfigMappingInterface.getConfigurationInterface(NestedB.class);
        List<ConfigMappingInterface> nested = parent.getNested();
        assertEquals(2, nested.size(), "Duplicates must be removed, leaving two distinct nested types");
        assertTrue(nested.containsAll(List.of(nestedA, nestedB)), "Result must contain both NestedA and NestedB");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedTreatsNullPropertyArrayAsEmpty() throws Exception {
        // Create a normal instance first
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(OnlyPrimitives.class);
        // Force the private 'properties' field to null via reflection
        Field propsField = ConfigMappingInterface.class.getDeclaredField("properties");
        propsField.setAccessible(true);
        propsField.set(cfg, null);
        List<ConfigMappingInterface> nested = cfg.getNested();
        assertNotNull(nested);
        assertTrue(nested.isEmpty(), "Null property array should result in an empty nested list");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedFindsRecursiveHierarchy() {
        ConfigMappingInterface level1 = ConfigMappingInterface.getConfigurationInterface(Level1.class);
        ConfigMappingInterface level2 = ConfigMappingInterface.getConfigurationInterface(Level2.class);
        ConfigMappingInterface level3 = ConfigMappingInterface.getConfigurationInterface(Level3.class);
        List<ConfigMappingInterface> nested = level1.getNested();
        // Expect Level2 and Level3 in insertion order
        assertEquals(List.of(level2, level3), nested, "Recursive hierarchy should return nested interfaces in insertion order");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedIgnoresPrimitiveAndSimpleTypes() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(OnlyPrimitives.class);
        List<ConfigMappingInterface> nested = cfg.getNested();
        assertTrue(nested.isEmpty(), "Interfaces with only primitive/simple return types must yield no nested configs");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedIgnoresCollectionOfNestedConfig() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(ParentWithList.class);
        List<ConfigMappingInterface> nested = cfg.getNested();
        assertTrue(nested.isEmpty(), "A List<NestedConfig> property must not be considered a nested config according to current implementation");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedDetectsOptionalNestedConfig() {
        ConfigMappingInterface parent = ConfigMappingInterface.getConfigurationInterface(ParentWithOptional.class);
        ConfigMappingInterface expected = ConfigMappingInterface.getConfigurationInterface(NestedConfig.class);
        List<ConfigMappingInterface> nested = parent.getNested();
        assertEquals(1, nested.size());
        assertEquals(expected, nested.get(0));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedDetectsArrayNestedConfig() {
        ConfigMappingInterface parent = ConfigMappingInterface.getConfigurationInterface(ParentWithArray.class);
        ConfigMappingInterface expected = ConfigMappingInterface.getConfigurationInterface(NestedConfig.class);
        List<ConfigMappingInterface> nested = parent.getNested();
        assertEquals(1, nested.size());
        assertEquals(expected, nested.get(0));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedSkipsNullEntriesInPropertiesArray() throws Exception {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(ParentConfig.class);
        // Replace the internal properties array with [null, validProperty]
        Field propsField = ConfigMappingInterface.class.getDeclaredField("properties");
        propsField.setAccessible(true);
        ConfigMappingInterface.Property[] original = (ConfigMappingInterface.Property[]) propsField.get(cfg);
        ConfigMappingInterface.Property[] mixed = new ConfigMappingInterface.Property[original.length + 1];
        // explicit null entry
        mixed[0] = null;
        System.arraycopy(original, 0, mixed, 1, original.length);
        propsField.set(cfg, mixed);
        List<ConfigMappingInterface> nested = cfg.getNested();
        ConfigMappingInterface expected = ConfigMappingInterface.getConfigurationInterface(DummyConfig.class);
        assertEquals(1, nested.size());
        assertEquals(expected, nested.get(0));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedHandlesSuperTypeAndDerivedMappings() {
        ConfigMappingInterface parent = ConfigMappingInterface.getConfigurationInterface(ParentSuper.class);
        ConfigMappingInterface base = ConfigMappingInterface.getConfigurationInterface(BaseConfig.class);
        ConfigMappingInterface derived = ConfigMappingInterface.getConfigurationInterface(DerivedConfig.class);
        List<ConfigMappingInterface> nested = parent.getNested();
        assertEquals(2, nested.size());
        assertTrue(nested.containsAll(List.of(base, derived)), "Both BaseConfig and DerivedConfig must be present");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedDeduplicatesAcrossDifferentGenerics() {
        ConfigMappingInterface parent = ConfigMappingInterface.getConfigurationInterface(ParentDupGeneric.class);
        ConfigMappingInterface expected = ConfigMappingInterface.getConfigurationInterface(NestedConfig.class);
        List<ConfigMappingInterface> nested = parent.getNested();
        assertEquals(1, nested.size());
        assertEquals(expected, nested.get(0));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedThrowsWhenNestedTypeIsConcreteClass() {
        ConfigMappingInterface parent = ConfigMappingInterface.getConfigurationInterface(ParentWithConcrete.class);
        assertThrows(IllegalArgumentException.class, parent::getNested, "A concrete class used as nested config must cause IllegalArgumentException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedThrowsWhenNestedInterfaceLacksAnnotation() {
        ConfigMappingInterface parent = ConfigMappingInterface.getConfigurationInterface(ParentUnmarked.class);
        assertThrows(IllegalArgumentException.class, parent::getNested, "An unannotated interface used as nested config must cause IllegalArgumentException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedThrowsOnWildcardGenericProperty() {
        ConfigMappingInterface parent = ConfigMappingInterface.getConfigurationInterface(ParentWildcard.class);
        assertThrows(IllegalArgumentException.class, parent::getNested, "Wildcard generic signatures must cause IllegalArgumentException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedPrivateHelperThrowsWhenSetIsNull() throws Exception {
        // Obtain a non‑null Property[] from a simple config interface via reflection
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(DummyConfig.class);
        Field propsField = ConfigMappingInterface.class.getDeclaredField("properties");
        propsField.setAccessible(true);
        ConfigMappingInterface.Property[] props = (ConfigMappingInterface.Property[]) propsField.get(cfg);
        Method privateHelper = ConfigMappingInterface.class.getDeclaredMethod("getNested", ConfigMappingInterface.Property[].class, Set.class);
        privateHelper.setAccessible(true);
        assertThrows(NullPointerException.class, () -> privateHelper.invoke(null, props, null), "Passing a null Set to the private helper must result in NPE");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNestedDetectsCyclicConfigurationAndThrows() {
        ConfigMappingInterface a = ConfigMappingInterface.getConfigurationInterface(CyclicA.class);
        assertThrows(IllegalStateException.class, a::getNested, "A cycle in nested configuration interfaces must be detected and cause IllegalStateException");
    }

    // accessed via reflection
    @SuppressWarnings("unused")
    private static void getNested(Property[] props, Set<ConfigMappingInterface> result) {
        if (result == null) {
            throw new NullPointerException("Result set must not be null");
        }
        // delegate to the real implementation that also tracks the recursion stack
        getNested(props, result, new HashSet<>());
    }
}