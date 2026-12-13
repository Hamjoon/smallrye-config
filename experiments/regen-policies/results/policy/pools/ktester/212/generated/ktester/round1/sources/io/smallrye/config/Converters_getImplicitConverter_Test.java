import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converters_getImplicitConverter_Test {

    class NoConverter {
    }

    class BadConverter {

        public static BadConverter of(String s) {
            throw new IllegalArgumentException("bad");
        }
    }

//     class BadConverter {

        public static BadConverter of(String s) {
            throw new IllegalArgumentException("bad");
        }
    }

//     class NoConverter {
    }

//     class BadConverter {

        public static BadConverter of(String s) {
            throw new IllegalArgumentException("bad");
        }
    }

    public static final class WithOfString {

        private final String value;

        private WithOfString(String value) {
            this.value = value;
        }

        public static WithOfString of(String s) {
            return new WithOfString(s);
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof WithOfString) && ((WithOfString) (o)).value.equals(this.value);
        }

        @Override
        public String toString() {
            return ("WithOfString[" + value) + "]";
        }
    }

    public static final class WithValueOfCharSeq {

        private final String value;

        private WithValueOfCharSeq(String value) {
            this.value = value;
        }

        public static WithValueOfCharSeq valueOf(CharSequence cs) {
            return new WithValueOfCharSeq(cs.toString());
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof WithValueOfCharSeq) && ((WithValueOfCharSeq) (o)).value.equals(this.value);
        }
    }

    public static final class WithParseString {

        private final String value;

        private WithParseString(String value) {
            this.value = value;
        }

        public static WithParseString parse(String s) {
            return new WithParseString(s);
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof WithParseString) && ((WithParseString) (o)).value.equals(this.value);
        }
    }

    public static final class WithStringConstructor {

        private final String value;

        public WithStringConstructor(String value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof WithStringConstructor) && ((WithStringConstructor) (o)).value.equals(this.value);
        }
    }

    public static final class WithCharSeqConstructor {

        private final String value;

        public WithCharSeqConstructor(CharSequence cs) {
            this.value = cs.toString();
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof WithCharSeqConstructor) && ((WithCharSeqConstructor) (o)).value.equals(this.value);
        }
    }

    public static final class WithOfCharSeq {

        private final String value;

        private WithOfCharSeq(String value) {
            this.value = value;
        }

        public static WithOfCharSeq of(CharSequence cs) {
            return new WithOfCharSeq(cs.toString());
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof WithOfCharSeq) && ((WithOfCharSeq) (o)).value.equals(this.value);
        }
    }

    public static final class WithValueOfString {

        private final String value;

        private WithValueOfString(String value) {
            this.value = value;
        }

        public static WithValueOfString valueOf(String s) {
            return new WithValueOfString(s);
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof WithValueOfString) && ((WithValueOfString) (o)).value.equals(this.value);
        }
    }

    public static final class WithParseCharSeq {

        private final String value;

        private WithParseCharSeq(String value) {
            this.value = value;
        }

        public static WithParseCharSeq parse(CharSequence cs) {
            return new WithParseCharSeq(cs.toString());
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof WithParseCharSeq) && ((WithParseCharSeq) (o)).value.equals(this.value);
        }
    }

    // class with a static method that is NOT static (instance method)
    public static final class NonStaticOfString {

        public NonStaticOfString of(String s) {
            return this;
        }
    }

    // static method with wrong return type
    public static final class OfStringWrongReturn {

        public static Object of(String s) {
            return new Object();
        }
    }

    // private static method – not visible via Class.getMethod
    public static final class PrivateOfString {

        private PrivateOfString() {
        }

        private static PrivateOfString of(String s) {
            return new PrivateOfString();
        }
    }

    // private constructor with String parameter
    public static final class PrivateStringConstructor {

        private final String value;

        private PrivateStringConstructor(String value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof PrivateStringConstructor) && ((PrivateStringConstructor) (o)).value.equals(this.value);
        }
    }

    // constructor with unsupported parameter type (Integer)
    public static final class ConstructorWithInteger {

        public ConstructorWithInteger(Integer i) {
        }
    }

    // class defining both of(String) and valueOf(String)
    public static final class OfAndValueOfString {

        private final String value;

        private OfAndValueOfString(String value) {
            this.value = value;
        }

        public static OfAndValueOfString of(String s) {
            return new OfAndValueOfString("of:" + s);
        }

        public static OfAndValueOfString valueOf(String s) {
            return new OfAndValueOfString("valueOf:" + s);
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof OfAndValueOfString) && ((OfAndValueOfString) (o)).value.equals(this.value);
        }
    }

    // class defining both of(String) and of(CharSequence)
    public static final class OfStringAndCharSeq {

        private final String value;

        private OfStringAndCharSeq(String value) {
            this.value = value;
        }

        public static OfStringAndCharSeq of(String s) {
            return new OfStringAndCharSeq("string:" + s);
        }

        public static OfStringAndCharSeq of(CharSequence cs) {
            return new OfStringAndCharSeq("charseq:" + cs);
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof OfStringAndCharSeq) && ((OfStringAndCharSeq) (o)).value.equals(this.value);
        }
    }

    // base class for covariant return test
    public static class Base {
    }

    public static final class SubclassWithBaseOfString extends Base {

        public static Base of(String s) {
            return new Base();
        }
    }

//     class NoConverter {
    }

//     class BadConverter {

        public static BadConverter of(String s) {
            throw new IllegalArgumentException("bad");
        }
    }

//     class BadConverter {

        public static BadConverter of(String s) {
            throw new IllegalArgumentException("bad");
        }
    }

    // No static methods, no suitable constructors, not an enum
//     @Test
//     void enumImplicitConverterShouldHyphenateAndBeCaseInsensitive() {
//         Converter<TestEnum> converter = Converters.getImplicitConverter(io.smallrye.config.TestEnum.class);
//         assertNotNull(converter, "Converter for enum should not be null");
//         // "ONE" in any case should map to ONE
//         assertEquals(TestEnum.ONE, converter.convert("ONE"));
//         assertEquals(TestEnum.ONE, converter.convert("one"));
//         assertEquals(TestEnum.ONE, converter.convert("  One  "));
//         // "two-value" (hyphenated) should map to TWO_VALUE
//         assertEquals(TestEnum.TWO_VALUE, converter.convert("two-value"));
//         assertEquals(TestEnum.TWO_VALUE, converter.convert("Two-Value"));
//         assertEquals(TestEnum.TWO_VALUE, converter.convert("  two-value  "));
//     }

//     @Test
//     void staticMethodOfStringShouldBeUsed() {
//         Converter<WithOfString> converter = Converters.getImplicitConverter(Converters_getImplicitConverter_Test.WithOfString.class);
//         assertNotNull(converter, "Converter for class with static of(String) should be found");
//         assertEquals(new WithOfString("hello"), converter.convert("hello"));
//     }

//     @Test
//     void staticMethodValueOfCharSequenceShouldBeUsed() {
//         Converter<WithValueOfCharSeq> converter = Converters.getImplicitConverter(Converters_getImplicitConverter_Test.WithValueOfCharSeq.class);
//         assertNotNull(converter, "Converter for class with static valueOf(CharSequence) should be found");
//         assertEquals(new WithValueOfCharSeq("world"), converter.convert("world"));
//     }

//     @Test
//     void staticMethodParseStringShouldBeUsed() {
//         Converter<WithParseString> converter = Converters.getImplicitConverter(Converters_getImplicitConverter_Test.WithParseString.class);
//         assertNotNull(converter, "Converter for class with static parse(String) should be found");
//         assertEquals(new WithParseString("parse-me"), converter.convert("parse-me"));
//     }

//     @Test
//     void constructorStringShouldBeUsedWhenNoStaticMethodExists() {
//         Converter<WithStringConstructor> converter = Converters.getImplicitConverter(Converters_getImplicitConverter_Test.WithStringConstructor.class);
//         assertNotNull(converter, "Converter for class with String constructor should be found");
//         assertEquals(new WithStringConstructor("ctor"), converter.convert("ctor"));
//     }

//     @Test
//     void constructorCharSequenceShouldBeUsedWhenStringConstructorIsAbsent() {
//         Converter<WithCharSeqConstructor> converter = Converters.getImplicitConverter(Converters_getImplicitConverter_Test.WithCharSeqConstructor.class);
//         assertNotNull(converter, "Converter for class with CharSequence constructor should be found");
//         assertEquals(new WithCharSeqConstructor("charseq"), converter.convert("charseq"));
//     }

//     @Test
//     void returnsNullWhenNoImplicitConverterIsAvailable() {
//         // No static methods, no suitable constructors, not an enum
//         class NoConverter {
//         }
//         Converter<NoConverter> converter = Converters.getImplicitConverter(NoConverter.class);
//         assertNull(converter, "Converter should be null when no implicit conversion path exists");
//     }

//     @Test
//     void converterShouldThrowWhenValueIsEmpty() {
//         // All implicit converters return null for empty strings – verify behaviour
//         Converter<TestEnum> enumConv = Converters.getImplicitConverter(io.smallrye.config.TestEnum.class);
//         assertNull(enumConv.convert(""), "Empty string should result in null for enum converter");
//         Converter<WithOfString> ofConv = Converters.getImplicitConverter(Converters_getImplicitConverter_Test.WithOfString.class);
//         assertNull(ofConv.convert(""), "Empty string should result in null for static method converter");
//         Converter<WithStringConstructor> ctorConv = Converters.getImplicitConverter(Converters_getImplicitConverter_Test.WithStringConstructor.class);
//         assertNull(ctorConv.convert(""), "Empty string should result in null for constructor converter");
//     }

//     @Test
//     void converterShouldPropagateSpecExceptionsWhenConversionFails() {
//         // Create a class whose static method throws a runtime exception
//         class BadConverter {
// 
//             public static BadConverter of(String s) {
//                 throw new IllegalArgumentException("bad");
//             }
//         }
//         Converter<BadConverter> conv = Converters.getImplicitConverter(BadConverter.class);
//         assertNotNull(conv, "Converter should be discovered even if the method throws");
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> conv.convert("anything"), "Conversion should propagate the underlying IllegalArgumentException");
//         assertEquals("bad", thrown.getMessage());
//     }

//     @Test
//     void enumConversionShouldReturnHyphenateEnumConverter() {
//         Converter<TestEnum> conv = Converters.getImplicitConverter(io.smallrye.config.TestEnum.class);
//         assertNotNull(conv, "Enum converter must not be null");
//         assertTrue(conv.getClass().getName().contains("HyphenateEnumConverter"), "Expected HyphenateEnumConverter, got: " + conv.getClass());
//     }

//     @Test
//     void staticMethodOfCharSequenceShouldBeUsed() {
//         Converter<WithOfCharSeq> conv = Converters.getImplicitConverter(Converters_getImplicitConverter_Test.WithOfCharSeq.class);
//         assertNotNull(conv);
//         assertTrue(conv.getClass().getName().contains("StaticMethodConverter"));
//         assertEquals(new WithOfCharSeq("world"), conv.convert("world"));
//     }

//     @Test
//     void staticMethodValueOfStringShouldBeUsed() {
//         Converter<WithValueOfString> conv = Converters.getImplicitConverter(Converters_getImplicitConverter_Test.WithValueOfString.class);
//         assertNotNull(conv);
//         assertTrue(conv.getClass().getName().contains("StaticMethodConverter"));
//         assertEquals(new WithValueOfString("val"), conv.convert("val"));
//     }

//     @Test
//     void staticMethodParseCharSequenceShouldBeUsed() {
//         Converter<WithParseCharSeq> conv = Converters.getImplicitConverter(Converters_getImplicitConverter_Test.WithParseCharSeq.class);
//         assertNotNull(conv);
//         assertTrue(conv.getClass().getName().contains("StaticMethodConverter"));
//         assertEquals(new WithParseCharSeq("parse-cs"), conv.convert("parse-cs"));
//     }

//     @Test
//     void staticMethodNonStaticShouldBeIgnored() {
//         Converter<NonStaticOfString> conv = Converters.getImplicitConverter(Converters_getImplicitConverter_Test.NonStaticOfString.class);
//         assertNull(conv, "Instance method should not be considered");
//     }

//     @Test
//     void staticMethodWithWrongReturnTypeShouldBeIgnored() {
//         Converter<OfStringWrongReturn> conv = Converters.getImplicitConverter(Converters_getImplicitConverter_Test.OfStringWrongReturn.class);
//         assertNull(conv, "Method returning wrong type must be ignored");
//     }

//     @Test
//     void privateStaticMethodShouldBeIgnored() {
//         Converter<PrivateOfString> conv = Converters.getImplicitConverter(Converters_getImplicitConverter_Test.PrivateOfString.class);
//         assertNull(conv, "Private static method should not be discovered");
//     }

//     @Test
//     void privateConstructorShouldBeAccessibleAndUsed() {
//         Converter<PrivateStringConstructor> conv = Converters.getImplicitConverter(Converters_getImplicitConverter_Test.PrivateStringConstructor.class);
//         assertNotNull(conv);
//         assertTrue(conv.getClass().getName().contains("ConstructorConverter"));
//         // conversion should succeed via the private constructor
//         PrivateStringConstructor expected = new PrivateStringConstructor("secret");
//         assertEquals(expected, conv.convert("secret"));
//     }

//     @Test
//     void constructorWithUnsupportedParameterTypeShouldBeIgnored() {
//         Converter<ConstructorWithInteger> conv = Converters.getImplicitConverter(Converters_getImplicitConverter_Test.ConstructorWithInteger.class);
//         assertNull(conv, "Constructor with Integer parameter must be ignored");
//     }

//     @Test
//     void preferenceOrderOfOverValueOf() {
//         Converter<OfAndValueOfString> conv = Converters.getImplicitConverter(Converters_getImplicitConverter_Test.OfAndValueOfString.class);
//         assertNotNull(conv);
//         assertTrue(conv.getClass().getName().contains("StaticMethodConverter"));
//         // ensure the converter uses the `of` method (prefix "of:")
//         assertEquals(new OfAndValueOfString("of:test"), conv.convert("test"));
//     }

//     @Test
//     void preferenceOrderOfStringOverOfCharSequence() {
//         Converter<OfStringAndCharSeq> conv = Converters.getImplicitConverter(Converters_getImplicitConverter_Test.OfStringAndCharSeq.class);
//         assertNotNull(conv);
//         assertTrue(conv.getClass().getName().contains("StaticMethodConverter"));
//         // should pick the String overload, resulting in prefix "string:"
//         assertEquals(new OfStringAndCharSeq("string:hello"), conv.convert("hello"));
//     }

//     @Test
//     void enumPrecedenceOverStaticMethods() {
//         Converter<EnumWithStaticOf> conv = Converters.getImplicitConverter(io.smallrye.config.EnumWithStaticOf.class);
//         assertNotNull(conv);
//         assertTrue(conv.getClass().getName().contains("HyphenateEnumConverter"));
//         // conversion should be enum based, not static method based
//         assertEquals(EnumWithStaticOf.ONE, conv.convert("ONE"));
//     }

//     @Test
//     void staticMethodReturningSuperclassShouldBeIgnored() {
//         Converter<SubclassWithBaseOfString> conv = Converters.getImplicitConverter(Converters_getImplicitConverter_Test.SubclassWithBaseOfString.class);
//         assertNull(conv, "Covariant return (Base) must be ignored");
//     }

//     @Test
//     void nullArgumentShouldThrowNPE() {
//         assertThrows(NullPointerException.class, () -> Converters.getImplicitConverter(null), "Calling with null should throw NullPointerException");
//     }

//     @Test
//     void converterShouldReturnNullForEmptyString() {
//         // Enum
//         Converter<TestEnum> enumConv = Converters.getImplicitConverter(io.smallrye.config.TestEnum.class);
//         assertNull(enumConv.convert(""));
//         // Static method based converter
//         Converter<WithOfString> staticConv = Converters.getImplicitConverter(Converters_getImplicitConverter_Test.WithOfString.class);
//         assertNull(staticConv.convert(""));
//         // Constructor based converter
//         Converter<WithStringConstructor> ctorConv = Converters.getImplicitConverter(Converters_getImplicitConverter_Test.WithStringConstructor.class);
//         assertNull(ctorConv.convert(""));
//     }

//     @Test
//     void converterShouldPropagateExceptionFromStaticMethod() {
//         class BadConverter {
// 
//             public static BadConverter of(String s) {
//                 throw new IllegalArgumentException("bad");
//             }
//         }
//         Converter<BadConverter> conv = Converters.getImplicitConverter(BadConverter.class);
//         assertNotNull(conv);
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> conv.convert("anything"));
//         assertEquals("bad", ex.getMessage());
//     }
}