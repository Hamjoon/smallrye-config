package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class KeyMap_toString_35_STest {

    @Test
    public void testToString() {
        // Create a KeyMap and populate it with a few entries
        // KeyMap has a single type parameter for the value type; the key type is always String.
        KeyMap<String> map = new KeyMap<>();
        map.put("first", "1");
        map.put("second", "2");
        map.put("third", "3");

        // Build the string representation using the toString(StringBuilder) method
        StringBuilder sb = new StringBuilder();
        StringBuilder returned = map.toString(sb);

        // The method should return the same StringBuilder instance that was passed in
        assertSame("toString should return the supplied StringBuilder", sb, returned);

        // The resulting string should contain all key‑value pairs in a recognizable format.
        // The exact format of KeyMap#toString is not part of the public contract,
        // but we can assert that each entry appears in the output.
        String result = sb.toString();

        // Basic sanity checks on the result
        assertThat("Result should not be empty", result, not(isEmptyOrNullString()));
        assertThat("Result should contain the first entry", result, containsString("first=1"));
        assertThat("Result should contain the second entry", result, containsString("second=2"));
        assertThat("Result should contain the third entry", result, containsString("third=3"));

        // Optionally verify that the representation looks like a map (starts with '{' and ends with '}')
        assertThat("Result should start with '{'", result.trim().charAt(0), is('{'));
        assertThat("Result should end with '}'", result.trim().charAt(result.trim().length() - 1), is('}'));
    }
}
