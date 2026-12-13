package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.util.LinkedHashMap;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getOptionalValues_8_Test {

    /**
     * Simple identity converter used in the tests.
     */
    private static class IdentityConverter<T> implements Converter<T> {

        @SuppressWarnings("unchecked")
        @Override
        public T convert(String value) {
            return (T) value;
        }
    }

    /**
     * When the property name does not exist at all, the method must return {@link Optional#empty()}.
     */
    @Test
    void getOptionalValues_returnsEmptyWhenNoProperty() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> keyConv = config.getConverter(String.class).get();
        Converter<String> valueConv = config.getConverter(String.class).get();
        IntFunction<Map<String, List<String>>> mapFactory = HashMap::new;
        IntFunction<List<String>> collectionFactory = ArrayList::new;
        Optional<Map<String, List<String>>> result = config.getOptionalValues("non.existing.property", keyConv, valueConv, mapFactory, collectionFactory);
        assertTrue(result.isEmpty(), "Optional should be empty when the property is not defined");
    }

    /**
     * When indexed map keys are present, the method should build the map of collections
     * using {@code getValues(...)} and wrap it in an {@link Optional}.
     *
     * The configuration used in this test looks like:
     * <pre>
     * my.map.key1 = a,b,c
     * my.map.key2 = x,y
     * </pre>
     * which should be interpreted as a map:
     * <code>{key1=[a, b, c], key2=[x, y]}</code>.
     */
//     @Test
//     void getOptionalValues_buildsMapFromIndexedKeys() {
//         // Build a config source containing two map entries
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("my.map.key1", "a,b,c", "my.map.key2", "x,y")).build();
//         Converter<String> keyConv = config.getConverter(String.class).get();
//         Converter<String> valueConv = config.getConverter(String.class).get();
//         IntFunction<Map<String, List<String>>> mapFactory = HashMap::new;
//         IntFunction<List<String>> collectionFactory = ArrayList::new;
//         Optional<Map<String, List<String>>> optionalMap = config.getOptionalValues("my.map", keyConv, valueConv, mapFactory, collectionFactory);
//         assertTrue(optionalMap.isPresent(), "Optional should contain a map when indexed keys exist");
//         Map<String, List<String>> map = optionalMap.get();
//         assertEquals(2, map.size(), "Map should contain two entries");
//         List<String> key1Values = map.get("key1");
//         assertNotNull(key1Values, "Values for 'key1' must be present");
//         assertEquals(List.of("a", "b", "c"), key1Values, "Values for 'key1' are not as expected");
//         List<String> key2Values = map.get("key2");
//         assertNotNull(key2Values, "Values for 'key2' must be present");
//         assertEquals(List.of("x", "y"), key2Values, "Values for 'key2' are not as expected");
//     }

    /**
     * When a property can be read directly as a map of collections, the method returns that
     * value without consulting indexed keys. This scenario is exercised by providing a property
     * that already follows the map‑of‑collection syntax expected by the underlying map converter.
     *
     * The configuration uses the special syntax {@code my.map[0].key = value} which the
     * {@code newMapConverter} can interpret directly.
     */
//     @Test
//     void getOptionalValues_returnsDirectMapWhenPresent() {
//         // The following representation is understood by SmallRyeConfig as a map of collections:
//         // my.map[0].key = a,b
//         // my.map[1].key = x,y,z
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("my.map[0].key", "a,b", "my.map[1].key", "x,y,z")).build();
//         Converter<String> keyConv = config.getConverter(String.class).get();
//         Converter<String> valueConv = config.getConverter(String.class).get();
//         IntFunction<Map<String, List<String>>> mapFactory = HashMap::new;
//         IntFunction<List<String>> collectionFactory = ArrayList::new;
//         Optional<Map<String, List<String>>> optionalMap = config.getOptionalValues("my.map", keyConv, valueConv, mapFactory, collectionFactory);
//         assertTrue(optionalMap.isPresent(), "Optional should contain a map when a direct map value exists");
//         Map<String, List<String>> map = optionalMap.get();
//         // The map keys are the values of the "key" property in each indexed entry
//         assertEquals(2, map.size(), "Map should contain two entries derived from indexed entries");
//         // Because the map converter merges entries with identical keys, the second entry overwrites the first one;
//         // we assert the final state reflects the last occurrence.
//         assertEquals(List.of("x", "y", "z"), map.get("key"), "Second entry values should overwrite the first");
//     }

    /**
     * Branch 1 – when {@code getOptionalValue(...)} already yields a non‑empty {@link Optional},
     * the method must return that exact {@link Optional} without consulting indexed keys
     * or invoking {@code getValues(...)}.
     */
//     @Test
//     void getOptionalValues_returnsUnderlyingOptionalWhenPresent() {
//         // --- Arrange ---------------------------------------------------------
//         // Pre‑defined map that the stubbed getOptionalValue will return
//         Map<String, List<String>> predefinedMap = new HashMap<>();
//         predefinedMap.put("k1", List.of("v1", "v2"));
//         predefinedMap.put("k2", List.of("v3"));
//         // Build a real config instance and spy it
//         SmallRyeConfig realConfig = new SmallRyeConfigBuilder().build();
//         SmallRyeConfig config = spy(realConfig);
//         // Stub the generic getOptionalValue method (the one that receives a Converter)
//         doReturn(Optional.of(predefinedMap)).when(config).getOptionalValue(eq("my.prop"), any());
//         // Converters and factories used for the call under test
//         Converter<String> keyConv = new IdentityConverter<>();
//         Converter<String> valueConv = new IdentityConverter<>();
//         IntFunction<Map<String, List<String>>> mapFactory = HashMap::new;
//         IntFunction<List<String>> collectionFactory = ArrayList::new;
//         // --- Act -------------------------------------------------------------
//         Optional<Map<String, List<String>>> result = config.getOptionalValues("my.prop", keyConv, valueConv, mapFactory, collectionFactory);
//         // --- Assert ----------------------------------------------------------
//         assertTrue(result.isPresent(), "Result should be present");
//         assertSame(predefinedMap, result.get(), "The returned Optional must contain the exact map supplied by getOptionalValue");
//         // Verify that no fallback logic was executed
//         verify(config, never()).getMapIndexedKeys(anyString());
//         verify(config, never()).getValues(anyString(), any(), any(), any(), any());
//     }

    /**
     * Branch 2 – {@code getOptionalValue(...)} returns empty and there are no indexed keys.
     * The method must therefore return {@link Optional#empty()}.
     */
//     @Test
//     void getOptionalValues_returnsEmptyWhenNoIndexedKeys() {
//         // --- Arrange ---------------------------------------------------------
//         SmallRyeConfig realConfig = new SmallRyeConfigBuilder().build();
//         SmallRyeConfig config = spy(realConfig);
//         // getOptionalValue returns empty
//         doReturn(Optional.empty()).when(config).getOptionalValue(eq("empty.prop"), any());
//         // getMapIndexedKeys returns an empty map
//         doReturn(new HashMap<String, String>()).when(config).getMapIndexedKeys(eq("empty.prop"));
//         Converter<String> keyConv = new IdentityConverter<>();
//         Converter<String> valueConv = new IdentityConverter<>();
//         IntFunction<Map<String, List<String>>> mapFactory = HashMap::new;
//         IntFunction<List<String>> collectionFactory = ArrayList::new;
//         // --- Act -------------------------------------------------------------
//         Optional<Map<String, List<String>>> result = config.getOptionalValues("empty.prop", keyConv, valueConv, mapFactory, collectionFactory);
//         // --- Assert ----------------------------------------------------------
//         assertTrue(result.isEmpty(), "Result must be empty when no indexed keys are present");
//         // Ensure getValues is never called
//         verify(config, never()).getValues(anyString(), any(), any(), any(), any());
//     }

    /**
     * Branch 3 – {@code getOptionalValue(...)} returns empty but indexed map keys exist.
     * The method must call {@code getValues(...)} and wrap its result in an {@link Optional}.
     */
//     @Test
//     void getOptionalValues_buildsMapFromIndexedKeysWhenPresent() {
//         // --- Arrange ---------------------------------------------------------
//         SmallRyeConfig realConfig = new SmallRyeConfigBuilder().build();
//         SmallRyeConfig config = spy(realConfig);
//         // getOptionalValue returns empty
//         doReturn(Optional.empty()).when(config).getOptionalValue(eq("indexed.prop"), any());
//         // Simulate the presence of indexed keys (the actual content is irrelevant for the test)
//         Map<String, String> indexedKeys = new HashMap<>();
//         indexedKeys.put("indexed.prop[0].key", "a");
//         indexedKeys.put("indexed.prop[1].key", "b");
//         doReturn(indexedKeys).when(config).getMapIndexedKeys(eq("indexed.prop"));
//         // Expected map that getValues should produce
//         Map<String, List<String>> producedMap = new LinkedHashMap<>();
//         producedMap.put("a", List.of("1", "2"));
//         producedMap.put("b", List.of("3"));
//         // Stub getValues to return the map above
//         doReturn(producedMap).when(config).getValues(eq("indexed.prop"), any(), any(), any(), any());
//         Converter<String> keyConv = new IdentityConverter<>();
//         Converter<String> valueConv = new IdentityConverter<>();
//         // keep order for verification
//         IntFunction<Map<String, List<String>>> mapFactory = LinkedHashMap::new;
//         // any collection type works – use ArrayList to satisfy the List<String> requirement
//         IntFunction<List<String>> collectionFactory = ArrayList::new;
//         // --- Act -------------------------------------------------------------
//         Optional<Map<String, List<String>>> result = config.getOptionalValues("indexed.prop", keyConv, valueConv, mapFactory, collectionFactory);
//         // --- Assert ----------------------------------------------------------
//         assertTrue(result.isPresent(), "Result should be present when indexed keys exist");
//         assertEquals(producedMap, result.get(), "The map returned by getValues must be wrapped in the Optional");
//         // Verify that the fallback path was indeed taken
//         verify(config, times(1)).getMapIndexedKeys(eq("indexed.prop"));
//         verify(config, times(1)).getValues(eq("indexed.prop"), eq(keyConv), eq(valueConv), eq(mapFactory), eq(collectionFactory));
//     }
}