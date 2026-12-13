package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_12_SBTest {

    @Test
    public void testGetValues() {
        // -----------------------------------------------------------------
        // 1. Prepare a mock ConfigSource that contains indexed map entries.
        // -----------------------------------------------------------------
        Map<String, String> raw = new HashMap<>();
        raw.put("my.map[0].key", "first");
        raw.put("my.map[0].value", "1,2");
        raw.put("my.map[1].key", "second");
        raw.put("my.map[1].value", "3");

        ConfigSource mockSource = Mockito.mock(ConfigSource.class);
        Mockito.when(mockSource.getOrdinal()).thenReturn(100);
        Mockito.when(mockSource.getProperties()).thenReturn(raw);
        Mockito.when(mockSource.getValue(Mockito.anyString()))
                .thenAnswer(invocation -> raw.get(invocation.getArgument(0)));

        // -----------------------------------------------------------------
        // 2. Build a SmallRyeConfig instance that uses the mock source.
        // -----------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(mockSource)
                .build();

        // -----------------------------------------------------------------
        // 3. Define converters and factories required by getValues().
        // -----------------------------------------------------------------
        Converter<String> keyConverter = Converters.STRING_CONVERTER;
        Converter<Integer> valueConverter = Converters.INTEGER_CONVERTER;

        IntFunction<Map<String, List<Integer>>> mapFactory = size -> new HashMap<>(size);
        IntFunction<List<Integer>> collectionFactory = size -> new ArrayList<>(size);

        // -----------------------------------------------------------------
        // 4. Invoke the method under test.
        // -----------------------------------------------------------------
        Map<String, List<Integer>> result = config.getValues(
                "my.map",
                keyConverter,
                valueConverter,
                mapFactory,
                collectionFactory);

        // -----------------------------------------------------------------
        // 5. Verify the result.
        // -----------------------------------------------------------------
        assertNotNull(result);
        assertEquals(2, result.size());

        List<Integer> firstValues = result.get("first");
        assertNotNull(firstValues);
        assertEquals(2, firstValues.size());
        assertEquals(Integer.valueOf(1), firstValues.get(0));
        assertEquals(Integer.valueOf(2), firstValues.get(1));

        List<Integer> secondValues = result.get("second");
        assertNotNull(secondValues);
        assertEquals(1, secondValues.size());
        assertEquals(Integer.valueOf(3), secondValues.get(0));
    }
}
