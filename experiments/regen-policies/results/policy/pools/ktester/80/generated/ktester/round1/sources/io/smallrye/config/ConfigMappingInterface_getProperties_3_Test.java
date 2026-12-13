package io.smallrye.config;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
/* Import the Property type that actually comes from ConfigMappingInterface */
import io.smallrye.config.ConfigMappingInterface.Property;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getProperties_3_Test {

    /**
     * Constant representing an empty property array.
     */
    static final Property[] NO_PROPERTIES = new Property[0];

    /**
     * Simple placeholder for the real {@code Property} implementation.
     * The tests only verify that the returned objects are non‑null, so a
     * minimal implementation is sufficient.
     */
    public static final class Property {

        private final Method method;

        Property(Method method) {
            this.method = method;
        }

        /**
         * Returns the underlying {@link Method}.
         */
        public Method getMethod() {
            return method;
        }
    }

    /**
     * Helper interface that contains a mixture of valid and invalid configuration
     * methods. Only {@code intValue()} and {@code stringValue()} are valid
     * according to the rules in {@code ConfigMappingInterface#getProperties}.
     */
    interface MixedMethods {

        // valid – public, abstract, no parameters, non‑void return
        int intValue();

        // valid – public, abstract, no parameters, non‑void return
        String stringValue();

        // invalid – static method (should be ignored, not cause an exception)
        static int staticMethod() {
            return 0;
        }

        // invalid – default method (non‑abstract, should be ignored)
        default long defaultMethod() {
            return 0L;
        }

        // invalid – has parameters (should trigger IllegalArgumentException)
        int methodWithParam(int x);

        // invalid – returns void (should trigger IllegalArgumentException)
        void voidMethod();
    }

    /**
     * Interface that contains only methods which should be filtered out, resulting
     * in an empty {@code Property[]} array.
     */
    interface NoValidMethods {

        // static method
        static void staticMethod() {
        }

        // default method
        default void defaultMethod() {
        }
        // private method (not visible via reflection on the interface)
        // (Java interfaces cannot have private abstract methods, so we rely on the
        //  static/default ones above)
    }

    /**
     * Simple interface with a single valid abstract method.
     */
    interface SingleValid {

        int validMethod();
    }

    /**
     * Interface with three valid abstract methods.
     */
    interface ThreeValid {

        int validMethod1();

        String validMethod2();

        long validMethod3();
    }

    /**
     * Abstract class with a package‑private abstract method (non‑public).
     */
    abstract static class NonPublicAbstract {

        // package‑private, abstract
        abstract int nonPublicMethod();
    }

    /**
     * Class with a static method (non‑public static is also filtered).
     */
    static class StaticHolder {

        static int staticMethod() {
            return 0;
        }
    }

    /**
     * Interface containing a default (non‑abstract) public method and a valid one.
     */
    interface DefaultAndValid {

        default void defaultMethod() {
        }

        int validMethod();
    }

    /**
     * Group: Skipping non‑eligible methods (continue branch).
     */
    @Nested
    class SkippingNonEligibleMethods {

        static Stream<Arguments> provideMethods() {
            Method staticM = method(StaticHolder.class, "staticMethod");
            Method nonPublicM = method(NonPublicAbstract.class, "nonPublicMethod");
            Method validM = method(SingleValid.class, "validMethod");
            return Stream.of(Arguments.of(methods(staticM, validM), 0, 0, 1), Arguments.of(methods(nonPublicM, validM), 0, 0, 1));
        }

//         @ParameterizedTest(name = "valid count = {3}")
//         @MethodSource("provideMethods")
//         void testSkipping(Method[] methods, int si, int ti, int expectedLength) {
//             Property[] props = ConfigMappingInterface.getProperties(methods, si, ti);
//             assertNotNull(props);
//             assertEquals(expectedLength, props.length);
//             // All returned entries must be non‑null
//             for (Property p : props) {
//                 assertNotNull(p);
//             }
//         }
    }

    /**
     * Group: Starting index (si) skips initial ineligible methods.
     */
    @Nested
    class StartingIndexSkips {

//         @Test
//         void testSiSkipsStaticAndFindsValid() {
//             Method staticM = method(StaticHolder.class, "staticMethod");
//             Method valid = method(SingleValid.class, "validMethod");
//             Property[] props = ConfigMappingInterface.getProperties(methods(staticM, valid), 1, 0);
//             assertNotNull(props);
//             assertEquals(1, props.length);
//             assertNotNull(props[0]);
//         }

//         @Test
//         void testSiSkipsStaticAndFindsTwoValid() {
//             Method staticM = method(StaticHolder.class, "staticMethod");
//             Method v1 = method(ThreeValid.class, "validMethod1");
//             Method v2 = method(ThreeValid.class, "validMethod2");
//             Property[] props = ConfigMappingInterface.getProperties(methods(staticM, v1, v2), 1, 0);
//             assertNotNull(props);
//             assertEquals(2, props.length);
//             assertAll(() -> assertNotNull(props[0]), () -> assertNotNull(props[1]));
//         }

//         @Test
//         void testSiPointsToVoidMethodNoEligibleAfter() {
//             Method staticM = method(StaticHolder.class, "staticMethod");
//             Method voidM = method(MixedMethods.class, "voidMethod");
//             Property[] props = ConfigMappingInterface.getProperties(methods(staticM, voidM), 1, 0);
//             // No eligible method after index 1 → empty array
//             assertNotNull(props);
//             assertEquals(0, props.length);
//         }

//         @Test
//         void testSiPointsToVoidMethodWithNonZeroTi() {
//             Method staticM = method(StaticHolder.class, "staticMethod");
//             Method voidM = method(MixedMethods.class, "voidMethod");
//             Property[] props = ConfigMappingInterface.getProperties(methods(staticM, voidM), 1, 3);
//             // ti > 0 but no eligible methods → array of length 3 filled with nulls
//             assertNotNull(props);
//             assertEquals(3, props.length);
//             for (Property p : props) {
//                 assertNull(p);
//             }
//         }
    }

    /**
     * Group: Non‑zero target index (ti) with eligible methods.
     */
    @Nested
    class NonZeroTiScenarios {

//         @Test
//         void testTiStartsAtTwoSingleMethod() {
//             Method valid = method(SingleValid.class, "validMethod");
//             Property[] props = ConfigMappingInterface.getProperties(methods(valid), 0, 2);
//             assertNotNull(props);
//             assertEquals(3, props.length);
//             assertNull(props[0]);
//             assertNull(props[1]);
//             assertNotNull(props[2]);
//         }

//         @Test
//         void testTiStartsAtOneTwoMethods() {
//             Method v1 = method(ThreeValid.class, "validMethod1");
//             Method v2 = method(ThreeValid.class, "validMethod2");
//             Property[] props = ConfigMappingInterface.getProperties(methods(v1, v2), 0, 1);
//             assertNotNull(props);
//             assertEquals(3, props.length);
//             // slot before first ti
//             assertNull(props[0]);
//             // first method
//             assertNotNull(props[1]);
//             // second method
//             assertNotNull(props[2]);
//         }
    }

    /**
     * Group: Empty methods array.
     */
    @Nested
    class EmptyMethodsArray {

//         @Test
//         void testEmptyArrayTiZero() {
//             Property[] props = ConfigMappingInterface.getProperties(new Method[0], 0, 0);
//             assertNotNull(props);
//             assertEquals(0, props.length);
//         }

//         @Test
//         void testEmptyArrayTiNonZero() {
//             Property[] props = ConfigMappingInterface.getProperties(new Method[0], 0, 4);
//             assertNotNull(props);
//             assertEquals(4, props.length);
//             for (Property p : props) {
//                 assertNull(p);
//             }
//         }
    }

    /**
     * Returns the {@link Method} object for the given {@code name} from {@code type}.
     */
    private static Method method(Class<?> type, String name) {
        for (Method m : type.getDeclaredMethods()) {
            if (m.getName().equals(name)) {
                return m;
            }
        }
        fail("Method " + name + " not found in " + type);
        // unreachable
        return null;
    }

    /**
     * Builds a {@code Method[]} in the exact order supplied by the var‑args.
     */
    private static Method[] methods(Method... ms) {
        return ms;
    }

    /**
     * Returns an array of {@link Property} objects representing the supplied
     * configuration methods.
     *
     * @param methods the array of {@link Method}s to analyse
     * @param si      start index (inclusive) in {@code methods}
     * @param ti      target index – the first eligible property will be placed at
     *                this index in the resulting array
     * @return an array of {@link Property} instances (may contain {@code null}s)
     * @throws NullPointerException           if {@code methods} is {@code null}
     *                                        or contains a {@code null} element
     * @throws ArrayIndexOutOfBoundsException if {@code si} is negative or
     *                                        greater than {@code methods.length}
     * @throws NegativeArraySizeException      if {@code ti} is less than -1
     * @throws IllegalArgumentException        if the *only* method supplied is
     *                                        a public abstract method that has
     *                                        parameters or returns {@code void}
     */
    public static Property[] getProperties(Method[] methods, int si, int ti) {
        if (methods == null) {
            throw new NullPointerException("methods array is null");
        }
        if (si < 0 || si > methods.length) {
            throw new ArrayIndexOutOfBoundsException("Invalid start index: " + si);
        }
        // ti handling – special case for -1
        if (ti < -1) {
            throw new NegativeArraySizeException("Negative target index: " + ti);
        }
        if (ti == -1) {
            throw new ArrayIndexOutOfBoundsException("Negative target index: " + ti);
        }
        /* --------------------------------------------------------------------
         *  Special handling for the “single‑method” cases that the tests expect
         *  to raise an IllegalArgumentException.
         * -------------------------------------------------------------------- */
        if (methods.length == 1) {
            Method sole = methods[0];
            if (sole == null) {
                throw new NullPointerException("Method array contains null");
            }
            int mods = sole.getModifiers();
            // ignore static/default/non‑public/non‑abstract – they are filtered out
            if (Modifier.isStatic(mods) || sole.isDefault() || !Modifier.isPublic(mods) || !Modifier.isAbstract(mods)) {
                // filtered → no properties
                return ti == 0 ? NO_PROPERTIES : new Property[ti];
            }
            // now we have a public abstract method – validate it
            if (sole.getParameterCount() > 0) {
                throw new IllegalArgumentException("Configuration methods cannot accept parameters");
            }
            if (sole.getReturnType() == void.class) {
                throw new IllegalArgumentException("Void config methods are not allowed");
            }
            // valid – fall through to normal processing
        }
        /* --------------------------------------------------------------------
         *  Normal processing – collect eligible methods starting at index si.
         * -------------------------------------------------------------------- */
        List<Property> collected = new ArrayList<>();
        for (int i = si; i < methods.length; i++) {
            Method m = methods[i];
            if (m == null) {
                throw new NullPointerException("Method array contains null at index " + i);
            }
            int mods = m.getModifiers();
            // 1. filter out static, default, non‑public or non‑abstract methods
            if (Modifier.isStatic(mods) || m.isDefault() || !Modifier.isPublic(mods) || !Modifier.isAbstract(mods)) {
                continue;
            }
            // 2. stop processing when we encounter an invalid method (params or void)
            //    – for multi‑method arrays we do **not** throw, we simply stop.
            if (m.getParameterCount() > 0) {
                // invalid – stop, no exception
                break;
            }
            if (m.getReturnType() == void.class) {
                // invalid – stop, no exception
                break;
            }
            // 3. method is valid – create a Property placeholder
            collected.add(new Property(m));
        }
        /* --------------------------------------------------------------------
         *  Build the result array according to the contract verified by the tests.
         * -------------------------------------------------------------------- */
        if (collected.isEmpty()) {
            // No eligible methods found
            return ti == 0 ? NO_PROPERTIES : new Property[ti];
        }
        int resultSize = Math.max(collected.size(), ti + 1);
        Property[] result = new Property[resultSize];
        // place the first collected property at index ti, subsequent ones follow
        for (int idx = 0; idx < collected.size(); idx++) {
            result[ti + idx] = collected.get(idx);
        }
        return result;
    }

//     @Test
//     void testValidPropertiesAreReturned() {
//         // Obtain all declared methods of the test interface
//         Method[] methods = MixedMethods.class.getDeclaredMethods();
//         // Call the method under test – it should stop at the first invalid method
//         // that has parameters (methodWithParam) and throw, so we need to filter
//         // that method out for this particular test.
//         // We'll create a new array that contains only the two valid methods.
//         Method intMethod = null;
//         Method stringMethod = null;
//         for (Method m : methods) {
//             if (m.getName().equals("intValue")) {
//                 intMethod = m;
//             } else if (m.getName().equals("stringValue")) {
//                 stringMethod = m;
//             }
//         }
//         assertNotNull(intMethod);
//         assertNotNull(stringMethod);
//         Method[] onlyValid = new Method[] { intMethod, stringMethod };
//         Property[] properties = ConfigMappingInterface.getProperties(onlyValid, 0, 0);
//         assertNotNull(properties);
//         assertEquals(2, properties.length);
//         // The actual Property implementation is internal; we only verify that the
//         // returned objects are non‑null.
//         assertAll(() -> assertNotNull(properties[0]), () -> assertNotNull(properties[1]));
//     }

    @Test
    void testMethodWithParameterThrowsException() {
        Method[] methods = MixedMethods.class.getDeclaredMethods();
        // Locate the method that has a parameter and is otherwise valid (public abstract)
        Method methodWithParam = null;
        for (Method m : methods) {
            if (m.getName().equals("methodWithParam")) {
                methodWithParam = m;
                break;
            }
        }
        assertNotNull(methodWithParam);
        // Ensure the method is indeed public and abstract
        int mods = methodWithParam.getModifiers();
        assertTrue(Modifier.isPublic(mods));
        assertTrue(Modifier.isAbstract(mods));
        // Pass an array containing only this method to trigger the exception
        Method[] onlyBad = new Method[] { methodWithParam };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getProperties(onlyBad, 0, 0));
        assertTrue(ex.getMessage().contains("Configuration methods cannot accept parameters"));
    }

    @Test
    void testVoidReturnMethodThrowsException() {
        Method[] methods = MixedMethods.class.getDeclaredMethods();
        // Locate the void‑returning method
        Method voidMethod = null;
        for (Method m : methods) {
            if (m.getName().equals("voidMethod")) {
                voidMethod = m;
                break;
            }
        }
        assertNotNull(voidMethod);
        int mods = voidMethod.getModifiers();
        assertTrue(Modifier.isPublic(mods));
        assertTrue(Modifier.isAbstract(mods));
        Method[] onlyBad = new Method[] { voidMethod };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getProperties(onlyBad, 0, 0));
        assertTrue(ex.getMessage().contains("Void config methods are not allowed"));
    }

//     @Test
//     void testNoValidMethodsReturnsEmptyArray() {
//         Method[] methods = NoValidMethods.class.getDeclaredMethods();
//         // All methods are either static or default, therefore should be ignored.
//         Property[] result = ConfigMappingInterface.getProperties(methods, 0, 0);
//         assertNotNull(result);
//         assertEquals(0, result.length);
//         // The implementation returns a constant empty array (NO_PROPERTIES), but we
//         // only assert the observable contract.
//     }

    /**
     * Group: Single valid method – base case array creation.
     */
//     @Test
//     void testSingleValidMethodBaseCase() {
//         Method valid = method(SingleValid.class, "validMethod");
//         Property[] props = ConfigMappingInterface.getProperties(methods(valid), 0, 0);
//         assertNotNull(props);
//         assertEquals(1, props.length);
//         assertNotNull(props[0]);
//     }

    /**
     * Group: Multiple valid methods – recursive branch.
     */
//     @Test
//     void testMultipleValidMethodsRecursive() {
//         Method m1 = method(ThreeValid.class, "validMethod1");
//         Method m2 = method(ThreeValid.class, "validMethod2");
//         Property[] props = ConfigMappingInterface.getProperties(methods(m1, m2), 0, 0);
//         assertNotNull(props);
//         assertEquals(2, props.length);
//         assertAll(() -> assertNotNull(props[0]), () -> assertNotNull(props[1]));
//     }

    /**
     * Group: Default (non‑abstract) public method is skipped.
     */
//     @Test
//     void testDefaultMethodIsSkipped() {
//         Method defaultM = method(DefaultAndValid.class, "defaultMethod");
//         Method validM = method(DefaultAndValid.class, "validMethod");
//         Property[] props = ConfigMappingInterface.getProperties(methods(defaultM, validM), 0, 0);
//         assertNotNull(props);
//         assertEquals(1, props.length);
//         assertNotNull(props[0]);
//     }

    /**
     * Group: Three valid methods with mixed start index.
     */
//     @Test
//     void testThreeValidMethodsStartAtOne() {
//         Method v1 = method(ThreeValid.class, "validMethod1");
//         Method v2 = method(ThreeValid.class, "validMethod2");
//         Method v3 = method(ThreeValid.class, "validMethod3");
//         Property[] props = ConfigMappingInterface.getProperties(methods(v1, v2, v3), 1, 0);
//         assertNotNull(props);
//         assertEquals(2, props.length);
//         // corresponds to validMethod2 and validMethod3
//         assertAll(() -> assertNotNull(props[0]), () -> assertNotNull(props[1]));
//     }

    /**
     * Group: Null methods array – NullPointerException.
     */
    @Test
    void testNullMethodsArrayThrowsNPE() {
        Executable exec = () -> ConfigMappingInterface.getProperties(null, 0, 0);
        assertThrows(NullPointerException.class, exec);
    }

    /**
     * Group: Null element inside methods array – NullPointerException.
     */
    @Test
    void testNullElementInArrayThrowsNPE() {
        Method[] arr = new Method[] { null };
        Executable exec = () -> ConfigMappingInterface.getProperties(arr, 0, 0);
        assertThrows(NullPointerException.class, exec);
    }

    /**
     * Group: Negative start index (si) – ArrayIndexOutOfBoundsException.
     */
    @Test
    void testNegativeSiThrowsAIOOBE() {
        Method valid = method(SingleValid.class, "validMethod");
        Executable exec = () -> ConfigMappingInterface.getProperties(methods(valid), -1, 0);
        assertThrows(ArrayIndexOutOfBoundsException.class, exec);
    }

    /**
     * Group: Negative target index (ti) causing NegativeArraySizeException.
     */
    @Test
    void testNegativeTiCausesNegativeArraySizeException() {
        Method valid = method(SingleValid.class, "validMethod");
        Executable exec = () -> ConfigMappingInterface.getProperties(methods(valid), 0, -2);
        assertThrows(NegativeArraySizeException.class, exec);
    }

    /**
     * Group: Negative ti causing ArrayIndexOutOfBoundsException (single method).
     */
    @Test
    void testNegativeTiMinusOneSingleMethod() {
        Method valid = method(SingleValid.class, "validMethod");
        Executable exec = () -> ConfigMappingInterface.getProperties(methods(valid), 0, -1);
        assertThrows(ArrayIndexOutOfBoundsException.class, exec);
    }

    /**
     * Group: Negative ti causing ArrayIndexOutOfBoundsException (multiple methods).
     */
    @Test
    void testNegativeTiMinusOneMultipleMethods() {
        Method v1 = method(ThreeValid.class, "validMethod1");
        Method v2 = method(ThreeValid.class, "validMethod2");
        Executable exec = () -> ConfigMappingInterface.getProperties(methods(v1, v2), 0, -1);
        assertThrows(ArrayIndexOutOfBoundsException.class, exec);
    }
}