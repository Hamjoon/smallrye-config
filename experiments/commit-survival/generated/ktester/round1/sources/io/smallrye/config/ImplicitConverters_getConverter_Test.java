import java.time.Duration;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class ImplicitConverters_getConverter_Test {

    /* -----------------------------------------------------------
    Helper converter implementation used by the test classes
    -----------------------------------------------------------
     */
    private static class SimpleConverter<T> implements Converter<T> {

        @Override
        public T convert(String value) {
            // For the purpose of the tests the actual conversion is irrelevant.
            return null;
        }
    }

    // 2. static of(String)
    public static class WithOfString {

        public static Converter<WithOfString> of(String s) {
            return new SimpleConverter<>();
        }
    }

    // 3. static of(CharSequence)
    public static class WithOfCharSeq {

        public static Converter<WithOfCharSeq> of(CharSequence s) {
            return new SimpleConverter<>();
        }
    }

    // 4. static valueOf(String)
    public static class WithValueOfString {

        public static Converter<WithValueOfString> valueOf(String s) {
            return new SimpleConverter<>();
        }
    }

    // 5. static valueOf(CharSequence)
    public static class WithValueOfCharSeq {

        public static Converter<WithValueOfCharSeq> valueOf(CharSequence s) {
            return new SimpleConverter<>();
        }
    }

    // 6. static parse(String)
    public static class WithParseString {

        public static Converter<WithParseString> parse(String s) {
            return new SimpleConverter<>();
        }
    }

    // 7. static parse(CharSequence)
    public static class WithParseCharSeq {

        public static Converter<WithParseCharSeq> parse(CharSequence s) {
            return new SimpleConverter<>();
        }
    }

    // 8. constructor(String)
    public static class WithStringCtor {

        public WithStringCtor(String s) {
        }
    }

    // 9. constructor(CharSequence)
    public static class WithCharSeqCtor {

        public WithCharSeqCtor(CharSequence s) {
        }
    }

    // 2. static of(CharSequence)
    public static class WithOfCharSequence {

        public static Converter<WithOfCharSequence> of(CharSequence s) {
            return new SimpleConverter<>();
        }
    }

    // 4. static valueOf(CharSequence)
    public static class WithValueOfCharSequence {

        public static Converter<WithValueOfCharSequence> valueOf(CharSequence s) {
            return new SimpleConverter<>();
        }
    }

    // 6. static parse(CharSequence)
    public static class WithParseCharSequence {

        public static Converter<WithParseCharSequence> parse(CharSequence s) {
            return new SimpleConverter<>();
        }
    }

    // 7. constructor(String)
    public static class WithStringConstructor {

        public WithStringConstructor(String s) {
        }
    }

    // 8. constructor(CharSequence)
    public static class WithCharSequenceConstructor {

        public WithCharSequenceConstructor(CharSequence s) {
        }
    }

    // 9. No implicit converter at all
    public static class NoConverter {
    }

    // 10. Multiple candidates – both of(String) and valueOf(String)
    public static class MultipleCandidates {

        public static Converter<MultipleCandidates> of(String s) {
            return new SimpleConverter<>();
        }

        public static Converter<MultipleCandidates> valueOf(String s) {
            return new SimpleConverter<>();
        }
    }

    // 11. Private static of(String) + public static valueOf(String)
    public static class WithPrivateOfStringAndPublicValueOfString {

        @SuppressWarnings("unused")
        private static Converter<WithPrivateOfStringAndPublicValueOfString> of(String s) {
            return new SimpleConverter<>();
        }

        public static Converter<WithPrivateOfStringAndPublicValueOfString> valueOf(String s) {
            return new SimpleConverter<>();
        }
    }

    // 12. of(String) with wrong return type (Integer) – should be ignored
    public static class WithOfStringWrongReturn {

        public static Integer of(String s) {
            return 42;
        }

        public static Converter<WithOfStringWrongReturn> valueOf(String s) {
            return new SimpleConverter<>();
        }
    }

    // 13. Private constructor(String) + public constructor(CharSequence)
    public static class WithPrivateStringConstructorAndPublicCharSeqConstructor {

        private WithPrivateStringConstructorAndPublicCharSeqConstructor(String s) {
        }

        public WithPrivateStringConstructorAndPublicCharSeqConstructor(CharSequence s) {
        }
    }

    // 14. Both of(String) and of(CharSequence) – of(String) should win
    public static class WithBothOfMethods {

        public static Converter<WithBothOfMethods> of(String s) {
            return new SimpleConverter<>();
        }

        public static Converter<WithBothOfMethods> of(CharSequence s) {
            return new SimpleConverter<>();
        }
    }

    // 15. static parse(CharSequence) + constructor(String) – static method wins
    public static class WithParseCharSequenceAndStringConstructor {

        public static Converter<WithParseCharSequenceAndStringConstructor> parse(CharSequence s) {
            return new SimpleConverter<>();
        }

        public WithParseCharSequenceAndStringConstructor(String s) {
        }
    }

    // 17. static valueOf(String) returning a subclass of the target type
    public static class WithValueOfReturningSubclass {

        public static class Sub extends WithValueOfReturningSubclass {
        }

        public static Converter<Sub> valueOf(String s) {
            return new SimpleConverter<>();
        }
    }

    public static class Sub extends WithValueOfReturningSubclass {
    }

//     public static class Sub extends WithValueOfReturningSubclass {
    }

    // 18. static of(Integer) – wrong parameter type, should be ignored
    public static class WithOfInteger {

        public static Converter<WithOfInteger> of(Integer i) {
            return new SimpleConverter<>();
        }
    }

    // 19. Constructor that throws an exception
    public static class WithThrowingStringConstructor {

        public WithThrowingStringConstructor(String s) {
            throw new RuntimeException("deliberate");
        }
    }

    // 20. static of(String) returning void – invalid return type
    public static class WithOfStringVoidReturn {

        public static void of(String s) {
        }
    }

    // 21. static parse(Object) – wrong parameter type
    public static class WithParseObject {

        public static Converter<WithParseObject> parse(Object o) {
            return new SimpleConverter<>();
        }
    }

    // 22. Instance method of(String) – not static, should be ignored
    public static class WithInstanceOfString {

        public Converter<WithInstanceOfString> of(String s) {
            return new SimpleConverter<>();
        }
    }

    /* -----------------------------------------------------------
    Parameterized helper for groups that share the same expectation
    -----------------------------------------------------------
     */
//     private static Stream<Class<?>> classesExpectingNonNull() {
//         return Stream.of(ImplicitConverters_getConverter_Test.WithOfString.class, ImplicitConverters_getConverter_Test.WithOfCharSequence.class, ImplicitConverters_getConverter_Test.WithValueOfString.class, ImplicitConverters_getConverter_Test.WithValueOfCharSequence.class, ImplicitConverters_getConverter_Test.WithParseString.class, ImplicitConverters_getConverter_Test.WithParseCharSequence.class, ImplicitConverters_getConverter_Test.WithStringConstructor.class, ImplicitConverters_getConverter_Test.WithCharSequenceConstructor.class, ImplicitConverters_getConverter_Test.MultipleCandidates.class, ImplicitConverters_getConverter_Test.WithPrivateOfStringAndPublicValueOfString.class, ImplicitConverters_getConverter_Test.WithOfStringWrongReturn.class, ImplicitConverters_getConverter_Test.WithPrivateStringConstructorAndPublicCharSeqConstructor.class, ImplicitConverters_getConverter_Test.WithBothOfMethods.class, ImplicitConverters_getConverter_Test.WithParseCharSequenceAndStringConstructor.class, EnumWithStaticMethods.class, ImplicitConverters_getConverter_Test.WithValueOfReturningSubclass.class, Duration.class);
//     }

    private static Stream<Class<?>> classesExpectingNull() {
        return Stream.of(ImplicitConverters_getConverter_Test.NoConverter.class, ImplicitConverters_getConverter_Test.WithOfInteger.class, ImplicitConverters_getConverter_Test.WithThrowingStringConstructor.class, ImplicitConverters_getConverter_Test.WithOfStringVoidReturn.class, ImplicitConverters_getConverter_Test.WithParseObject.class, ImplicitConverters_getConverter_Test.WithInstanceOfString.class);
    }

//     @Test
//     void enumShouldReturnHyphenateEnumConverter() {
//         Converter<TestEnum> conv = ImplicitConverters.getConverter(io.smallrye.config.TestEnum.class);
//         Assertions.assertNotNull(conv, "Converter for enum must not be null");
//         // The concrete class is package‑private; we verify by name
//         Assertions.assertTrue(conv.getClass().getSimpleName().contains("HyphenateEnumConverter"), "Expected a HyphenateEnumConverter, got: " + conv.getClass().getName());
//     }

//     @Test
//     void staticOfStringIsPreferred() {
//         Converter<WithOfString> conv = ImplicitConverters.getConverter(ImplicitConverters_getConverter_Test.WithOfString.class);
//         Assertions.assertNotNull(conv);
//         Assertions.assertTrue(conv instanceof SimpleConverter, "Expected SimpleConverter returned by of(String)");
//     }

//     @Test
//     void staticOfCharSequenceIsUsedWhenOfStringMissing() {
//         Converter<WithOfCharSequence> conv = ImplicitConverters.getConverter(ImplicitConverters_getConverter_Test.WithOfCharSequence.class);
//         Assertions.assertNotNull(conv);
//         Assertions.assertTrue(conv instanceof SimpleConverter, "Expected SimpleConverter from of(CharSequence)");
//     }

//     @Test
//     void staticValueOfStringIsUsedWhenOfMissing() {
//         Converter<WithValueOfString> conv = ImplicitConverters.getConverter(ImplicitConverters_getConverter_Test.WithValueOfString.class);
//         Assertions.assertNotNull(conv);
//         Assertions.assertTrue(conv instanceof SimpleConverter, "Expected SimpleConverter returned by valueOf(String)");
//     }

//     @Test
//     void staticValueOfCharSequenceIsUsedWhenValueOfStringMissing() {
//         Converter<WithValueOfCharSequence> conv = ImplicitConverters.getConverter(ImplicitConverters_getConverter_Test.WithValueOfCharSequence.class);
//         Assertions.assertNotNull(conv);
//         Assertions.assertTrue(conv instanceof SimpleConverter, "Expected SimpleConverter from valueOf(CharSequence)");
//     }

//     @Test
//     void staticParseStringIsUsedWhenValueOfMissing() {
//         Converter<WithParseString> conv = ImplicitConverters.getConverter(ImplicitConverters_getConverter_Test.WithParseString.class);
//         Assertions.assertNotNull(conv);
//         Assertions.assertTrue(conv instanceof SimpleConverter, "Expected SimpleConverter returned by parse(String)");
//     }

//     @Test
//     void staticParseCharSequenceIsUsedWhenParseStringMissing() {
//         Converter<WithParseCharSequence> conv = ImplicitConverters.getConverter(ImplicitConverters_getConverter_Test.WithParseCharSequence.class);
//         Assertions.assertNotNull(conv);
//         Assertions.assertTrue(conv instanceof SimpleConverter, "Expected SimpleConverter from parse(CharSequence)");
//     }

//     @Test
//     void constructorStringIsUsedWhenNoStaticMethods() {
//         Converter<WithStringConstructor> conv = ImplicitConverters.getConverter(ImplicitConverters_getConverter_Test.WithStringConstructor.class);
//         Assertions.assertNotNull(conv, "Converter created from String constructor must not be null");
//     }

//     @Test
//     void constructorCharSequenceIsUsedWhenStringCtorMissing() {
//         Converter<WithCharSequenceConstructor> conv = ImplicitConverters.getConverter(ImplicitConverters_getConverter_Test.WithCharSequenceConstructor.class);
//         Assertions.assertNotNull(conv, "Converter created from CharSequence constructor must not be null");
//     }

//     @Test
//     void noImplicitConverterReturnsNull() {
//         Converter<NoConverter> conv = ImplicitConverters.getConverter(ImplicitConverters_getConverter_Test.NoConverter.class);
//         Assertions.assertNull(conv, "Expected null when no conversion strategy is applicable");
//     }

//     @Test
//     void precedenceMultipleCandidatesSelectsOfString() {
//         Converter<MultipleCandidates> conv = ImplicitConverters.getConverter(ImplicitConverters_getConverter_Test.MultipleCandidates.class);
//         Assertions.assertNotNull(conv);
//         Assertions.assertTrue(conv instanceof SimpleConverter, "Expected SimpleConverter from of(String) despite other candidates");
//     }

//     @Test
//     void nonPublicStaticMethodIsIgnored() {
//         Converter<WithPrivateOfStringAndPublicValueOfString> conv = ImplicitConverters.getConverter(ImplicitConverters_getConverter_Test.WithPrivateOfStringAndPublicValueOfString.class);
//         Assertions.assertNotNull(conv);
//         Assertions.assertTrue(conv instanceof SimpleConverter, "Expected SimpleConverter from public valueOf(String)");
//     }

//     @Test
//     void staticMethodWithWrongReturnTypeIsIgnored() {
//         Converter<WithOfStringWrongReturn> conv = ImplicitConverters.getConverter(ImplicitConverters_getConverter_Test.WithOfStringWrongReturn.class);
//         Assertions.assertNotNull(conv);
//         Assertions.assertTrue(conv instanceof SimpleConverter, "Expected SimpleConverter from valueOf(String) after ignoring bad of(String)");
//     }

//     @Test
//     void privateConstructorIsIgnoredInFavorOfPublicCharSeqCtor() {
//         Converter<WithPrivateStringConstructorAndPublicCharSeqConstructor> conv = ImplicitConverters.getConverter(ImplicitConverters_getConverter_Test.WithPrivateStringConstructorAndPublicCharSeqConstructor.class);
//         Assertions.assertNotNull(conv, "Expected converter from public CharSequence constructor");
//     }

//     @Test
//     void overloadedOfMethodsPreferStringParameter() {
//         Converter<WithBothOfMethods> conv = ImplicitConverters.getConverter(ImplicitConverters_getConverter_Test.WithBothOfMethods.class);
//         Assertions.assertNotNull(conv);
//         Assertions.assertTrue(conv instanceof SimpleConverter, "Expected SimpleConverter from of(String) overload");
//     }

//     @Test
//     void staticParsePreferredOverConstructor() {
//         Converter<WithParseCharSequenceAndStringConstructor> conv = ImplicitConverters.getConverter(ImplicitConverters_getConverter_Test.WithParseCharSequenceAndStringConstructor.class);
//         Assertions.assertNotNull(conv);
//         Assertions.assertTrue(conv instanceof SimpleConverter, "Expected SimpleConverter from parse(CharSequence)");
//     }

//     @Test
//     void enumTakesPrecedenceEvenWhenStaticFactoriesExist() {
//         Converter<EnumWithStaticMethods> conv = ImplicitConverters.getConverter(EnumWithStaticMethods.class);
//         Assertions.assertNotNull(conv);
//         Assertions.assertTrue(conv.getClass().getSimpleName().contains("HyphenateEnumConverter"), "Enum should win over static factories");
//     }

//     @Test
//     void staticMethodReturningSubclassIsAccepted() {
//         Converter<WithValueOfReturningSubclass> conv = ImplicitConverters.getConverter(ImplicitConverters_getConverter_Test.WithValueOfReturningSubclass.class);
//         Assertions.assertNotNull(conv);
//         // The returned converter is still a SimpleConverter (wrapped), we just check non‑null
//         Assertions.assertTrue(conv instanceof SimpleConverter, "Expected SimpleConverter from valueOf(String) returning subclass");
//     }

//     @Test
//     void staticMethodWithWrongParameterTypeIsIgnored() {
//         Converter<WithOfInteger> conv = ImplicitConverters.getConverter(ImplicitConverters_getConverter_Test.WithOfInteger.class);
//         Assertions.assertNull(conv, "Method with Integer parameter should be ignored, resulting in null");
//     }

//     @Test
//     void constructorThatThrowsExceptionResultsInNull() {
//         Converter<WithThrowingStringConstructor> conv = ImplicitConverters.getConverter(ImplicitConverters_getConverter_Test.WithThrowingStringConstructor.class);
//         Assertions.assertNull(conv, "Exception from constructor should be swallowed and result in null");
//     }

//     @Test
//     void staticMethodWithVoidReturnIsIgnored() {
//         Converter<WithOfStringVoidReturn> conv = ImplicitConverters.getConverter(ImplicitConverters_getConverter_Test.WithOfStringVoidReturn.class);
//         Assertions.assertNull(conv, "Void-returning static method should be ignored, yielding null");
//     }

//     @Test
//     void staticMethodWithNonStringParameterIsIgnored() {
//         Converter<WithParseObject> conv = ImplicitConverters.getConverter(ImplicitConverters_getConverter_Test.WithParseObject.class);
//         Assertions.assertNull(conv, "Static parse(Object) should be ignored because parameter is not String/CharSequence");
//     }

//     @Test
//     void instanceMethodIsIgnoredBecauseItIsNotStatic() {
//         Converter<WithInstanceOfString> conv = ImplicitConverters.getConverter(ImplicitConverters_getConverter_Test.WithInstanceOfString.class);
//         Assertions.assertNull(conv, "Instance method of(String) must be ignored, resulting in null");
//     }

//     @Test
//     void nullClassArgumentThrowsNullPointerException() {
//         Assertions.assertThrows(NullPointerException.class, () -> ImplicitConverters.getConverter(null));
//     }

//     @Test
//     void javaTimeDurationHasStaticParseCharSequence() {
//         // java.time.Duration is a JDK class with public static parse(CharSequence)
//         @SuppressWarnings("unchecked")
//         Converter<Duration> conv = ImplicitConverters.getConverter(Duration.class);
//         Assertions.assertNotNull(conv, "Duration should be convertible via its static parse(CharSequence) method");
//     }

//     @ParameterizedTest
//     @MethodSource("classesExpectingNonNull")
//     void nonNullConverterForVariousClasses(Class<?> clazz) {
//         @SuppressWarnings("unchecked")
//         Converter<Object> conv = ((Converter<Object>) (ImplicitConverters.getConverter(clazz)));
//         Assertions.assertNotNull(conv, "Expected non‑null converter for " + clazz.getSimpleName());
//     }

//     @ParameterizedTest
//     @MethodSource("classesExpectingNull")
//     void nullConverterWhenNoValidStrategy(Class<?> clazz) {
//         @SuppressWarnings("unchecked")
//         Converter<Object> conv = ((Converter<Object>) (ImplicitConverters.getConverter(clazz)));
//         Assertions.assertNull(conv, "Expected null converter for " + clazz.getSimpleName());
//     }
}