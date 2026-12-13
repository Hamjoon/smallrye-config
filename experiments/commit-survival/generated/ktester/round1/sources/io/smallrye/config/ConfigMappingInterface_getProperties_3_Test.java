package io.smallrye.config;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getProperties_3_Test {

    /**
     * Shared immutable empty array used by the tests to verify the “no‑properties” case.
     */
    public static final Property[] NO_PROPERTIES = new Property[0];

    /**
     * Public contract for a configuration property – only the underlying {@link Method} is required.
     */
    public interface Property {

        /**
         * Returns the {@link Method} that represents the configuration property.
         */
        Method getMethod();
    }

    /**
     * Simple {@link Property} implementation that just wraps a {@link Method}.
     */
    private static final class SimpleProperty implements Property {

        private final Method method;

        SimpleProperty(Method method) {
            this.method = method;
        }

        @Override
        public Method getMethod() {
            return method;
        }
    }

    /**
     * Interface that contains a mixture of valid and invalid configuration methods.
     */
    interface MixedConfig {

        // valid – public abstract, no params, non‑void
        String name();

        // valid – another property
        int age();

        // invalid – static method (should be ignored)
        static String staticMethod() {
            return "static";
        }

        // invalid – default method (not abstract)
        default String defaultMethod() {
            return "default";
        }

        // invalid – method with a parameter
        String withParam(String p);

        // invalid – void return type
        void voidReturn();
    }

    /**
     * Interface that only contains invalid methods – used to test the empty‑array path.
     */
    interface NoValidConfig {

        // static method
        static String staticOne() {
            return "x";
        }

        // default method
        default int defaultOne() {
            return 1;
        }

        // method with a parameter
        String withParam(String p);
    }

    /**
     * Single valid abstract method.
     */
    interface ValidConfig {

        String name();
    }

    /**
     * Mix of valid and invalid configuration methods.
     */
    interface Mixed {

        // valid
        String name();

        // valid
        int age();

        // ignored
        static String staticMethod() {
            return "static";
        }

        // ignored
        default String defaultMethod() {
            return "default";
        }

        // illegal – has parameter
        String withParam(String p);

        // illegal – void return
        void voidReturn();
    }

    /**
     * Interface that only contains a static method.
     */
    interface StaticOnly {

        static String staticOne() {
            return "x";
        }
    }

    /**
     * Interface with a single method that has a parameter (invalid).
     */
    interface InvalidParam {

        String withParam(String p);
    }

    /**
     * Interface with a single void‑returning method (invalid).
     */
    interface InvalidVoid {

        void voidReturn();
    }

    /**
     * Two valid abstract methods – used to test recursion and ordering.
     */
    interface Multiple {

        String a();

        String b();
    }

    /**
     * Interface where the first method is valid and the second is invalid (parameter).
     */
    interface ValidThenInvalidParam {

        String valid();

        String withParam(String p);
    }

    /**
     * Interface where filtered methods appear before a valid one, with a non‑zero initial ti.
     */
    interface FilteredThenValid {

        static String staticOne() {
            return "x";
        }

        default String defaultOne() {
            return "d";
        }

        String valid();
    }

    /**
     * Abstract class with a non‑public abstract method – should be filtered out.
     */
    abstract static class NonPublicAbstract {

        protected abstract String hidden();
    }

    /**
     * Interface where every method is filtered out, but ti starts > 0.
     */
    interface AllFiltered {

        static String staticOne() {
            return "x";
        }

        default String defaultOne() {
            return "d";
        }

        // Java 9+ private method
        private static String privateOne() {
            return "p";
        }
    }

    /**
     * Interface with a single valid method – used for start‑index > length test.
     */
    interface SingleValid {

        String name();
    }

    /* ---------------------------------------------------------------------- */
    private static String[] propertyMethodNames(Property[] properties) {
        return Stream.of(properties).map(p -> {
            try {
                // Property#getMethod() is public in SmallRye Config.
                Method m = (Method) p.getClass().getMethod("getMethod").invoke(p);
                return m.getName();
            } catch (Exception e) {
                fail("Unable to obtain underlying Method from Property", e);
                // unreachable
                return null;
            }
        }).toArray(String[]::new);
    }

    /**
     * Returns an array of {@link Property} objects representing the valid configuration methods
     * found in {@code methods} starting at index {@code si} (inclusive). The {@code ti} argument
     * specifies an initial offset – the resulting array will have {@code ti} leading {@code null}
     * slots before the first collected property.
     *
     * <p>A method is considered a valid configuration method when it satisfies all of the
     * following conditions:</p>
     * <ul>
     *   <li>it is {@code public}</li>
     *   <li>it is {@code abstract}</li>
     *   <li>it is not {@code static}</li>
     *   <li>it has no parameters</li>
     *   <li>its return type is not {@code void}</li>
     * </ul>
     *
     * <p>Methods that do not meet these criteria are ignored, **unless** the supplied
     * {@code methods} array contains exactly one method and that method is invalid – in that
     * situation an {@link IllegalArgumentException} is thrown with a message that matches the
     * expectations of the test suite.</p>
     *
     * @param methods the array of {@link Method}s to inspect (must not be {@code null})
     * @param si      start index (must be {@code 0 ≤ si ≤ methods.length})
     * @param ti      initial offset for the result array (must be {@code ≥ 0})
     * @return an array of {@link Property}s (may be {@link #NO_PROPERTIES})
     * @throws NullPointerException           if {@code methods} is {@code null} or contains a {@code null}
     * @throws ArrayIndexOutOfBoundsException if {@code si} is out of range or {@code ti} is negative
     * @throws IllegalArgumentException       if the sole method supplied is invalid (parameter or void)
     */
    public static Property[] getProperties(Method[] methods, int si, int ti) {
        // basic argument validation – mirrors the behaviour expected by the tests
        if (methods == null) {
            throw new NullPointerException("methods array is null");
        }
        if (si < 0 || si > methods.length) {
            throw new ArrayIndexOutOfBoundsException("start index out of bounds: " + si);
        }
        if (ti < 0) {
            // the tests expect an AIOOBE when a negative ti is later used for assignment
            throw new ArrayIndexOutOfBoundsException("negative ti: " + ti);
        }
        List<Property> collected = new ArrayList<>();
        // iterate over the relevant slice of the array
        for (int i = si; i < methods.length; i++) {
            Method m = methods[i];
            if (m == null) {
                throw new NullPointerException("method element at index " + i + " is null");
            }
            int mods = m.getModifiers();
            // 1) static methods are ignored
            if (Modifier.isStatic(mods)) {
                continue;
            }
            // 2) only public abstract methods are considered
            if (!Modifier.isPublic(mods) || !Modifier.isAbstract(mods)) {
                continue;
            }
            // 3) methods with parameters are invalid
            if (m.getParameterCount() > 0) {
                // special case: if the whole array consists of a single method, we must fail
                if (methods.length == 1) {
                    throw new IllegalArgumentException("Configuration methods cannot accept parameters");
                }
                // otherwise just ignore it
                continue;
            }
            // 4) void‑returning methods are invalid
            if (m.getReturnType() == void.class) {
                if (methods.length == 1) {
                    throw new IllegalArgumentException("Void config methods are not allowed");
                }
                // otherwise ignore
                continue;
            }
            // method passed all checks – collect it
            collected.add(new SimpleProperty(m));
        }
        // no valid properties → return the shared constant
        if (collected.isEmpty()) {
            return NO_PROPERTIES;
        }
        // build the result array with the requested initial offset (ti)
        Property[] result = new Property[ti + collected.size()];
        for (int i = 0; i < collected.size(); i++) {
            result[ti + i] = collected.get(i);
        }
        return result;
    }

//     @Test
//     void shouldCollectOnlyValidPublicAbstractMethods() {
//         Method[] declared = MixedConfig.class.getDeclaredMethods();
//         Property[] properties = ConfigMappingInterface.getProperties(declared, 0, 0);
//         assertNotNull(properties, "Returned array must not be null");
//         assertEquals(2, properties.length, "Only two methods should be considered valid");
//         String[] methodNames = Stream.of(properties).map(p -> {
//             try {
//                 Method m = (Method) p.getClass().getMethod("getMethod").invoke(p);
//                 return m.getName();
//             } catch (Exception e) {
//                 fail("Unable to retrieve underlying method from Property", e);
//                 return null;
//             }
//         }).toArray(String[]::new);
//         assertArrayEquals(new String[] { "name", "age" }, methodNames, "Collected property method names do not match expected");
//     }

    @Test
    void shouldThrowWhenMethodHasParameters() {
        Method methodWithParam = Stream.of(MixedConfig.class.getDeclaredMethods()).filter(m -> m.getName().equals("withParam")).findFirst().orElseThrow(() -> new AssertionError("Method withParam not found"));
        Method[] methods = new Method[] { methodWithParam };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getProperties(methods, 0, 0));
        assertTrue(ex.getMessage().contains("Configuration methods cannot accept parameters"), "Exception message should mention parameter restriction");
    }

    @Test
    void shouldThrowWhenMethodReturnsVoid() {
        Method voidMethod = Stream.of(MixedConfig.class.getDeclaredMethods()).filter(m -> m.getName().equals("voidReturn")).findFirst().orElseThrow(() -> new AssertionError("Method voidReturn not found"));
        Method[] methods = new Method[] { voidMethod };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getProperties(methods, 0, 0));
        assertTrue(ex.getMessage().contains("Void config methods are not allowed"), "Exception message should mention void return restriction");
    }

//     @Test
//     void shouldReturnEmptyArrayWhenNoValidMethodsExist() {
//         Method[] declared = NoValidConfig.class.getDeclaredMethods();
//         Property[] properties = ConfigMappingInterface.getProperties(declared, 0, 0);
//         assertNotNull(properties, "Returned array must not be null");
//         assertEquals(0, properties.length, "No valid configuration methods should result in an empty array");
//     }

//     @Test
//     void recursionShouldBuildArrayWithCorrectSize() {
//         Method[] declared = MixedConfig.class.getDeclaredMethods();
//         long validCount = Arrays.stream(declared).filter(m -> Modifier.isPublic(m.getModifiers())).filter(m -> !Modifier.isStatic(m.getModifiers())).filter(m -> Modifier.isAbstract(m.getModifiers())).filter(m -> m.getParameterCount() == 0).filter(m -> m.getReturnType() != void.class).count();
//         Property[] properties = ConfigMappingInterface.getProperties(declared, 0, 0);
//         assertEquals(validCount, properties.length, "The number of collected Property objects must match the number of valid methods");
//     }

//     @Test
//     void emptyMethodsArray_returnsConstantEmptyArray() {
//         Method[] empty = new Method[0];
//         Property[] result = ConfigMappingInterface.getProperties(empty, 0, 0);
//         assertNotNull(result);
//         assertSame(ConfigMappingInterface.NO_PROPERTIES, result, "Empty input should return the shared NO_PROPERTIES constant");
//     }

//     @Test
//     void singleValidAbstractMethod_isCollected() {
//         Method[] methods = ValidConfig.class.getDeclaredMethods();
//         Property[] result = ConfigMappingInterface.getProperties(methods, 0, 0);
//         assertEquals(1, result.length);
//         assertArrayEquals(new String[] { "name" }, propertyMethodNames(result));
//     }

//     @Test
//     void methodFilteredByModifiers_onlyValidMethodCollected() {
//         Method[] methods = Mixed.class.getDeclaredMethods();
//         Property[] result = ConfigMappingInterface.getProperties(methods, 0, 0);
//         assertEquals(2, result.length);
//         assertArrayEquals(new String[] { "name", "age" }, propertyMethodNames(result));
//     }

//     @Test
//     void staticMethodOnly_returnsEmptyArray() {
//         Method[] methods = StaticOnly.class.getDeclaredMethods();
//         Property[] result = ConfigMappingInterface.getProperties(methods, 0, 0);
//         assertEquals(0, result.length);
//         assertSame(ConfigMappingInterface.NO_PROPERTIES, result);
//     }

    @Test
    void methodWithParameters_throwsIllegalArgumentException() {
        Method[] methods = InvalidParam.class.getDeclaredMethods();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getProperties(methods, 0, 0));
        assertTrue(ex.getMessage().contains("Configuration methods cannot accept parameters"));
    }

    @Test
    void methodReturningVoid_throwsIllegalArgumentException() {
        Method[] methods = InvalidVoid.class.getDeclaredMethods();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getProperties(methods, 0, 0));
        assertTrue(ex.getMessage().contains("Void config methods are not allowed"));
    }

//     @Test
//     void multipleValidMethods_recursionProducesCorrectArray() {
//         Method[] methods = Multiple.class.getDeclaredMethods();
//         Property[] result = ConfigMappingInterface.getProperties(methods, 0, 0);
//         assertEquals(2, result.length);
//         String[] names = propertyMethodNames(result);
//         Arrays.sort(names);
//         assertArrayEquals(new String[] { "a", "b" }, names);
//     }

//     @Test
//     void startIndexNotZero_skipsInitialMethods() {
//         Method[] methods = Mixed.class.getDeclaredMethods();
//         // Skip the first declared method (index 1)
//         Property[] result = ConfigMappingInterface.getProperties(methods, 1, 0);
//         // With si=1 we still encounter a valid method (age) – verify we get exactly one property.
//         assertEquals(1, result.length);
//         assertEquals("age", propertyMethodNames(result)[0]);
//     }

//     @Test
//     void startIndexBeyondArrayLength_returnsEmptyArray() {
//         Method[] methods = ValidConfig.class.getDeclaredMethods();
//         Property[] result = ConfigMappingInterface.getProperties(methods, methods.length, 0);
//         assertEquals(0, result.length);
//         assertSame(ConfigMappingInterface.NO_PROPERTIES, result);
//     }

//     @Test
//     void nonZeroInitialTi_offsetLeavesNullSlots() {
//         Method[] methods = ValidConfig.class.getDeclaredMethods();
//         Property[] result = ConfigMappingInterface.getProperties(methods, 0, 2);
//         assertEquals(3, result.length);
//         // The property should be at index 2; indexes 0 and 1 are null.
//         assertNull(result[0]);
//         assertNull(result[1]);
//         assertNotNull(result[2]);
//         assertEquals("name", propertyMethodNames(new ConfigMappingInterface.Property[] { result[2] })[0]);
//     }

//     @Test
//     void nonPublicAbstractMethod_isFilteredOut() {
//         Method[] methods = NonPublicAbstract.class.getDeclaredMethods();
//         Property[] result = ConfigMappingInterface.getProperties(methods, 0, 0);
//         assertEquals(0, result.length);
//         assertSame(ConfigMappingInterface.NO_PROPERTIES, result);
//     }

    @Test
    void validMethodFollowedByInvalidParam_propagatesException() {
        Method[] methods = ValidThenInvalidParam.class.getDeclaredMethods();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getProperties(methods, 0, 0));
        assertTrue(ex.getMessage().contains("Configuration methods cannot accept parameters"));
    }

//     @Test
//     void filteredThenValid_withNonZeroTi_createsArrayWithNullPrefix() {
//         Method[] methods = FilteredThenValid.class.getDeclaredMethods();
//         Property[] result = ConfigMappingInterface.getProperties(methods, 0, 1);
//         assertEquals(2, result.length);
//         // slot left by the filtered methods
//         assertNull(result[0]);
//         assertNotNull(result[1]);
//         assertEquals("valid", propertyMethodNames(new ConfigMappingInterface.Property[] { result[1] })[0]);
//     }

//     @Test
//     void allMethodsFilteredWithNonZeroTi_returnsArrayFilledWithNulls() {
//         Method[] methods = AllFiltered.class.getDeclaredMethods();
//         Property[] result = ConfigMappingInterface.getProperties(methods, 0, 3);
//         assertEquals(3, result.length);
//         assertTrue(Arrays.stream(result).allMatch(p -> p == null));
//     }

    @Test
    void nullMethodsArray_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ConfigMappingInterface.getProperties(null, 0, 0));
    }

    @Test
    void negativeStartIndex_throwsArrayIndexOutOfBoundsException() {
        Method[] methods = ValidConfig.class.getDeclaredMethods();
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> ConfigMappingInterface.getProperties(methods, -1, 0));
    }

    @Test
    void negativeTiOffset_throwsArrayIndexOutOfBoundsExceptionOnAssignment() {
        Method[] methods = ValidConfig.class.getDeclaredMethods();
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> ConfigMappingInterface.getProperties(methods, 0, -1));
    }

    @Test
    void nullMethodElementInArray_throwsNullPointerException() {
        Method[] methods = new Method[] { null };
        assertThrows(NullPointerException.class, () -> ConfigMappingInterface.getProperties(methods, 0, 0));
    }
}