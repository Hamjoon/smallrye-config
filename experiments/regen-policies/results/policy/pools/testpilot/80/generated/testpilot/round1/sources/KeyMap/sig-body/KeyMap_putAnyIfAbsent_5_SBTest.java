package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class KeyMap_putAnyIfAbsent_5_SBTest {

    @Test
    public void testPutAnyIfAbsent() {
        // Create the primary KeyMap instance that will hold the "any" reference
        KeyMap<String> map = new KeyMap<>();

        // First insertion: the internal 'any' field is null, so the method should set it
        // and return null.
        KeyMap<String> firstAny = new KeyMap<>();
        KeyMap<String> resultFirst = map.putAnyIfAbsent(firstAny);
        assertNull("When 'any' is initially null, putAnyIfAbsent should return null", resultFirst);

        // Second insertion: the internal 'any' field is already set to firstAny,
        // so the method should return the existing reference and leave the field unchanged.
        KeyMap<String> secondAny = new KeyMap<>();
        KeyMap<String> resultSecond = map.putAnyIfAbsent(secondAny);
        assertSame("When 'any' is already present, putAnyIfAbsent should return the existing instance",
                firstAny, resultSecond);
        assertNotSame("The returned instance must not be the newly supplied one", secondAny, resultSecond);

        // A third call with a different instance should still return the original firstAny,
        // confirming that the internal state was not overwritten.
        KeyMap<String> thirdAny = new KeyMap<>();
        KeyMap<String> resultThird = map.putAnyIfAbsent(thirdAny);
        assertSame("Subsequent calls must continue to return the original 'any' instance",
                firstAny, resultThird);
    }
}
