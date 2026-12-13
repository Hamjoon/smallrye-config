import java.util.Comparator;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converters_minimumValueStringConverter_2_Test {

    class Person {

        private final int age;

        Person(int age) {
            this.age = age;
        }

        int getAge() {
            return age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
            Person p = (Person) o;
            return age == p.age;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(age);
        }

        @Override
        public String toString() {
            return "Person{age=" + age + '}';
        }
    }

//     class Person {

        private final int age;

        Person(int age) {
            this.age = age;
        }

        int getAge() {
            return age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
            Person p = (Person) o;
            return age == p.age;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(age);
        }

        @Override
        public String toString() {
            return "Person{age=" + age + '}';
        }
    }

    /**
     * Verify that an inclusive minimum works: the minimum value itself is accepted,
     * values greater than the minimum are accepted, and values lower than the minimum
     * cause an exception.
     */
//     @Test
//     void inclusiveIntegerMinimum() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         // converts String -> Integer
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         String minimum = "10";
//         boolean inclusive = true;
//         Converter<Integer> conv = Converters.minimumValueStringConverter(comparator, delegate, minimum, inclusive);
//         assertNotNull(conv, "Converter should not be null");
//         // exact minimum – should succeed
//         assertEquals(10, conv.convert("10"));
//         // greater than minimum – should succeed
//         assertEquals(15, conv.convert("15"));
//         // lower than minimum – should throw an exception (any RuntimeException is acceptable)
//         assertThrows(RuntimeException.class, () -> conv.convert("9"));
//     }

    /**
     * Verify that an exclusive minimum works: the minimum value itself is rejected,
     * values greater than the minimum are accepted, and values lower than the minimum
     * cause an exception.
     */
//     @Test
//     void exclusiveIntegerMinimum() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         String minimum = "10";
//         boolean inclusive = false;
//         Converter<Integer> conv = Converters.minimumValueStringConverter(comparator, delegate, minimum, inclusive);
//         assertNotNull(conv, "Converter should not be null");
//         // exact minimum – should be rejected
//         assertThrows(RuntimeException.class, () -> conv.convert("10"));
//         // greater than minimum – should succeed
//         assertEquals(11, conv.convert("11"));
//         // lower than minimum – should be rejected
//         assertThrows(RuntimeException.class, () -> conv.convert("9"));
//     }

    /**
     * Use a non‑numeric type (String) with a custom comparator to ensure the method works
     * for arbitrary types. The comparator is the natural ordering of strings.
     */
//     @Test
//     void inclusiveStringMinimumWithCustomComparator() {
//         Comparator<String> comparator = Comparator.naturalOrder();
//         // identity conversion (trimmed)
//         Converter<String> delegate = Converters.STRING_CONVERTER;
//         String minimum = "abc";
//         boolean inclusive = true;
//         Converter<String> conv = Converters.minimumValueStringConverter(comparator, delegate, minimum, inclusive);
//         assertNotNull(conv, "Converter should not be null");
//         // exact minimum – should succeed
//         assertEquals("abc", conv.convert("abc"));
//         // greater than minimum – should succeed
//         assertEquals("abd", conv.convert("abd"));
//         // lower than minimum – should be rejected
//         assertThrows(RuntimeException.class, () -> conv.convert("ab"));
//     }

    /**
     * Verify that a null delegate or comparator results in a NullPointerException,
     * as the implementation forwards the arguments to {@code minimumValueConverter}.
     */
//     @Test
//     void nullArguments() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         String minimum = "5";
//         // null comparator
//         assertThrows(NullPointerException.class, () -> Converters.minimumValueStringConverter(null, delegate, minimum, true));
//         // null delegate
//         assertThrows(NullPointerException.class, () -> Converters.minimumValueStringConverter(comparator, null, minimum, true));
//         // null minimum value string – delegate conversion will throw NPE
//         assertThrows(NullPointerException.class, () -> Converters.minimumValueStringConverter(comparator, delegate, null, true));
//     }

    /**
     * Reverse order comparator with an inclusive bound.
     * With a reverse comparator, “minimum” means “no greater than” the supplied value.
     */
//     @Test
//     void reverseComparatorInclusiveMinimum() {
//         Comparator<Integer> reverse = Comparator.reverseOrder();
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         String minimum = "20";
//         boolean inclusive = true;
//         Converter<Integer> conv = Converters.minimumValueStringConverter(reverse, delegate, minimum, inclusive);
//         assertNotNull(conv);
//         // value lower than the bound (19) is accepted because reverse order treats it as “greater”
//         assertEquals(19, conv.convert("19"));
//         // value equal to bound (20) is accepted because inclusive = true
//         assertEquals(20, conv.convert("20"));
//         // value higher than bound (21) should be rejected
//         assertThrows(RuntimeException.class, () -> conv.convert("21"));
//     }

    /**
     * Boolean converter with an inclusive lower bound of {@code false}.
     * Both {@code false} and {@code true} should be accepted.
     */
//     @Test
//     void booleanInclusiveMinimum() {
//         Comparator<Boolean> comparator = Comparator.naturalOrder();
//         Converter<Boolean> delegate = Converters.BOOLEAN_CONVERTER;
//         String minimum = "false";
//         boolean inclusive = true;
//         Converter<Boolean> conv = Converters.minimumValueStringConverter(comparator, delegate, minimum, inclusive);
//         assertNotNull(conv);
//         assertEquals(Boolean.FALSE, conv.convert("false"));
//         assertEquals(Boolean.TRUE, conv.convert("true"));
//         // any non‑boolean value should be rejected by the delegate itself
//         assertThrows(RuntimeException.class, () -> conv.convert("maybe"));
//     }

    /**
     * Empty string as the minimum value when using the built‑in STRING_CONVERTER.
     * All non‑null strings are >= the empty string, so conversion should succeed for any input.
     */
//     @Test
//     void emptyStringMinimumWithStringConverter() {
//         Comparator<String> comparator = Comparator.naturalOrder();
//         Converter<String> delegate = Converters.STRING_CONVERTER;
//         String minimum = "";
//         boolean inclusive = true;
//         Converter<String> conv = Converters.minimumValueStringConverter(comparator, delegate, minimum, inclusive);
//         assertNotNull(conv);
//         assertEquals("", conv.convert(""));
//         assertEquals("any", conv.convert("any"));
//         assertEquals(" ", conv.convert(" "));
//         // delegate does not accept null, so we expect a NPE from the delegate
//         assertThrows(NullPointerException.class, () -> conv.convert(null));
//     }

    /**
     * Delegate conversion failure – the supplied minimum string cannot be parsed as an integer.
     * The exception from the delegate must propagate out of {@code minimumValueStringConverter}.
     */
//     @Test
//     void delegateConversionFailure() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         String badMinimum = "notANumber";
//         // The delegate throws an IllegalArgumentException (wrapped by ConfigMessages)
//         assertThrows(RuntimeException.class, () -> Converters.minimumValueStringConverter(comparator, delegate, badMinimum, true));
//     }

    /**
     * Custom comparator that throws a RuntimeException during comparison.
     * The exception should propagate when the generated converter evaluates a value.
     */
//     @Test
//     void comparatorThrowsDuringComparison() {
//         @SuppressWarnings("unchecked")
//         Comparator<Integer> throwingComparator = Mockito.mock(Comparator.class);
//         Mockito.doThrow(new RuntimeException("Comparator failure")).when(throwingComparator).compare(Mockito.anyInt(), Mockito.anyInt());
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         String minimum = "5";
//         Converter<Integer> conv = Converters.minimumValueStringConverter(throwingComparator, delegate, minimum, true);
//         assertNotNull(conv);
//         // The conversion of the value itself succeeds, but the comparison throws
//         assertThrows(RuntimeException.class, () -> conv.convert("6"));
//     }

    /**
     * Delegate that returns {@code null} as the converted minimum value.
     * The subsequent {@code minimumValueConverter} should reject a null bound.
     */
//     @Test
//     void delegateReturnsNullMinimumValue() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         // Converter that returns null for any input
//         Converter<Integer> nullReturningConverter = new Converter<Integer>() {
// 
//             @Override
//             public Integer convert(String value) {
//                 return null;
//             }
//         };
//         // The method should throw an NPE or IllegalArgumentException because the bound is null
//         assertThrows(RuntimeException.class, () -> Converters.minimumValueStringConverter(comparator, nullReturningConverter, "any", true));
//     }

    /**
     * Delegate that throws a custom unchecked exception during conversion of the minimum value.
     * The exception must propagate unchanged.
     */
//     @Test
//     void delegateThrowsUncheckedException() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> unsafeConverter = new Converter<Integer>() {
// 
//             @Override
//             public Integer convert(String value) {
//                 throw new RuntimeException("Delegate failure");
//             }
//         };
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> Converters.minimumValueStringConverter(comparator, unsafeConverter, "value", false));
//         assertEquals("Delegate failure", ex.getMessage());
//     }

    /**
     * Custom object type {@code Person} with a comparator based on age.
     * Demonstrates that the method works for user‑defined types.
     */
//     @Test
//     void customObjectMinimumWithComparator() {
//         // Simple POJO used only in this test
//         class Person {
// 
//             private final int age;
// 
//             Person(int age) {
//                 this.age = age;
//             }
// 
//             int getAge() {
//                 return age;
//             }
// 
//             @Override
//             public boolean equals(Object o) {
//                 if (this == o)
//                     return true;
//                 if (!(o instanceof Person))
//                     return false;
//                 Person p = (Person) o;
//                 return age == p.age;
//             }
// 
//             @Override
//             public int hashCode() {
//                 return Integer.hashCode(age);
//             }
// 
//             @Override
//             public String toString() {
//                 return "Person{age=" + age + '}';
//             }
//         }
//         Converter<Person> personConverter = new Converter<Person>() {
// 
//             @Override
//             public Person convert(String value) {
//                 return new Person(Integer.parseInt(value));
//             }
//         };
//         Comparator<Person> ageComparator = Comparator.comparingInt(Person::getAge);
//         String minimum = "30";
//         Converter<Person> conv = Converters.minimumValueStringConverter(ageComparator, personConverter, minimum, true);
//         assertNotNull(conv);
//         // Exactly the minimum age – accepted (inclusive)
//         assertEquals(new Person(30), conv.convert("30"));
//         // Greater age – accepted
//         assertEquals(new Person(45), conv.convert("45"));
//         // Lower age – rejected
//         assertThrows(RuntimeException.class, () -> conv.convert("29"));
//     }

    /**
     * Empty string as the minimum value when using {@code INTEGER_CONVERTER}.
     * Parsing an empty string to an integer fails; the exception should propagate.
     */
//     @Test
//     void emptyStringMinimumWithIntegerConverter() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         // empty
//         String minimum = "";
//         // Expect the delegate to throw an exception while converting the minimum value
//         assertThrows(RuntimeException.class, () -> Converters.minimumValueStringConverter(comparator, delegate, minimum, true));
//     }
}