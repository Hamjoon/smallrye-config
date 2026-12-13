import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.BitSet;
import java.util.Comparator;
import java.util.Currency;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Converters_maximumValueStringConverter_2_Test {

    class MyObj {

        private final int id;

        MyObj(int id) {
            this.id = id;
        }

        int getId() {
            return id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof MyObj) && (((MyObj) o).id == this.id);
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }

        @Override
        public String toString() {
            return "MyObj{id=" + id + '}';
        }
    }

    // Simple POJO used by a few tests
//     class MyObj {

        private final int id;

        MyObj(int id) {
            this.id = id;
        }

        int getId() {
            return id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof MyObj) && (((MyObj) o).id == this.id);
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }

        @Override
        public String toString() {
            return "MyObj{id=" + id + '}';
        }
    }

//     class MyObj {

        private final int id;

        MyObj(int id) {
            this.id = id;
        }

        int getId() {
            return id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof MyObj) && (((MyObj) o).id == this.id);
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }

        @Override
        public String toString() {
            return "MyObj{id=" + id + '}';
        }
    }

    /**
     * Verify that the converter created from a real {@link Integer} delegate enforces the maximum value
     * when {@code inclusive} is {@code true}.
     */
//     @Test
//     void maximumValueStringConverter_inclusiveTrue_usesDelegateAndValidates() {
//         // Use the built‑in integer converter as the delegate
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         // Comparator for integers (natural order)
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         // Build a converter that limits values to 10 inclusive
//         Converter<Integer> limited = Converters.maximumValueStringConverter(comparator, delegate, "10", true);
//         // Values below the limit are accepted
//         assertEquals(5, limited.convert("5"));
//         // The limit itself is accepted because inclusive = true
//         assertEquals(10, limited.convert("10"));
//         // Values above the limit must cause an exception (the exact type is implementation‑specific,
//         // but it should be a RuntimeException)
//         assertThrows(RuntimeException.class, () -> limited.convert("11"));
//     }

    /**
     * Verify that the converter created from a real {@link Integer} delegate enforces the maximum value
     * when {@code inclusive} is {@code false}.
     */
//     @Test
//     void maximumValueStringConverter_inclusiveFalse_excludesLimit() {
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         // Limit is 10, but exclusive
//         Converter<Integer> limited = Converters.maximumValueStringConverter(comparator, delegate, "10", false);
//         // Values below the limit are accepted
//         assertEquals(9, limited.convert("9"));
//         // The limit itself must now be rejected
//         assertThrows(RuntimeException.class, () -> limited.convert("10"));
//     }

    /**
     * Verify that the method delegates the conversion of the maximum value to the supplied {@link Converter}
     * and that the resulting converter also delegates conversion of the actual values.
     */
//     @Test
//     void maximumValueStringConverter_usesMockDelegate(@Mock Converter<Integer> mockDelegate) {
//         // Arrange: the mock delegate will return the integer represented by the string
//         when(mockDelegate.convert("10")).thenReturn(10);
//         when(mockDelegate.convert("5")).thenReturn(5);
//         when(mockDelegate.convert("11")).thenReturn(11);
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         // Act: create the limited converter
//         Converter<Integer> limited = Converters.maximumValueStringConverter(comparator, mockDelegate, "10", true);
//         // The maximum value conversion should have happened once during creation
//         verify(mockDelegate, times(1)).convert("10");
//         // Convert a value below the maximum – delegate should be called
//         assertEquals(5, limited.convert("5"));
//         verify(mockDelegate, times(1)).convert("5");
//         // Convert a value equal to the maximum – delegate should be called
//         assertEquals(10, limited.convert("10"));
//         // once during creation, once now
//         verify(mockDelegate, times(2)).convert("10");
//         // Convert a value above the maximum – delegate should be called and then an exception thrown
//         assertThrows(RuntimeException.class, () -> limited.convert("11"));
//         verify(mockDelegate, times(1)).convert("11");
//     }

//     @Test
//     void maximumValueStringConverter_delegateConversionFailure_malformedMaximum() {
//         // Integer delegate cannot parse "notANumber"
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> Converters.maximumValueStringConverter(comparator, delegate, "notANumber", true));
//         assertTrue(thrown.getMessage().contains("notANumber"));
//     }

//     @Test
//     void maximumValueStringConverter_nullComparator_throwsNPE() {
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         assertThrows(NullPointerException.class, () -> Converters.maximumValueStringConverter(null, delegate, "5", true));
//     }

//     @Test
//     void maximumValueStringConverter_nullDelegate_throwsNPE() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         assertThrows(NullPointerException.class, () -> Converters.maximumValueStringConverter(comparator, null, "5", true));
//     }

//     @Test
//     void maximumValueStringConverter_nullMaximumValue_throwsNPE() {
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         assertThrows(NullPointerException.class, () -> Converters.maximumValueStringConverter(comparator, delegate, null, true));
//     }

//     @Test
//     void maximumValueStringConverter_doubleInclusive() {
//         Converter<Double> delegate = Converters.DOUBLE_CONVERTER;
//         Comparator<Double> comparator = Comparator.naturalOrder();
//         Converter<Double> limited = Converters.maximumValueStringConverter(comparator, delegate, "3.14", true);
//         assertEquals(2.718, limited.convert("2.718"));
//         assertEquals(3.14, limited.convert("3.14"));
//         assertThrows(RuntimeException.class, () -> limited.convert("3.1415"));
//     }

//     @Test
//     void maximumValueStringConverter_doubleExclusive() {
//         Converter<Double> delegate = Converters.DOUBLE_CONVERTER;
//         Comparator<Double> comparator = Comparator.naturalOrder();
//         Converter<Double> limited = Converters.maximumValueStringConverter(comparator, delegate, "3.14", false);
//         assertEquals(2.9, limited.convert("2.9"));
//         assertThrows(RuntimeException.class, () -> limited.convert("3.14"));
//         assertThrows(RuntimeException.class, () -> limited.convert("3.2"));
//     }

//     @Test
//     void maximumValueStringConverter_reverseComparator() {
//         // descending order
//         Comparator<Integer> reverse = (a, b) -> b.compareTo(a);
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         Converter<Integer> limited = Converters.maximumValueStringConverter(reverse, delegate, "20", true);
//         // In reverse order 25 is considered “≤ 20”
//         assertEquals(25, limited.convert("25"));
//         assertEquals(20, limited.convert("20"));
//         // 15 is greater than 20 in reverse order, should be rejected
//         assertThrows(RuntimeException.class, () -> limited.convert("15"));
//     }

//     @Test
//     void maximumValueStringConverter_caseInsensitiveStringComparator() {
//         Comparator<String> ci = (a, b) -> a.compareToIgnoreCase(b);
//         Converter<String> delegate = Converters.STRING_CONVERTER;
//         Converter<String> limited = Converters.maximumValueStringConverter(ci, delegate, "mId", true);
//         assertEquals("apple", limited.convert("apple"));
//         assertEquals("MID", limited.convert("MID"));
//         assertThrows(RuntimeException.class, () -> limited.convert("zoo"));
//     }

//     @Test
//     void maximumValueStringConverter_integerMaxValueInclusive() {
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         Converter<Integer> limited = Converters.maximumValueStringConverter(comparator, delegate, String.valueOf(Integer.MAX_VALUE), true);
//         assertEquals(0, limited.convert("0"));
//         assertEquals(Integer.MAX_VALUE, limited.convert(String.valueOf(Integer.MAX_VALUE)));
//         // overflow string – parsing fails inside the delegate
//         assertThrows(RuntimeException.class, () -> limited.convert("2147483648"));
//     }

//     @Test
//     void maximumValueStringConverter_whitespaceInMaximumValue_causesDelegateFailure() {
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         // The built‑in INTEGER_CONVERTER does not trim, so this should fail
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> Converters.maximumValueStringConverter(comparator, delegate, "  42  ", true));
//         assertTrue(thrown.getMessage().contains("  42  "));
//     }

//     @Test
//     void maximumValueStringConverter_booleanInvalidMaximum() {
//         Converter<Boolean> delegate = Converters.BOOLEAN_CONVERTER;
//         Comparator<Boolean> comparator = Comparator.naturalOrder();
//         // "maybe" is not a recognised boolean value
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> Converters.maximumValueStringConverter(comparator, delegate, "maybe", true));
//         assertTrue(thrown.getMessage().toLowerCase().contains("maybe"));
//     }

//     @Test
//     void maximumValueStringConverter_characterInvalidLength() {
//         Converter<Character> delegate = Converters.CHARACTER_CONVERTER;
//         Comparator<Character> comparator = Comparator.naturalOrder();
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> Converters.maximumValueStringConverter(comparator, delegate, "ab", true));
//         assertTrue(thrown.getMessage().contains("ab"));
//     }

//     @Test
//     void maximumValueStringConverter_uuidMalformed() {
//         Converter<UUID> delegate = Converters.UUID_CONVERTER;
//         Comparator<UUID> comparator = Comparator.naturalOrder();
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> Converters.maximumValueStringConverter(comparator, delegate, "not-a-uuid", true));
//         assertTrue(thrown.getMessage().toLowerCase().contains("not-a-uuid"));
//     }

//     @Test
//     void maximumValueStringConverter_patternSyntaxError() {
//         Converter<Pattern> delegate = Converters.PATTERN_CONVERTER;
//         Comparator<Pattern> comparator = Comparator.naturalOrder();
//         // The Pattern converter will throw PatternSyntaxException wrapped in IllegalArgumentException
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> Converters.maximumValueStringConverter(comparator, delegate, "[unclosed", true));
//         assertTrue(thrown.getCause() instanceof PatternSyntaxException);
//     }

//     @Test
//     void maximumValueStringConverter_currencyUnknownCode() {
//         Converter<Currency> delegate = Converters.CURRENCY_CONVERTER;
//         Comparator<Currency> comparator = Comparator.naturalOrder();
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> Converters.maximumValueStringConverter(comparator, delegate, "XYZ", true));
//         assertTrue(thrown.getMessage().contains("XYZ"));
//     }

//     @Test
//     void maximumValueStringConverter_bitSetInvalidHex() {
//         Converter<BitSet> delegate = Converters.BITSET_CONVERTER;
//         Comparator<BitSet> comparator = Comparator.naturalOrder();
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> Converters.maximumValueStringConverter(comparator, delegate, "GHIJ", true));
//         assertTrue(thrown.getMessage().contains("GHIJ"));
//     }

//     @Test
//     void maximumValueStringConverter_emptyStringForLong() {
//         Converter<Long> delegate = Converters.LONG_CONVERTER;
//         Comparator<Long> comparator = Comparator.naturalOrder();
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> Converters.maximumValueStringConverter(comparator, delegate, "", true));
//         assertTrue(thrown.getMessage().contains("\"\""));
//     }

//     @Test
//     void maximumValueStringConverter_customDelegateReturnsNull() {
//         // Custom delegate that always returns null
//         @SuppressWarnings("unchecked")
//         Converter<Integer> nullReturningDelegate = new Converter<Integer>() {
// 
//             @Override
//             public Integer convert(String s) {
//                 return null;
//             }
//         };
//         Comparator<Integer> comparator = Comparator.naturalOrder();
//         // The wrapper should reject a null maximum value
//         NullPointerException thrown = assertThrows(NullPointerException.class, () -> Converters.maximumValueStringConverter(comparator, nullReturningDelegate, "123", true));
//         assertNotNull(thrown);
//     }

//     @Test
//     void maximumValueStringConverter_comparatorThrowsException() {
//         Comparator<Integer> exploding = (a, b) -> {
//             throw new RuntimeException("comparison failure");
//         };
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         Converter<Integer> limited = Converters.maximumValueStringConverter(exploding, delegate, "10", true);
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> limited.convert("5"));
//         assertEquals("comparison failure", thrown.getMessage());
//     }

//     @Test
//     void maximumValueStringConverter_customObjectWithComparator() {
//         // Simple POJO used for the test
//         class MyObj {
// 
//             private final int id;
// 
//             MyObj(int id) {
//                 this.id = id;
//             }
// 
//             int getId() {
//                 return id;
//             }
// 
//             @Override
//             public boolean equals(Object o) {
//                 return (o instanceof MyObj) && (((MyObj) o).id == this.id);
//             }
// 
//             @Override
//             public int hashCode() {
//                 return Integer.hashCode(id);
//             }
// 
//             @Override
//             public String toString() {
//                 return "MyObj{id=" + id + '}';
//             }
//         }
//         // Converter that parses an integer id and creates a MyObj
//         @SuppressWarnings("unchecked")
//         Converter<MyObj> myObjConverter = new Converter<MyObj>() {
// 
//             @Override
//             public MyObj convert(String s) {
//                 return new MyObj(Integer.parseInt(s));
//             }
//         };
//         // Comparator based on the id field
//         Comparator<MyObj> byId = (a, b) -> Integer.compare(a.getId(), b.getId());
//         // Maximum id = 100, exclusive
//         Converter<MyObj> limited = Converters.maximumValueStringConverter(byId, myObjConverter, "100", false);
//         MyObj below = limited.convert("99");
//         assertEquals(new MyObj(99), below);
//         assertThrows(RuntimeException.class, () -> limited.convert("100"));
//         assertThrows(RuntimeException.class, () -> limited.convert("101"));
//     }
}