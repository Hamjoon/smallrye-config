package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.junit.Test;

import java.util.*;
import java.util.function.IntFunction;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfig#getValues(String, Converter, Converter, IntFunction, IntFunction)}.
 */
public class SmallRyeConfig_getValues_11_SBTest {

    @Test
    public void testGetValues() {
        // Build a real config (sources are irrelevant because we will stub the needed methods)
        SmallRyeConfig realConfig = new SmallRyeConfigBuilder().addDefaultSources().build();
        SmallRyeConfig config = Mockito.spy(realConfig);

        // The name we will query
        final String mapName = "my.map";

        // 1️⃣ Force the primary getValue call to fail so the fallback logic is exercised
        // Use the overload that takes a Converter, disambiguated with a generic cast.
        Mockito.doThrow(new NoSuchElementException())
                .when(config)
                .getValue(Mockito.eq(mapName), Mockito.<Converter<String>>any());

        // 2️⃣ Stub getMapIndexedKeys to simulate indexed map entries
        Map<String, String> indexedKeys = new LinkedHashMap<>();
        indexedKeys.put("my.map.k1", "my.map.k1"); // key entry → collection prefix
        indexedKeys.put("my.map.k2", "my.map.k2");
        Mockito.doReturn(indexedKeys).when(config).getMapIndexedKeys(Mockito.eq(mapName));

        // 3️⃣ Stub the recursive getValues(name, valueConverter, collectionFactory) overload
        //    to return concrete collections for each inner key.
        List<Integer> valuesForK1 = Arrays.asList(1, 2);
        List<Integer> valuesForK2 = Collections.singletonList(3);

        // The overload we need to stub has the signature:
        //   <V, C extends Collection<V>> C getValues(String name,
        //                                            Converter<V> valueConverter,
        //                                            IntFunction<C> collectionFactory)
        // Disambiguate the overload by casting the generic arguments.
        Mockito.doReturn(valuesForK1)
                .when(config)
                .getValues(Mockito.eq("my.map.k1"),
                        Mockito.<Converter<Integer>>any(),
                        Mockito.<IntFunction<List<Integer>>>any());

        Mockito.doReturn(valuesForK2)
                .when(config)
                .getValues(Mockito.eq("my.map.k2"),
                        Mockito.<Converter<Integer>>any(),
                        Mockito.<IntFunction<List<Integer>>>any());

        // 4️⃣ Invoke the method under test
        Map<String, List<Integer>> result = config.getValues(
                mapName,
                Converters.STRING_CONVERTER,          // key converter (String → String)
                Converters.INTEGER_CONVERTER,         // value converter (String → Integer)
                size -> new LinkedHashMap<>(size),    // map factory
                size -> new ArrayList<>());           // collection factory

        // 5️⃣ Verify the map content
        assertNotNull(result);
        assertThat(result.keySet(), contains("my.map.k1", "my.map.k2"));
        assertThat(result.get("my.map.k1"), contains(1, 2));
        assertThat(result.get("my.map.k2"), contains(3));

        // 6️⃣ Verify that the stubbed methods were indeed called
        Mockito.verify(config).getValue(Mockito.eq(mapName), Mockito.<Converter<String>>any());
        Mockito.verify(config).getMapIndexedKeys(Mockito.eq(mapName));
        Mockito.verify(config).getValues(Mockito.eq("my.map.k1"),
                Mockito.<Converter<Integer>>any(),
                Mockito.<IntFunction<List<Integer>>>any());
        Mockito.verify(config).getValues(Mockito.eq("my.map.k2"),
                Mockito.<Converter<Integer>>any(),
                Mockito.<IntFunction<List<Integer>>>any());
    }
}
