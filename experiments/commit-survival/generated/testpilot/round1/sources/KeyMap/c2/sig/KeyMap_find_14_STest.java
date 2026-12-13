package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_find_14_STest {

    @Test
    public void testFind() {
        // Prepare a simple KeyMap with a single entry
        KeyMap<String> map = new KeyMap<>();
        map.put("foo", "bar");

        // ----------- successful lookup -----------
        NameIterator niSuccess = new NameIterator("foo");
        StringBuilder sbSuccess = new StringBuilder();

        String valueSuccess = map.find(niSuccess, sbSuccess);

        // The value should be returned and the StringBuilder should contain the matched key
        assertEquals("bar", valueSuccess);
        assertEquals("foo", sbSuccess.toString());

        // ----------- unsuccessful lookup -----------
        NameIterator niFail = new NameIterator("baz");
        StringBuilder sbFail = new StringBuilder();

        String valueFail = map.find(niFail, sbFail);

        // No value should be found and the StringBuilder must stay empty
        assertNull(valueFail);
        assertEquals("", sbFail.toString());
    }
}
