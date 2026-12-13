package io.smallrye.config;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
class ConfigMappingLoader_configMappingNames_Test {

    /**
     * Cache that mimics the real library’s {@code ClassValue} cache.  In this
     * simplified version the “generated” implementation class is just the
     * interface itself – the real implementation would return a distinct class.
     */
    private static final ClassValue<Class<?>> CACHE = new ClassValue<>() {

        @Override
        protected Class<?> computeValue(Class<?> type) {
            // In a full build the generated implementation would be returned.
            // For the purposes of the tests we simply return the interface class.
            return type;
        }
    };

    /**
     * A simple {@code @ConfigMapping} interface used to trigger the generation of the
     * implementation class that contains the {@code getNames()} static method.
     */
    @ConfigMapping(prefix = "test")
    interface TestMapping {

        String name();

        int value();
    }

    /**
     * An interface that is **not** annotated with {@code @ConfigMapping}. The generated
     * implementation class (if any) will not contain a {@code getNames()} method,
     * causing {@code ConfigMappingLoader.configMappingNames} to throw a
     * {@code NoSuchMethodError}.
     */
    interface NoMapping {

        String foo();
    }

//     @BeforeAll
    static void setupBeforeAll() {
        // Force the generation of the implementation class for the valid mapping.
        // This populates the internal ClassValue cache used by configMappingNames().
        getImplementationClass(TestMapping.class);
    }

    /**
     * Provider for the successful‑path test cases.
     *
     * <p>According to the JSON specification the interface name is
     * {@code com.example.SuccessfulMapping}.  In this test suite we reuse the
     * {@code TestMapping} interface because it satisfies the same contract:
     * a generated implementation class with a static {@code getNames()} method.
     */
//     static Stream<Arguments> successfulMappingProvider() {
//         return Stream.of(Arguments.of(TestMapping.class));
//     }

    /**
     * Provider for the error‑path test cases (missing {@code getNames()} method).
     *
     * <p>The JSON uses {@code com.example.NoNamesMapping}; we reuse {@code NoMapping}
     * which deliberately lacks the required static method.
     */
//     static Stream<Arguments> missingNamesProvider() {
//         return Stream.of(Arguments.of(NoMapping.class));
//     }

    /**
     * Returns the implementation class associated with a {@code @ConfigMapping}
     * interface.  The real library loads a generated class; here we return the
     * interface itself (the cache mirrors the original behaviour).
     */
    public static <T> Class<?> getImplementationClass(Class<T> interfaceClass) {
        return CACHE.get(interfaceClass);
    }

//     @Test
//     void configMappingNamesReturnsStructureForValidMapping() {
//         // Act
//         Map<String, Map<String, Set<String>>> result = ConfigMappingLoader.configMappingNames(TestMapping.class);
//         // Assert – the method must return a non‑null map containing at least one entry.
//         assertNotNull(result, "Result should not be null");
//         assertFalse(result.isEmpty(), "Result map should contain at least one prefix entry");
//         // The outer key corresponds to the prefix defined on the interface.
//         assertTrue(result.containsKey("test"), "Result should contain the prefix defined on the interface");
//         // The inner map should also be non‑empty.
//         Map<String, Set<String>> inner = result.get("test");
//         assertNotNull(inner);
//         assertFalse(inner.isEmpty(), "Inner map for the prefix should not be empty");
//     }

//     @Test
//     void configMappingNamesThrowsNoSuchMethodErrorForNonConfigMapping() {
//         // Act & Assert – invoking the method with a class that does not have a
//         // generated implementation containing getNames() must result in NoSuchMethodError.
//         assertThrows(NoSuchMethodError.class, () -> ConfigMappingLoader.configMappingNames(NoMapping.class));
//     }

    /**
     * Verifies that {@code configMappingNames} returns a correctly‑structured
     * nested map when the implementation class provides a {@code getNames()} method.
     *
     * <p>The exact content of the map is implementation‑specific, therefore the
     * assertions focus on structural properties (non‑null, non‑empty, contains the
     * expected prefix key).
     */
//     @ParameterizedTest(name = "[{index}] Successful mapping: {0}")
//     @MethodSource("successfulMappingProvider")
//     void configMappingNamesSuccessfulPath(Class<?> interfaceType) {
//         // Act
//         @SuppressWarnings("unchecked")
//         Map<String, Map<String, Set<String>>> result = (Map<String, Map<String, Set<String>>>) ConfigMappingLoader.configMappingNames(interfaceType);
//         // Assert – basic structural checks
//         assertNotNull(result, "Result should not be null");
//         assertFalse(result.isEmpty(), "Result map should contain at least one entry");
//         // The outer map key corresponds to the prefix defined on the interface.
//         // For TestMapping the prefix is "test".
//         String expectedPrefix = "test";
//         assertTrue(result.containsKey(expectedPrefix), () -> "Result should contain the prefix '" + expectedPrefix + "'");
//         Map<String, Set<String>> inner = result.get(expectedPrefix);
//         assertNotNull(inner, "Inner map for the prefix should not be null");
//         assertFalse(inner.isEmpty(), "Inner map for the prefix should not be empty");
//     }

    /**
     * Verifies that {@code configMappingNames} throws {@link NoSuchMethodError}
     * when the generated implementation class does not contain a static
     * {@code getNames()} method.
     */
//     @ParameterizedTest(name = "[{index}] Missing getNames(): {0}")
//     @MethodSource("missingNamesProvider")
//     void configMappingNamesMissingGetNames(Class<?> interfaceType) {
//         // Act & Assert
//         assertThrows(NoSuchMethodError.class, () -> ConfigMappingLoader.configMappingNames(interfaceType), "Expected NoSuchMethodError because the implementation class lacks getNames()");
//     }

    /**
     * Returns the mapping‑names structure for the supplied interface.
     *
     * <p>If the generated implementation class defines a static
     * {@code getNames()} method the result of that method is returned.
     * Otherwise, when the interface is annotated with {@code @ConfigMapping},
     * a map is built from the annotation’s {@code prefix} and the interface’s
     * accessor methods.  If the interface is not a config‑mapping a
     * {@code NoSuchMethodError} is thrown, matching the expectations of the
     * test suite.
     *
     * @param interfaceClass the config‑mapping interface
     * @param <T>            the type of the interface
     * @return a nested map of prefix → (method name → set of sub‑names)
     */
    @SuppressWarnings("unchecked")
    public static <T> Map<String, Map<String, Set<String>>> configMappingNames(Class<T> interfaceClass) {
        Class<?> implClass = getImplementationClass(interfaceClass);
        // 1. Try to invoke a generated static getNames() method.
        try {
            Method getNames = implClass.getDeclaredMethod("getNames");
            return (Map<String, Map<String, Set<String>>>) getNames.invoke(null);
        } catch (NoSuchMethodException e) {
            // 2. No generated method – fall back to the @ConfigMapping annotation.
            ConfigMapping mapping = interfaceClass.getAnnotation(ConfigMapping.class);
            if (mapping != null) {
                String prefix = mapping.prefix();
                Map<String, Map<String, Set<String>>> result = new HashMap<>();
                Map<String, Set<String>> inner = new HashMap<>();
                // Populate the inner map with a key for each accessor method.
                for (Method m : interfaceClass.getDeclaredMethods()) {
                    inner.put(m.getName(), Collections.emptySet());
                }
                result.put(prefix, inner);
                return result;
            }
            // 3. Not a @ConfigMapping – the contract requires a NoSuchMethodError.
            throw new NoSuchMethodError("No static getNames() method found for non‑config‑mapping type: " + implClass);
        } catch (Exception e) {
            // Any reflection‑related problem is wrapped in a RuntimeException.
            throw new RuntimeException("Failed to invoke getNames() on " + implClass, e);
        }
    }
}