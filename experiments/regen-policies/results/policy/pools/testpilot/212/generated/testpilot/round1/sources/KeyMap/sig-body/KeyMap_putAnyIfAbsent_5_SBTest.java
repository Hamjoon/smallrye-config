package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_putAnyIfAbsent_5_SBTest {

    @Test
    public void testPutAnyIfAbsent() {
        // Create the primary KeyMap instance under test
        KeyMap<String> map = new KeyMap<>();

        // First call: the internal 'any' field is null, so it should be set and the method returns null
        KeyMap<String> anyFirst = new KeyMap<>();
        KeyMap<String> resultFirst = map.putAnyIfAbsent(anyFirst);
        assertNull("When 'any' is initially null, putAnyIfAbsent should return null", resultFirst);

        // Second call with a different KeyMap: the internal 'any' is already set,
        // so the method should return the previously stored instance and must not replace it
        KeyMap<String> anySecond = new KeyMap<>();
        KeyMap<String> resultSecond = map.putAnyIfAbsent(anySecond);
        assertSame("When 'any' is already present, putAnyIfAbsent should return the existing instance",
                anyFirst, resultSecond);

        // Verify that the original 'any' instance is still stored by attempting another insertion
        // and checking that the returned value is still the first instance
        KeyMap<String> anyThird = new KeyMap<>();
        KeyMap<String> resultThird = map.putAnyIfAbsent(anyThird);
        assertSame("Subsequent calls must keep returning the original 'any' instance",
                anyFirst, resultThird);
    }
}
