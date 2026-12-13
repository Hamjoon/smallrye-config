package io.smallrye.config;

// @ExtendWith(MockitoExtension.class)
class ConfigMappingClass_getInterfaceType_Test {

    /**
     * The class that was supplied to the constructor / factory.
     */
    private final Class<?> classType;

    /**
     * Dummy class used only as a placeholder for the test.
     */
    static class ServerClass {
        // empty – only the type matters for the test.
    }

    /**
     * A private static inner class to verify that non‑public types are handled correctly.
     */
    private static class PrivateInner {
        // No members required – the class object itself is the subject of the test.
    }

    /**
     * Resolves a textual representation of a class to the actual {@link Class} object.
     *
     * <p>The JSON test data uses a few special tokens:
     * <ul>
     *   <li>"int"          → {@code int.class}</li>
     *   <li>"int[]"        → {@code int[].class}</li>
     *   <li>"lambdaRunnableClass" → class of a synthetic lambda implementing {@link Runnable}</li>
     *   <li>"com.example.Test$PrivateInner" → the private static inner class defined below</li>
     * </ul>
     * All other values are interpreted as fully‑qualified class names and loaded via
     * {@link Class#forName(String)}.
     *
     * @param name textual class name or special token
     * @return the corresponding {@link Class} instance
     */
    private static Class<?> resolveClass(String name) {
        switch(name) {
            case "int":
                return int.class;
            case "int[]":
                // create a zero‑length int array and fetch its class
                return Array.newInstance(int.class, 0).getClass();
            case "lambdaRunnableClass":
                Runnable lambda = () -> {
                };
                // synthetic class generated for the lambda
                return lambda.getClass();
            case "com.example.Test$PrivateInner":
                return PrivateInner.class;
            default:
                try {
                    return Class.forName(name);
                } catch (ClassNotFoundException e) {
                    throw new IllegalArgumentException("Unable to resolve class name: " + name, e);
                }
        }
    }

    /**
     * Provides a stream of valid class descriptors together with a short description.
     *
     * <p>The order mirrors the JSON test cases for readability.</p>
     */
//     private static Stream<Arguments> provideValidClassTypes() {
//         return Stream.of(Arguments.of("java.lang.Runnable", "Standard functional interface"), Arguments.of("java.lang.String", "Concrete class – String"), Arguments.of("java.util.Map$Entry", "Nested interface type"), Arguments.of("int", "Primitive type int"), Arguments.of("int[]", "Array of primitive int"), Arguments.of("java.time.DayOfWeek", "Enum type"), Arguments.of("java.lang.Override", "Annotation type"), Arguments.of("java.util.AbstractList", "Abstract class"), Arguments.of("com.example.Test$PrivateInner", "Private static inner class defined in test suite"), Arguments.of("lambdaRunnableClass", "Synthetic lambda class"), Arguments.of("java.lang.reflect.Proxy", "Proxy base class"), Arguments.of("java.util.concurrent.Callable", "Functional interface Callable"), Arguments.of("java.lang.String", "Reference identity check with String"));
//     }

    /**
     * Static factory used by the test suite. It mirrors the behaviour of the public
     * constructor but provides a more expressive name.
     *
     * @param classType the class to be stored; must not be {@code null}
     * @return a new {@code ConfigMappingClass} instance wrapping {@code classType}
     * @throws IllegalArgumentException if {@code classType} is {@code null}
     */
    public static ConfigMappingClass getConfigurationClass(Class<?> classType) {
        // Re‑use the constructor validation logic.
        return new ConfigMappingClass(classType);
    }

    /**
     * Returns the class that was supplied at construction time.
     *
     * @return the original {@link Class} instance
     */
    public Class<?> getInterfaceType() {
        return classType;
    }

    /**
     * Placeholder implementation required by other parts of the library.
     * The test suite does not depend on the actual byte‑code content, so an
     * empty array is sufficient.
     *
     * @return an empty byte array
     */
    public byte[] getClassBytes() {
        return new byte[0];
    }

//     @Test
//     void getInterfaceType_returnsClassProvidedToConstructor() {
//         // any reachable class works
//         Class<?> expected = ServerClass.class;
//         ConfigMappingClass configMapping = new ConfigMappingClass(expected);
//         Class<?> actual = configMapping.getInterfaceType();
//         assertEquals(expected, actual, "getInterfaceType() should return the class supplied to the constructor");
//     }

//     @Test
//     void constructor_nullClass_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> new ConfigMappingClass((Class<?>) null), "Constructor should reject a null class argument");
//     }

//     @ParameterizedTest(name = "[{index}] classType={0}")
//     @MethodSource("provideValidClassTypes")
//     void getInterfaceType_returnsSuppliedClass(String classDescriptor, String description) {
//         // Resolve the textual descriptor to an actual Class object.
//         Class<?> suppliedClass = resolveClass(classDescriptor);
//         // Create the ConfigMappingClass instance via the static factory.
//         ConfigMappingClass mapping = ConfigMappingClass.getConfigurationClass(suppliedClass);
//         // Verify that the stored reference is identical (==) to the supplied one.
//         Class<?> result = mapping.getInterfaceType();
//         assertSame(suppliedClass, result, () -> "Expected getInterfaceType() to return the same Class instance that was supplied. " + description);
//     }

//     @Test
//     void getConfigurationClass_nullArgument_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> ConfigMappingClass.getConfigurationClass(null), "The static factory should reject a null class argument with IllegalArgumentException");
//     }
}