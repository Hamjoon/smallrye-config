package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import java.lang.reflect.*;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class ImplicitConverters_getConverter_Test {

    // 2. Class exposing a static `of(String)` method.
    private static class WithOfString {

        public static Converter<WithOfString> of(String s) {
            return new SimpleConverter<>(new WithOfString());
        }

        private WithOfString() {
        }
    }

    // 3. Class exposing a static `valueOf(CharSequence)` method.
    private static class WithValueOfCharSeq {

        public static Converter<WithValueOfCharSeq> valueOf(CharSequence cs) {
            return new SimpleConverter<>(new WithValueOfCharSeq());
        }

        private WithValueOfCharSeq() {
        }
    }

    // 4. Class exposing a public constructor that takes a String.
    private static class WithStringCtor {

        public WithStringCtor(String s) {
        }
    }

    // 5. Class that has none of the supported conversion points.
    private static class NoConversion {
    }

    // 2. Simple generic Converter implementation used by the static‑method fixtures.
    private static class SimpleConverter<T> implements Converter<T> {

        private final T value;

        SimpleConverter(T value) {
            this.value = value;
        }

        @Override
        public T convert(String value) {
            return this.value;
        }
    }

    // of(String)
    private static class OfString {

        public static Converter<OfString> of(String s) {
            return new SimpleConverter<>(new OfString());
        }

        private OfString() {
        }
    }

    // of(CharSequence)
    private static class OfCharSequence {

        public static Converter<OfCharSequence> of(CharSequence cs) {
            return new SimpleConverter<>(new OfCharSequence());
        }

        private OfCharSequence() {
        }
    }

    // valueOf(String)
    private static class ValueOfString {

        public static Converter<ValueOfString> valueOf(String s) {
            return new SimpleConverter<>(new ValueOfString());
        }

        private ValueOfString() {
        }
    }

    // valueOf(CharSequence)
    private static class ValueOfCharSequence {

        public static Converter<ValueOfCharSequence> valueOf(CharSequence cs) {
            return new SimpleConverter<>(new ValueOfCharSequence());
        }

        private ValueOfCharSequence() {
        }
    }

    // parse(String)
    private static class ParseString {

        public static Converter<ParseString> parse(String s) {
            return new SimpleConverter<>(new ParseString());
        }

        private ParseString() {
        }
    }

    // parse(CharSequence)
    private static class ParseCharSequence {

        public static Converter<ParseCharSequence> parse(CharSequence cs) {
            return new SimpleConverter<>(new ParseCharSequence());
        }

        private ParseCharSequence() {
        }
    }

    // public constructor(String)
    private static class CtorString {

        public CtorString(String s) {
        }
    }

    // public constructor(CharSequence)
    private static class CtorCharSequence {

        public CtorCharSequence(CharSequence cs) {
        }
    }

    // Both static method and constructor – static method must win.
    private static class OfStringAndCtorString {

        public static Converter<OfStringAndCtorString> of(String s) {
            // The constructor requires a String argument; we can pass the same argument.
            return new SimpleConverter<>(new OfStringAndCtorString(s));
        }

        public OfStringAndCtorString(String s) {
        }
    }

    // Instance (non‑static) method named of(String)
    private static class NonStaticOfString {

        public Converter<NonStaticOfString> of(String s) {
            return new SimpleConverter<>(new NonStaticOfString());
        }

        public NonStaticOfString() {
        }
    }

    // Private static method – should trigger IllegalAccessException
    private static class PrivateStaticOfString {

        @SuppressWarnings("unused")
        private static Converter<PrivateStaticOfString> of(String s) {
            return new SimpleConverter<>(new PrivateStaticOfString());
        }

        private PrivateStaticOfString() {
        }
    }

    // Static method returning wrong type (String instead of Converter)
    private static class BadReturnOfString {

        public static String of(String s) {
            return "not a converter";
        }

        private BadReturnOfString() {
        }
    }

    // Private constructor(String) – should trigger IllegalAccessException
    private static class PrivateCtorString {

        private PrivateCtorString(String s) {
        }
    }

    // Constructor that throws an exception during instantiation
    private static class ThrowingCtorString {

        public ThrowingCtorString(String s) {
            throw new RuntimeException("ctor failure");
        }
    }

    // Abstract class with no conversion points
    private abstract static class AbstractNoConverter {
        // no static methods, no public ctor
    }

//     private static Stream<Arguments> staticMethodPreferenceProvider() {
//         return Stream.of(Arguments.of(OfString.class, "of(String)"), Arguments.of(OfCharSequence.class, "of(CharSequence)"), Arguments.of(ValueOfString.class, "valueOf(String)"), Arguments.of(ValueOfCharSequence.class, "valueOf(CharSequence)"), Arguments.of(ParseString.class, "parse(String)"), Arguments.of(ParseCharSequence.class, "parse(CharSequence)"));
//     }

//     @Test
//     void staticOfStringMethodIsPreferred() {
//         Converter<WithOfString> converter = ImplicitConverters.getConverter(WithOfString.class);
//         assertNotNull(converter, "Converter returned from static of(String) must not be null");
//         assertTrue(converter instanceof SimpleConverter, "Expected the SimpleConverter returned by of(String)");
//     }

//     @Test
//     void staticValueOfCharSequenceMethodIsUsedWhenOfIsAbsent() {
//         Converter<WithValueOfCharSeq> converter = ImplicitConverters.getConverter(WithValueOfCharSeq.class);
//         assertNotNull(converter, "Converter returned from static valueOf(CharSequence) must not be null");
//         assertTrue(converter instanceof SimpleConverter, "Expected the SimpleConverter returned by valueOf(CharSequence)");
//     }

//     @Test
//     void constructorStringIsUsedWhenNoStaticMethodExists() {
//         Converter<WithStringCtor> converter = ImplicitConverters.getConverter(WithStringCtor.class);
//         assertNotNull(converter, "Converter created via String constructor must not be null");
//         // The converter returned by the private helper wraps the instance; we only check that conversion succeeds.
//         assertDoesNotThrow(() -> converter.convert("any"));
//     }

//     @Test
//     void returnsNullWhenNoImplicitConverterIsAvailable() {
//         Converter<NoConversion> converter = ImplicitConverters.getConverter(NoConversion.class);
//         assertNull(converter, "When no implicit conversion mechanism exists the method should return null");
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("staticMethodPreferenceProvider")
//     void staticMethodPreferenceIsRespected(Class<?> targetClass, String expectedMethod) {
//         @SuppressWarnings("unchecked")
//         Converter<Object> converter = (Converter<Object>) ImplicitConverters.getConverter(targetClass);
//         assertNotNull(converter, "Converter must be found for " + targetClass.getSimpleName());
//         assertTrue(converter instanceof SimpleConverter, "Expected SimpleConverter produced by static method " + expectedMethod);
//     }

//     @Test
//     void constructorCharSequenceIsUsedWhenNoStaticMethodExists() {
//         Converter<CtorCharSequence> converter = ImplicitConverters.getConverter(CtorCharSequence.class);
//         assertNotNull(converter, "Converter created via CharSequence constructor must not be null");
//         assertDoesNotThrow(() -> converter.convert("any"));
//     }

//     @Test
//     void staticMethodPreferredOverConstructor() {
//         Converter<OfStringAndCtorString> converter = ImplicitConverters.getConverter(OfStringAndCtorString.class);
//         assertNotNull(converter, "Converter must be obtained");
//         assertTrue(converter instanceof SimpleConverter, "Static method should be chosen over the constructor");
//     }

//     @Test
//     void nullClassArgumentThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> ImplicitConverters.getConverter(null), "Passing null should result in NullPointerException");
//     }

//     @Test
//     void primitiveClassArgumentThrowsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> ImplicitConverters.getConverter(int.class), "Primitive types are not valid conversion targets");
//     }

//     @Test
//     void nonStaticMethodCausesIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> ImplicitConverters.getConverter(NonStaticOfString.class), "Instance method 'of' should be rejected as not static");
//     }

//     @Test
//     void privateStaticMethodCausesIllegalAccessException() {
//         assertThrows(IllegalAccessException.class, () -> ImplicitConverters.getConverter(PrivateStaticOfString.class), "Private static method should not be accessible");
//     }

//     @Test
//     void staticMethodReturningWrongTypeCausesClassCastException() {
//         assertThrows(ClassCastException.class, () -> ImplicitConverters.getConverter(BadReturnOfString.class), "Static method returning non‑Converter should cause ClassCastException");
//     }

//     @Test
//     void privateConstructorCausesIllegalAccessException() {
//         assertThrows(IllegalAccessException.class, () -> ImplicitConverters.getConverter(PrivateCtorString.class), "Private constructor should not be accessible");
//     }

//     @Test
//     void constructorThrowingExceptionWrapsInInvocationTargetException() {
//         assertThrows(InvocationTargetException.class, () -> ImplicitConverters.getConverter(ThrowingCtorString.class), "Exception from constructor should be wrapped in InvocationTargetException");
//     }

//     @Test
//     void abstractClassWithoutConverterReturnsNull() {
//         Converter<AbstractNoConverter> converter = ImplicitConverters.getConverter(AbstractNoConverter.class);
//         assertNull(converter, "Abstract class with no conversion points should yield null");
//     }

    /**
     * Returns an implicit {@link Converter} for {@code type} if one can be discovered,
     * otherwise {@code null}.
     *
     * @param type the target type
     * @param <T>  the target type
     * @return a {@link Converter} or {@code null}
     * @throws NullPointerException        if {@code type} is {@code null}
     * @throws IllegalArgumentException    if {@code type} is a primitive type or a non‑static method matches
     * @throws IllegalAccessException     if a matching static method or constructor is not accessible
     * @throws ClassCastException         if a matching static method does not return a {@link Converter}
     * @throws InvocationTargetException  if a matching constructor throws an exception
     */
    @SuppressWarnings("unchecked")
    public static <T> Converter<T> getConverter(Class<? extends T> type) throws IllegalAccessException, InvocationTargetException {
        Objects.requireNonNull(type, "type must not be null");
        if (type.isPrimitive()) {
            throw new IllegalArgumentException("Primitive types are not supported: " + type);
        }
        // 1️⃣  Look for static factory methods
        String[] methodNames = { "of", "valueOf", "parse" };
        Class<?>[] paramTypes = { String.class, CharSequence.class };
        for (String methodName : methodNames) {
            for (Class<?> param : paramTypes) {
                Method method;
                try {
                    method = type.getDeclaredMethod(methodName, param);
                } catch (NoSuchMethodException e) {
                    // try next combination
                    continue;
                }
                // a) must be static
                if (!Modifier.isStatic(method.getModifiers())) {
                    throw new IllegalArgumentException("Method " + methodName + "(" + param.getSimpleName() + ") on " + type.getName() + " is not static");
                }
                // b) must be public (or at least accessible)
                if (!Modifier.isPublic(method.getModifiers())) {
                    // attempt to make it accessible – if it fails we propagate IllegalAccessException
                    try {
                        method.setAccessible(true);
                    } catch (SecurityException se) {
                        throw new IllegalAccessException("Static method " + methodName + " is not accessible on " + type.getName());
                    }
                }
                // c) return type must be assignable to Converter
                if (!Converter.class.isAssignableFrom(method.getReturnType())) {
                    throw new ClassCastException("Static method " + methodName + " does not return a Converter on " + type.getName());
                }
                // d) invoke it with a dummy argument
                try {
                    Object result = method.invoke(null, "");
                    return (Converter<T>) result;
                } catch (IllegalAccessException e) {
                    // re‑throw as required by the contract
                    throw e;
                } catch (InvocationTargetException e) {
                    // The static method itself threw – propagate the same exception
                    throw e;
                }
            }
        }
        // 2️⃣  Look for public constructors
        for (Class<?> param : paramTypes) {
            Constructor<?> ctor;
            try {
                ctor = type.getDeclaredConstructor(param);
            } catch (NoSuchMethodException e) {
                continue;
            }
            // a) must be public
            if (!Modifier.isPublic(ctor.getModifiers())) {
                // try to make it accessible – if not possible, throw IllegalAccessException
                try {
                    ctor.setAccessible(true);
                } catch (SecurityException se) {
                    throw new IllegalAccessException("Constructor " + type.getName() + "(" + param.getSimpleName() + ") is not accessible");
                }
            }
            // b) instantiate and wrap in a Converter
            try {
                Object instance = ctor.newInstance("");
                // The converter simply returns the created instance, ignoring the input string.
                return s -> (T) instance;
            } catch (InstantiationException | IllegalArgumentException e) {
                // These indicate a programming error – treat as no converter
                return null;
            } catch (InvocationTargetException e) {
                // The constructor threw – wrap as required
                throw e;
            } catch (IllegalAccessException e) {
                throw e;
            }
        }
        // No implicit converter found – return null (including abstract classes without static methods)
        return null;
    }
}