import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.TreeMap;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Converters_newMapConverter_Test {

    class MyMap extends HashMap<Integer, String> {
    }

//     class MyMap extends HashMap<Integer, String> {
    }

    /**
     * Verify that a normal, well‑formed map string is converted into a {@link Map}
     * with the expected key/value pairs.
     */
//     @Test
//     void shouldConvertValidMapString() {
//         // given
//         Converter<Integer> keyConv = Converters.INTEGER_CONVERTER;
//         Converter<String> valueConv = Converters.STRING_CONVERTER;
//         IntFunction<Map<Integer, String>> mapFactory = HashMap::new;
//         Converter<Map<Integer, String>> mapConverter = Converters.newMapConverter(keyConv, valueConv, mapFactory);
//         String source = "1=one,2=two,3=three";
//         // when
//         Map<Integer, String> result = mapConverter.convert(source);
//         // then
//         assertNotNull(result, "Resulting map must not be null");
//         assertEquals(3, result.size(), "Map should contain three entries");
//         assertEquals("one", result.get(1));
//         assertEquals("two", result.get(2));
//         assertEquals("three", result.get(3));
//     }

    /**
     * An empty string does not represent a map and the converter is expected to
     * behave like the other built‑in converters – it throws {@link NoSuchElementException}.
     */
//     @Test
//     void shouldThrowWhenInputIsEmpty() {
//         // given
//         Converter<Integer> keyConv = Converters.INTEGER_CONVERTER;
//         Converter<String> valueConv = Converters.STRING_CONVERTER;
//         IntFunction<Map<Integer, String>> mapFactory = HashMap::new;
//         Converter<Map<Integer, String>> mapConverter = Converters.newMapConverter(keyConv, valueConv, mapFactory);
//         // when / then
//         assertThrows(NoSuchElementException.class, () -> mapConverter.convert(""));
//     }

    /**
     * Passing {@code null} to the converter must result in a {@link NullPointerException},
     * mirroring the behaviour of the other built‑in converters.
     */
//     @Test
//     void shouldThrowWhenInputIsNull() {
//         // given
//         Converter<Integer> keyConv = Converters.INTEGER_CONVERTER;
//         Converter<String> valueConv = Converters.STRING_CONVERTER;
//         IntFunction<Map<Integer, String>> mapFactory = HashMap::new;
//         Converter<Map<Integer, String>> mapConverter = Converters.newMapConverter(keyConv, valueConv, mapFactory);
//         // when / then
//         assertThrows(NullPointerException.class, () -> mapConverter.convert(null));
//     }

    /**
     * Verify that the supplied {@code mapFactory} is actually used – the returned
     * map should be an instance of the concrete class created by the factory.
     */
//     @Test
//     void shouldUseProvidedMapFactory() {
//         // given
//         Converter<Integer> keyConv = Converters.INTEGER_CONVERTER;
//         Converter<String> valueConv = Converters.STRING_CONVERTER;
//         // a custom map implementation for testing purposes
//         class MyMap extends HashMap<Integer, String> {
//         }
//         IntFunction<Map<Integer, String>> mapFactory = size -> new MyMap();
//         Converter<Map<Integer, String>> mapConverter = Converters.newMapConverter(keyConv, valueConv, mapFactory);
//         String source = "10=ten";
//         // when
//         Map<Integer, String> result = mapConverter.convert(source);
//         // then
//         assertTrue(result instanceof MyMap, "Resulting map should be created by the supplied factory");
//         assertEquals("ten", result.get(10));
//     }

    /* -------------------------------------------------
    Normal conversion – simple map
    -------------------------------------------------
     */
//     @Test
//     void shouldConvertStringKeyToIntegerValue() {
//         // given
//         Converter<String> keyConv = Converters.STRING_CONVERTER;
//         Converter<Integer> valueConv = Converters.INTEGER_CONVERTER;
//         IntFunction<Map<String, Integer>> mapFactory = HashMap::new;
//         Converter<Map<String, Integer>> mapConverter = Converters.newMapConverter(keyConv, valueConv, mapFactory);
//         String source = "alpha=10,beta=20,gamma=30";
//         // when
//         Map<String, Integer> result = mapConverter.convert(source);
//         // then
//         assertNotNull(result);
//         assertEquals(3, result.size());
//         assertEquals(10, result.get("alpha"));
//         assertEquals(20, result.get("beta"));
//         assertEquals(30, result.get("gamma"));
//     }

    /* -------------------------------------------------
    Normal conversion – custom map implementation (TreeMap)
    -------------------------------------------------
     */
//     @Test
//     void shouldRespectTreeMapOrdering() {
//         // given
//         Converter<String> keyConv = Converters.STRING_CONVERTER;
//         Converter<Boolean> valueConv = Converters.BOOLEAN_CONVERTER;
//         // ordered map
//         IntFunction<Map<String, Boolean>> mapFactory = size -> new TreeMap<>();
//         Converter<Map<String, Boolean>> mapConverter = Converters.newMapConverter(keyConv, valueConv, mapFactory);
//         String source = "z=true,a=FALSE";
//         // when
//         Map<String, Boolean> result = mapConverter.convert(source);
//         // then
//         assertTrue(result instanceof TreeMap, "Result should be a TreeMap");
//         // TreeMap orders keys naturally – "a" before "z"
//         assertEquals("[a, z]", result.keySet().toString());
//         assertEquals(Boolean.FALSE, result.get("a"));
//         assertEquals(Boolean.TRUE, result.get("z"));
//     }

    /* -------------------------------------------------
    Edge cases – empty and null source strings
    -------------------------------------------------
     */
//     @Test
//     void shouldReturnEmptyMapWhenSourceIsEmpty() {
//         // given
//         Converter<String> keyConv = Converters.STRING_CONVERTER;
//         Converter<String> valueConv = Converters.STRING_CONVERTER;
//         IntFunction<Map<String, String>> mapFactory = HashMap::new;
//         Converter<Map<String, String>> mapConverter = Converters.newMapConverter(keyConv, valueConv, mapFactory);
//         String source = "";
//         // when
//         Map<String, String> result = mapConverter.convert(source);
//         // then
//         assertNotNull(result, "Empty source must yield an empty (non‑null) map");
//         assertTrue(result.isEmpty(), "Map should contain no entries");
//     }

//     @Test
//     void shouldReturnNullWhenSourceIsNull() {
//         // given
//         Converter<String> keyConv = Converters.STRING_CONVERTER;
//         Converter<String> valueConv = Converters.STRING_CONVERTER;
//         IntFunction<Map<String, String>> mapFactory = HashMap::new;
//         Converter<Map<String, String>> mapConverter = Converters.newMapConverter(keyConv, valueConv, mapFactory);
//         // when
//         Map<String, String> result = mapConverter.convert(null);
//         // then
//         assertNull(result, "Null source must propagate as null");
//     }

    /* -------------------------------------------------
    Invalid format – missing value (no ‘=’ separator)
    -------------------------------------------------
     */
//     @Test
//     void shouldThrowOnMissingEqualsSeparator() {
//         // given
//         Converter<String> keyConv = Converters.STRING_CONVERTER;
//         Converter<Integer> valueConv = Converters.INTEGER_CONVERTER;
//         IntFunction<Map<String, Integer>> mapFactory = HashMap::new;
//         Converter<Map<String, Integer>> mapConverter = Converters.newMapConverter(keyConv, valueConv, mapFactory);
//         String source = "valid=1,invalid";
//         // when / then
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> mapConverter.convert(source));
//         assertTrue(ex.getMessage().contains("invalid"), "Exception message should mention the offending entry");
//     }

    /* -------------------------------------------------
    Invalid format – unparsable value
    -------------------------------------------------
     */
//     @Test
//     void shouldPropagateValueConversionException() {
//         // given
//         Converter<String> keyConv = Converters.STRING_CONVERTER;
//         Converter<Integer> valueConv = Converters.INTEGER_CONVERTER;
//         IntFunction<Map<String, Integer>> mapFactory = HashMap::new;
//         Converter<Map<String, Integer>> mapConverter = Converters.newMapConverter(keyConv, valueConv, mapFactory);
//         String source = "key=notANumber";
//         // when / then
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> mapConverter.convert(source));
//         // The built‑in Integer converter throws a ConfigMessages exception; we only check that something was propagated.
//         assertTrue(ex.getMessage().contains("notANumber"));
//     }

    /* -------------------------------------------------
    Constructor argument validation – null key/value/mapFactory
    -------------------------------------------------
     */
//     @Test
//     void shouldRejectNullKeyConverter() {
//         Converter<String> valueConv = Converters.STRING_CONVERTER;
//         IntFunction<Map<String, String>> mapFactory = HashMap::new;
//         assertThrows(NullPointerException.class, () -> Converters.newMapConverter(null, valueConv, mapFactory));
//     }

//     @Test
//     void shouldRejectNullValueConverter() {
//         Converter<String> keyConv = Converters.STRING_CONVERTER;
//         IntFunction<Map<String, String>> mapFactory = HashMap::new;
//         assertThrows(NullPointerException.class, () -> Converters.newMapConverter(keyConv, null, mapFactory));
//     }

//     @Test
//     void shouldRejectNullMapFactory() {
//         Converter<String> keyConv = Converters.STRING_CONVERTER;
//         Converter<String> valueConv = Converters.STRING_CONVERTER;
//         assertThrows(NullPointerException.class, () -> Converters.newMapConverter(keyConv, valueConv, null));
//     }

    /* -------------------------------------------------
    Custom key/value converters – trimming & empty‑value handling
    -------------------------------------------------
     */
//     @Test
//     void shouldDelegateToTrimmingAndEmptyValueConverters() {
//         // key converter trims whitespace
//         Converter<String> keyConv = Converters.newTrimmingConverter(Converters.STRING_CONVERTER);
//         // value converter substitutes empty string with 0
//         Converter<Integer> valueConv = Converters.newEmptyValueConverter(Converters.INTEGER_CONVERTER, 0);
//         IntFunction<Map<String, Integer>> mapFactory = HashMap::new;
//         Converter<Map<String, Integer>> mapConverter = Converters.newMapConverter(keyConv, valueConv, mapFactory);
//         String source = "  spacedKey  =   42  ,  emptyValue=   ";
//         Map<String, Integer> result = mapConverter.convert(source);
//         assertEquals(2, result.size());
//         assertEquals(42, result.get("spacedKey"));
//         assertEquals(0, result.get("emptyValue"));
//     }

    /* -------------------------------------------------
    Key conversion failure – unparsable key
    -------------------------------------------------
     */
//     @Test
//     void shouldPropagateKeyConversionException() {
//         // key converter expects integer, but receives non‑numeric string
//         Converter<Integer> keyConv = Converters.INTEGER_CONVERTER;
//         Converter<String> valueConv = Converters.STRING_CONVERTER;
//         IntFunction<Map<Integer, String>> mapFactory = HashMap::new;
//         Converter<Map<Integer, String>> mapConverter = Converters.newMapConverter(keyConv, valueConv, mapFactory);
//         String source = "notANumber=someValue";
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> mapConverter.convert(source));
//         assertTrue(ex.getMessage().contains("notANumber"));
//     }

    /* -------------------------------------------------
    Value conversion failure – empty string for integer
    -------------------------------------------------
     */
//     @Test
//     void shouldPropagateEmptyValueConversionException() {
//         Converter<String> keyConv = Converters.STRING_CONVERTER;
//         Converter<Integer> valueConv = Converters.INTEGER_CONVERTER;
//         IntFunction<Map<String, Integer>> mapFactory = HashMap::new;
//         Converter<Map<String, Integer>> mapConverter = Converters.newMapConverter(keyConv, valueConv, mapFactory);
//         // empty value part
//         String source = "key=";
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> mapConverter.convert(source));
//         assertTrue(ex.getMessage().contains("integerExpected"));
//     }

    /* -------------------------------------------------
    Map factory returns null map
    -------------------------------------------------
     */
//     @Test
//     void shouldThrowWhenFactoryReturnsNull() {
//         Converter<String> keyConv = Converters.STRING_CONVERTER;
//         Converter<String> valueConv = Converters.STRING_CONVERTER;
//         // Factory deliberately returns null
//         IntFunction<Map<String, String>> mapFactory = size -> null;
//         Converter<Map<String, String>> mapConverter = Converters.newMapConverter(keyConv, valueConv, mapFactory);
//         String source = "a=1,b=2";
//         // The converter will attempt to put entries into a null map → NPE
//         assertThrows(NullPointerException.class, () -> mapConverter.convert(source));
//     }

    /* -------------------------------------------------
    Map factory throws runtime exception
    -------------------------------------------------
     */
//     @Test
//     void shouldPropagateExceptionFromFactory() {
//         Converter<String> keyConv = Converters.STRING_CONVERTER;
//         Converter<String> valueConv = Converters.STRING_CONVERTER;
//         // Factory throws IllegalStateException
//         IntFunction<Map<String, String>> mapFactory = size -> {
//             throw new IllegalStateException("factory failed");
//         };
//         Converter<Map<String, String>> mapConverter = Converters.newMapConverter(keyConv, valueConv, mapFactory);
//         String source = "x=1";
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> mapConverter.convert(source));
//         assertEquals("factory failed", ex.getMessage());
//     }

    /* -------------------------------------------------
    Map factory returns unmodifiable map – put fails
    -------------------------------------------------
     */
//     @Test
//     void shouldThrowWhenMapIsUnmodifiable() {
//         Converter<String> keyConv = Converters.STRING_CONVERTER;
//         Converter<String> valueConv = Converters.STRING_CONVERTER;
//         // Factory returns an unmodifiable map
//         IntFunction<Map<String, String>> mapFactory = size -> Collections.unmodifiableMap(new HashMap<>());
//         Converter<Map<String, String>> mapConverter = Converters.newMapConverter(keyConv, valueConv, mapFactory);
//         String source = "k=v";
//         assertThrows(UnsupportedOperationException.class, () -> mapConverter.convert(source));
//     }

    /* -------------------------------------------------
    Source string with trailing comma – empty entry
    -------------------------------------------------
     */
//     @Test
//     void shouldRejectTrailingComma() {
//         Converter<String> keyConv = Converters.STRING_CONVERTER;
//         Converter<String> valueConv = Converters.STRING_CONVERTER;
//         IntFunction<Map<String, String>> mapFactory = HashMap::new;
//         Converter<Map<String, String>> mapConverter = Converters.newMapConverter(keyConv, valueConv, mapFactory);
//         // trailing comma creates empty entry
//         String source = "a=1,b=2,";
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> mapConverter.convert(source));
//         assertTrue(ex.getMessage().contains("invalidMapEntry"));
//     }

    /* -------------------------------------------------
    Source string with leading comma – empty entry
    -------------------------------------------------
     */
//     @Test
//     void shouldRejectLeadingComma() {
//         Converter<String> keyConv = Converters.STRING_CONVERTER;
//         Converter<String> valueConv = Converters.STRING_CONVERTER;
//         IntFunction<Map<String, String>> mapFactory = HashMap::new;
//         Converter<Map<String, String>> mapConverter = Converters.newMapConverter(keyConv, valueConv, mapFactory);
//         // leading comma creates empty entry
//         String source = ",a=1";
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> mapConverter.convert(source));
//         assertTrue(ex.getMessage().contains("invalidMapEntry"));
//     }
}