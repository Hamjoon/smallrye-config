package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Comparator;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Converters_rangeValueConverter_2_Test {

    @Mock
    Converter<Integer> // will be injected by Mockito
    delegate;

    Comparator<Integer> comparator = Integer::compareTo;

    @Mock
    Converter<Integer> // used in a few tests where we need to verify interaction
    mockIntegerDelegate;

    Comparator<Integer> natural = Comparator.naturalOrder();

    // Simple POJO used only for the custom‑object test cases
    static final class Person {

        private final String name;

        private final int age;

        Person(String name, int age) {
            this.name = name;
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
            return age == p.age && name.equals(p.name);
        }

        @Override
        public int hashCode() {
            return name.hashCode() * 31 + age;
        }

        @Override
        public String toString() {
            return "Person{name='" + name + '\'' + ", age=" + age + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default behaviour for the mock delegate – behave like Integer.parseInt
        when(mockIntegerDelegate.convert(anyString())).thenAnswer(invocation -> Integer.valueOf(invocation.getArgument(0, String.class)));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions after each test
        reset(delegate);
    }

    /* --------------------------------------------------------------------- */
    private static <T> Converter<T> createRange(Comparator<? super T> comparator, Converter<? extends T> delegate, T min, boolean minInc, T max, boolean maxInc) {
        return Converters.rangeValueConverter(comparator, delegate, min, minInc, max, maxInc);
    }

    static Stream<Arguments> integerInclusiveRangeProvider() {
        return // lower inclusive bound
        // upper inclusive bound
        Stream.// upper inclusive bound
        of(// strictly inside
        Arguments.of(10, true, 20, true, "10", "10"), Arguments.of(10, true, 20, true, "20", "20"), Arguments.of(10, true, 20, true, "15", "15"));
    }

    static Stream<Arguments> integerExclusiveLowerProvider() {
        return // value equal to exclusive lower bound → reject
        // just above exclusive lower bound → accept
        Stream.// just above exclusive lower bound → accept
        of(Arguments.of(5, false, 15, true, "5", IllegalArgumentException.class), Arguments.of(5, false, 15, true, "6", 6));
    }

    static Stream<Arguments> integerExclusiveUpperProvider() {
        return // value equal to exclusive upper bound → reject
        // just below exclusive upper bound → accept
        Stream.// just below exclusive upper bound → accept
        of(Arguments.of(0, true, 100, false, "100", IllegalArgumentException.class), Arguments.of(0, true, 100, false, "99", 99));
    }

    static Stream<Arguments> integerOnlyMinimumProvider() {
        return // below the only minimum → reject
        // equal/greater than minimum → accept
        Stream.// equal/greater than minimum → accept
        of(Arguments.of(50, true, null, false, "40", IllegalArgumentException.class), Arguments.of(50, true, null, false, "75", 75));
    }

    static Stream<Arguments> integerOnlyMaximumProvider() {
        return // above the only maximum → reject
        // equal to inclusive maximum → accept
        Stream.// equal to inclusive maximum → accept
        of(Arguments.of(null, false, 30, true, "31", IllegalArgumentException.class), Arguments.of(null, false, 30, true, "30", 30));
    }

    static Stream<Arguments> integerBothExclusiveProvider() {
        return // strictly inside → accept
        // lower exclusive bound → reject
        Stream.// lower exclusive bound → reject
        of(// upper exclusive bound → reject
        Arguments.of(10, false, 20, false, "15", 15), Arguments.of(10, false, 20, false, "10", IllegalArgumentException.class), Arguments.of(10, false, 20, false, "20", IllegalArgumentException.class));
    }

    static Stream<Arguments> doubleRangeProvider() {
        return // inside inclusive‑lower / exclusive‑upper
        // exclusive upper bound must be rejected
        Stream.// exclusive upper bound must be rejected
        of(Arguments.of(1.5, true, 3.5, false, "2.0", 2.0), Arguments.of(1.5, true, 3.5, false, "3.5", IllegalArgumentException.class));
    }

    static Stream<Arguments> unrestrictedRangeProvider() {
        return Stream.of(Arguments.of(Converters.INTEGER_CONVERTER, "123", 123), Arguments.of(Converters.BOOLEAN_CONVERTER, "true", true));
    }

    @Test
    void withinRangeInclusive() {
        // min = 10 (inclusive), max = 20 (inclusive)
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(comparator, delegate, 10, true, 20, true);
        assertEquals(15, rangeConverter.convert("15"));
        // Verify that the delegate was called exactly once with the supplied value
        verify(delegate, times(1)).convert("15");
    }

    @Test
    void belowMinimumExclusive() {
        // min = 10 (exclusive), max = 20 (inclusive)
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(comparator, delegate, 10, false, 20, true);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("10"));
        assertNotNull(thrown.getMessage());
        verify(delegate, times(1)).convert("10");
    }

    @Test
    void aboveMaximumExclusive() {
        // min = 10 (inclusive), max = 20 (exclusive)
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(comparator, delegate, 10, true, 20, false);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("20"));
        assertNotNull(thrown.getMessage());
        verify(delegate, times(1)).convert("20");
    }

    @Test
    void outOfRangeBothSides() {
        // min = 5 (inclusive), max = 8 (inclusive)
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(comparator, delegate, 5, true, 8, true);
        // Below minimum
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("4"));
        // Above maximum
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("9"));
    }

    @Test
    void exactBoundsInclusive() {
        // min = 0 (inclusive), max = 0 (inclusive) – only zero is allowed
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(comparator, delegate, 0, true, 0, true);
        assertEquals(0, rangeConverter.convert("0"));
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("1"));
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("-1"));
    }

    @ParameterizedTest(name = "{index} ⇒ {5}")
    @MethodSource("integerInclusiveRangeProvider")
    void inclusiveRange(Integer min, boolean minInc, Integer max, boolean maxInc, String input, String expected) {
        Converter<Integer> range = createRange(natural, Converters.INTEGER_CONVERTER, min, minInc, max, maxInc);
        assertEquals(Integer.valueOf(expected), range.convert(input));
    }

    @ParameterizedTest(name = "{index} ⇒ {5}")
    @MethodSource("integerExclusiveLowerProvider")
    void exclusiveLowerBound(Integer min, boolean minInc, Integer max, boolean maxInc, String input, Object expected) {
        Converter<Integer> range = createRange(natural, Converters.INTEGER_CONVERTER, min, minInc, max, maxInc);
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> range.convert(input));
        } else {
            assertEquals(expected, range.convert(input));
        }
    }

    @ParameterizedTest(name = "{index} ⇒ {5}")
    @MethodSource("integerExclusiveUpperProvider")
    void exclusiveUpperBound(Integer min, boolean minInc, Integer max, boolean maxInc, String input, Object expected) {
        Converter<Integer> range = createRange(natural, Converters.INTEGER_CONVERTER, min, minInc, max, maxInc);
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> range.convert(input));
        } else {
            assertEquals(expected, range.convert(input));
        }
    }

    @ParameterizedTest(name = "{index} ⇒ {5}")
    @MethodSource("integerOnlyMinimumProvider")
    void onlyMinimumBound(Integer min, boolean minInc, Integer max, boolean maxInc, String input, Object expected) {
        Converter<Integer> range = createRange(natural, Converters.INTEGER_CONVERTER, min, minInc, max, maxInc);
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> range.convert(input));
        } else {
            assertEquals(expected, range.convert(input));
        }
    }

    @ParameterizedTest(name = "{index} ⇒ {5}")
    @MethodSource("integerOnlyMaximumProvider")
    void onlyMaximumBound(Integer min, boolean minInc, Integer max, boolean maxInc, String input, Object expected) {
        Converter<Integer> range = createRange(natural, Converters.INTEGER_CONVERTER, min, minInc, max, maxInc);
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> range.convert(input));
        } else {
            assertEquals(expected, range.convert(input));
        }
    }

    @ParameterizedTest(name = "{index} ⇒ {5}")
    @MethodSource("integerBothExclusiveProvider")
    void bothExclusiveBounds(Integer min, boolean minInc, Integer max, boolean maxInc, String input, Object expected) {
        Converter<Integer> range = createRange(natural, Converters.INTEGER_CONVERTER, min, minInc, max, maxInc);
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> range.convert(input));
        } else {
            assertEquals(expected, range.convert(input));
        }
    }

    @Test
    void invalidRangeConfiguration_minGreaterThanMax() {
        // min > max should cause the factory to throw immediately
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueConverter(natural, Converters.INTEGER_CONVERTER, 30, true, 20, true));
    }

    @Test
    void singlePointInclusiveRange() {
        Converter<Integer> range = createRange(natural, Converters.INTEGER_CONVERTER, 42, true, 42, true);
        assertEquals(42, range.convert("42"));
        assertThrows(IllegalArgumentException.class, () -> range.convert("43"));
    }

    @Test
    void singlePointExclusiveRange() {
        Converter<Integer> range = createRange(natural, Converters.INTEGER_CONVERTER, 7, false, 7, false);
        assertThrows(IllegalArgumentException.class, () -> range.convert("7"));
    }

//     @ParameterizedTest(name = "{index} ⇒ {5}")
//     @MethodSource("doubleRangeProvider")
//     void doubleRange(Double min, boolean minInc, Double max, boolean maxInc, String input, Object expected) {
//         Converter<Double> range = createRange(natural, Converters.DOUBLE_CONVERTER, min, minInc, max, maxInc);
//         if (expected instanceof Class) {
//             assertThrows((Class<? extends Throwable>) expected, () -> range.convert(input));
//         } else {
//             assertEquals(expected, range.convert(input));
//         }
//     }

//     @ParameterizedTest(name = "{index} ⇒ {5}")
//     @MethodSource("unrestrictedRangeProvider")
//     void unrestrictedRange(Converter<?> delegate, String input, Object expected) {
//         @SuppressWarnings("unchecked")
//         Converter<Object> range = (Converter<Object>) createRange(natural, (Converter<Object>) delegate, null, false, null, false);
//         assertEquals(expected, range.convert(input));
//     }

    @Test
    void reverseComparatorRejectsValueGreaterThanLogicalMaximum() {
        Comparator<Integer> reverse = Comparator.<Integer>reverseOrder();
        Converter<Integer> range = createRange(reverse, Converters.INTEGER_CONVERTER, 100, true, 10, true);
        // In reverse order 20 is *greater* than the logical maximum (10) → reject
        assertThrows(IllegalArgumentException.class, () -> range.convert("20"));
    }

    @Test
    void reverseComparatorAcceptsValueBetweenBounds() {
        Comparator<Integer> reverse = Comparator.<Integer>reverseOrder();
        Converter<Integer> range = createRange(reverse, Converters.INTEGER_CONVERTER, 100, true, 10, true);
        // 50 lies between 100 and 10 in reverse order → accept
        assertEquals(50, range.convert("50"));
    }

//     @Test
//     void delegateConversionFailureIsPropagated() {
//         Converter<String> failingDelegate = new Converter<>() {
// 
//             @Override
//             public String convert(String value) {
//                 throw new IllegalArgumentException("bad");
//             }
//         };
//         Converter<String> range = createRange(natural, failingDelegate, "a", true, "z", true);
//         assertThrows(IllegalArgumentException.class, () -> range.convert("anything"));
//     }

    @Test
    void comparatorRuntimeExceptionIsPropagated() {
        Comparator<Integer> exploding = new Comparator<>() {

            @Override
            public int compare(Integer a, Integer b) {
                throw new RuntimeException("compare failure");
            }
        };
        Converter<Integer> range = createRange(exploding, Converters.INTEGER_CONVERTER, 0, true, 10, true);
        // The delegate succeeds, but the comparator throws during the range check
        assertThrows(RuntimeException.class, () -> range.convert("5"));
    }

//     @Test
//     void delegateReturnsNullCausesNullPointerException() {
//         Converter<String> nullReturning = new Converter<>() {
// 
//             @Override
//             public String convert(String value) {
//                 // deliberately return null
//                 return null;
//             }
//         };
//         Converter<String> range = createRange(natural, nullReturning, null, false, null, false);
//         assertThrows(NullPointerException.class, () -> range.convert("any"));
//     }

    @Test
    void nullComparatorThrowsNPE() {
        assertThrows(NullPointerException.class, () -> Converters.rangeValueConverter(null, Converters.INTEGER_CONVERTER, 0, true, 10, true));
    }

    @Test
    void nullDelegateThrowsNPE() {
        assertThrows(NullPointerException.class, () -> Converters.rangeValueConverter(natural, null, 0, true, 10, true));
    }

    @Test
    void inclusiveFlagWithNullMinimumThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueConverter(natural, Converters.INTEGER_CONVERTER, null, true, 10, true));
    }

    @Test
    void inclusiveFlagWithNullMaximumThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueConverter(natural, Converters.INTEGER_CONVERTER, 0, true, null, true));
    }

    @Test
    void customObjectWithinRangeIsAccepted() {
        Comparator<Person> ageComparator = Comparator.comparingInt(Person::getAge);
        Converter<Person> delegate = new Converter<>() {

            @Override
            public Person convert(String v) {
                String[] parts = v.split(",");
                return new Person(parts[0], Integer.parseInt(parts[1]));
            }
        };
        Person min = new Person("Alice", 30);
        Person max = new Person("Bob", 50);
        Converter<Person> range = createRange(ageComparator, delegate, min, true, max, true);
        Person result = range.convert("Charlie,40");
        assertEquals(new Person("Charlie", 40), result);
    }

    @Test
    void customObjectOutsideRangeIsRejected() {
        Comparator<Person> ageComparator = Comparator.comparingInt(Person::getAge);
        Converter<Person> delegate = new Converter<>() {

            @Override
            public Person convert(String v) {
                String[] parts = v.split(",");
                return new Person(parts[0], Integer.parseInt(parts[1]));
            }
        };
        Person min = new Person("Alice", 30);
        Person max = new Person("Bob", 50);
        Converter<Person> range = createRange(ageComparator, delegate, min, true, max, true);
        assertThrows(IllegalArgumentException.class, () -> range.convert("Dave,55"));
    }

    @Test
    void withinRangeInclusive_usingMockDelegate() {
        // min = 10 (inclusive), max = 20 (inclusive)
        Converter<Integer> range = Converters.rangeValueConverter(natural, mockIntegerDelegate, 10, true, 20, true);
        assertEquals(15, range.convert("15"));
        verify(mockIntegerDelegate, times(1)).convert("15");
    }

    @Test
    void belowMinimumExclusive_usingMockDelegate() {
        // min = 10 (exclusive), max = 20 (inclusive)
        Converter<Integer> range = Converters.rangeValueConverter(natural, mockIntegerDelegate, 10, false, 20, true);
        assertThrows(IllegalArgumentException.class, () -> range.convert("10"));
        verify(mockIntegerDelegate, times(1)).convert("10");
    }

    @Test
    void aboveMaximumExclusive_usingMockDelegate() {
        // min = 10 (inclusive), max = 20 (exclusive)
        Converter<Integer> range = Converters.rangeValueConverter(natural, mockIntegerDelegate, 10, true, 20, false);
        assertThrows(IllegalArgumentException.class, () -> range.convert("20"));
        verify(mockIntegerDelegate, times(1)).convert("20");
    }

    @Test
    void outOfRangeBothSides_usingMockDelegate() {
        // min = 5 (inclusive), max = 8 (inclusive)
        Converter<Integer> range = Converters.rangeValueConverter(natural, mockIntegerDelegate, 5, true, 8, true);
        assertThrows(IllegalArgumentException.class, () -> range.convert("4"));
        assertThrows(IllegalArgumentException.class, () -> range.convert("9"));
        verify(mockIntegerDelegate, times(1)).convert("4");
        verify(mockIntegerDelegate, times(1)).convert("9");
    }

    @Test
    void exactBoundsInclusive_usingMockDelegate() {
        // min = 0 (inclusive), max = 0 (inclusive)
        Converter<Integer> range = Converters.rangeValueConverter(natural, mockIntegerDelegate, 0, true, 0, true);
        assertEquals(0, range.convert("0"));
        assertThrows(IllegalArgumentException.class, () -> range.convert("1"));
        assertThrows(IllegalArgumentException.class, () -> range.convert("-1"));
        verify(mockIntegerDelegate, times(1)).convert("0");
        verify(mockIntegerDelegate, times(1)).convert("1");
        verify(mockIntegerDelegate, times(1)).convert("-1");
    }
}