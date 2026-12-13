package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Comparator;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.NoSuchElementException;
import java.util.regex.Pattern;

@ExtendWith(MockitoExtension.class)
class Converters_maximumValueStringConverter_2_Test {

    @Mock
    Converter<Integer> mockIntDelegate;

    /**
     * A converter that upper‑cases the input string and parses it as a base‑36 integer.
     */
    private static final class CustomUpperCaseIntegerConverter implements Converter<Integer> {

        static final CustomUpperCaseIntegerConverter INSTANCE = new CustomUpperCaseIntegerConverter();

        private CustomUpperCaseIntegerConverter() {
        }

        @Override
        public Integer convert(String value) {
            if (value == null) {
                throw new IllegalArgumentException("null value");
            }
            // Upper‑case then parse using radix 36 (0‑9, a‑z)
            return Integer.parseInt(value.toUpperCase(), 36);
        }
    }

    /**
     * A converter that deliberately returns {@code null} for any input.
     */
    private static final class CustomNullReturningConverter implements Converter<Integer> {

        static final CustomNullReturningConverter INSTANCE = new CustomNullReturningConverter();

        private CustomNullReturningConverter() {
        }

        @Override
        public Integer convert(String value) {
            // Simulate a badly‑behaving converter that returns null
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock delegate to behave like a simple Integer parser
        Mockito.lenient().when(mockIntDelegate.convert(Mockito.anyString())).thenAnswer(invocation -> Integer.valueOf(invocation.getArgument(0)));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions after each test
        Mockito.reset(mockIntDelegate);
    }

    @Test
    void inclusiveMaximumAllowsMaximumValue() {
        // given
        Comparator<Integer> comparator = Comparator.naturalOrder();
        String maximum = "10";
        boolean inclusive = true;
        // when
        Converter<Integer> maxConverter = Converters.maximumValueStringConverter(comparator, Converters.INTEGER_CONVERTER, maximum, inclusive);
        // then
        assertEquals(5, maxConverter.convert("5"));
        assertEquals(10, maxConverter.convert("10"));
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("11"));
    }

    @Test
    void exclusiveMaximumRejectsMaximumValue() {
        // given
        Comparator<Integer> comparator = Comparator.naturalOrder();
        String maximum = "10";
        boolean inclusive = false;
        // when
        Converter<Integer> maxConverter = Converters.maximumValueStringConverter(comparator, Converters.INTEGER_CONVERTER, maximum, inclusive);
        // then
        assertEquals(9, maxConverter.convert("9"));
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("10"));
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("11"));
    }

    @Test
    void customComparatorIsRespected() {
        // given: reverse order comparator (largest value is actually the smallest number)
        Comparator<Integer> reverse = Comparator.reverseOrder();
        // with reverse order, values <=5 are considered "greater"
        String maximum = "5";
        boolean inclusive = true;
        Converter<Integer> maxConverter = Converters.maximumValueStringConverter(reverse, Converters.INTEGER_CONVERTER, maximum, inclusive);
        // then: 5 is allowed, 4 is allowed, 6 should be rejected because 6 < 5 in reverse order
        assertEquals(5, maxConverter.convert("5"));
        assertEquals(4, maxConverter.convert("4"));
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("6"));
    }

    @Test
    void delegateConverterIsInvokedExactlyOncePerConversion() {
        // given
        Comparator<Integer> comparator = Comparator.naturalOrder();
        String maximum = "20";
        boolean inclusive = true;
        // Use the mocked delegate instead of the built‑in one
        Converter<Integer> maxConverter = Converters.maximumValueStringConverter(comparator, mockIntDelegate, maximum, inclusive);
        // when
        Integer result = maxConverter.convert("15");
        // then
        assertEquals(15, result);
        // verify that the delegate's convert method was called once with the original string
        Mockito.verify(mockIntDelegate, Mockito.times(1)).convert("15");
    }

    @Test
    void delegateConversionFailurePropagates() {
        // The INTEGER_CONVERTER will throw when it cannot parse "abc"
        Comparator<Integer> comparator = Comparator.naturalOrder();
        String badMaximum = "abc";
        assertThrows(IllegalArgumentException.class, () -> Converters.maximumValueStringConverter(comparator, Converters.INTEGER_CONVERTER, badMaximum, true));
    }

    @Test
    void nullComparatorThrows() {
        String maximum = "5";
        assertThrows(NullPointerException.class, () -> Converters.maximumValueStringConverter(null, Converters.INTEGER_CONVERTER, maximum, true));
    }

    @Test
    void nullDelegateThrows() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        String maximum = "5";
        assertThrows(NullPointerException.class, () -> Converters.maximumValueStringConverter(comparator, null, maximum, true));
    }

    @Test
    void nullMaximumValueStringThrows() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        assertThrows(NullPointerException.class, () -> Converters.maximumValueStringConverter(comparator, Converters.INTEGER_CONVERTER, null, true));
    }

    @Test
    void customComparatorReverseOrderForIntegers() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        String maximum = "10";
        boolean inclusive = true;
        Converter<Integer> maxConverter = Converters.maximumValueStringConverter(reverse, Converters.INTEGER_CONVERTER, maximum, inclusive);
        assertEquals(11, maxConverter.convert("11"));
        assertEquals(10, maxConverter.convert("10"));
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("9"));
    }

    @Test
    void whitespaceInMaximumValueIsTrimmedByDelegate() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        String maximum = "  10  ";
        boolean inclusive = true;
        Converter<Integer> maxConverter = Converters.maximumValueStringConverter(comparator, Converters.INTEGER_CONVERTER, maximum, inclusive);
        assertEquals(9, maxConverter.convert("9"));
        assertEquals(10, maxConverter.convert("10"));
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("11"));
    }

    @Test
    void whitespaceAndTabsWithExclusiveBound() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        String maximum = "\t5\n";
        boolean inclusive = false;
        Converter<Integer> maxConverter = Converters.maximumValueStringConverter(comparator, Converters.INTEGER_CONVERTER, maximum, inclusive);
        assertEquals(4, maxConverter.convert("4"));
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("5"));
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("6"));
    }

    @Test
    void maximumAtIntegerMaxValueInclusive() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        String maximum = String.valueOf(Integer.MAX_VALUE);
        boolean inclusive = true;
        Converter<Integer> maxConverter = Converters.maximumValueStringConverter(comparator, Converters.INTEGER_CONVERTER, maximum, inclusive);
        assertEquals(Integer.MAX_VALUE, maxConverter.convert(String.valueOf(Integer.MAX_VALUE)));
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert(String.valueOf((long) Integer.MAX_VALUE + 1)));
    }

    @Test
    void exclusiveMaximumAtIntegerMinValueYieldsEmptyRange() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        String maximum = "-2147483648";
        boolean inclusive = false;
        Converter<Integer> maxConverter = Converters.maximumValueStringConverter(comparator, Converters.INTEGER_CONVERTER, maximum, inclusive);
        // No integer satisfies x < Integer.MIN_VALUE, therefore any conversion fails
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("-2147483648"));
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("-2147483649"));
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("0"));
    }

    @Test
    void stringMaximumInclusiveNaturalOrder() {
        Comparator<String> comparator = Comparator.naturalOrder();
        String maximum = "m";
        boolean inclusive = true;
        Converter<String> maxConverter = Converters.maximumValueStringConverter(comparator, Converters.STRING_CONVERTER, maximum, inclusive);
        assertEquals("a", maxConverter.convert("a"));
        assertEquals("m", maxConverter.convert("m"));
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("z"));
    }

    @Test
    void stringMaximumExclusiveReverseOrder() {
        Comparator<String> reverse = Comparator.reverseOrder();
        String maximum = "m";
        boolean inclusive = false;
        Converter<String> maxConverter = Converters.maximumValueStringConverter(reverse, Converters.STRING_CONVERTER, maximum, inclusive);
        assertEquals("n", maxConverter.convert("n"));
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("m"));
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("a"));
    }

    @Test
    void absoluteValueComparatorInclusive() {
        Comparator<Integer> absComparator = Comparator.comparingInt(Math::abs);
        String maximum = "5";
        boolean inclusive = true;
        Converter<Integer> maxConverter = Converters.maximumValueStringConverter(absComparator, Converters.INTEGER_CONVERTER, maximum, inclusive);
        assertEquals(-5, maxConverter.convert("-5"));
        assertEquals(5, maxConverter.convert("5"));
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("-6"));
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("6"));
    }

    @Test
    void customUpperCaseIntegerDelegate() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        // base‑36 = 10
        String maximum = "a";
        boolean inclusive = true;
        Converter<Integer> maxConverter = Converters.maximumValueStringConverter(comparator, CustomUpperCaseIntegerConverter.INSTANCE, maximum, inclusive);
        assertEquals(9, maxConverter.convert("9"));
        assertEquals(10, maxConverter.convert("a"));
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("b"));
    }

    @Test
    void exclusiveMaximumZeroAllowsOnlyNegatives() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        String maximum = "0";
        boolean inclusive = false;
        Converter<Integer> maxConverter = Converters.maximumValueStringConverter(comparator, Converters.INTEGER_CONVERTER, maximum, inclusive);
        assertEquals(-1, maxConverter.convert("-1"));
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("0"));
        assertThrows(IllegalArgumentException.class, () -> maxConverter.convert("1"));
    }

    @Test
    void delegateReturnsNullForMaximumValue() {
        Comparator<Integer> comparator = Comparator.naturalOrder();
        // CustomNullReturningConverter returns null for this
        String maximum = "";
        assertThrows(NullPointerException.class, () -> Converters.maximumValueStringConverter(comparator, CustomNullReturningConverter.INSTANCE, maximum, true));
    }

    @Test
    void comparatorThrowsExceptionDuringComparison() {
        Comparator<Integer> explodingComparator = new Comparator<Integer>() {

            @Override
            public int compare(Integer o1, Integer o2) {
                throw new IllegalStateException("Comparator failure");
            }
        };
        String maximum = "10";
        boolean inclusive = true;
        Converter<Integer> maxConverter = Converters.maximumValueStringConverter(explodingComparator, Converters.INTEGER_CONVERTER, maximum, inclusive);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> maxConverter.convert("5"));
        assertEquals("Comparator failure", ex.getMessage());
    }
}
