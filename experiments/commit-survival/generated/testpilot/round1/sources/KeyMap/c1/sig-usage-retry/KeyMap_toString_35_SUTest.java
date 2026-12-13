package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class KeyMap_toString_35_SUTest {

    @Test
    public void testToString() {
        // ----- Test empty KeyMap -----
        KeyMap emptyMap = new KeyMap();
        StringBuilder emptyBuilder = new StringBuilder();
        StringBuilder emptyResult = emptyMap.toString(emptyBuilder);
        // the method should return the same StringBuilder instance
        assertSame(emptyBuilder, emptyResult);
        // an empty map should contain "{}" (the exact prefix may vary)
        String emptyRendered = emptyBuilder.toString();
        assertTrue("Empty map representation should contain {}", emptyRendered.contains("{}"));

        // ----- Test KeyMap with several entries -----
        KeyMap map = new KeyMap();
        map.put("alpha", "A");
        map.put("beta", "B");
        map.put("gamma", 123);

        StringBuilder builder = new StringBuilder();
        StringBuilder result = map.toString(builder);
        // the method should return the same StringBuilder instance
        assertSame(builder, result);

        String rendered = builder.toString();

        // Basic format checks – should start with a prefix (optional) and contain braces
        assertTrue("Rendered map should start with a '{' somewhere", rendered.contains("{"));
        assertTrue("Rendered map should end with a '}'", rendered.trim().endsWith("}"));

        // Verify that each entry appears in the output (order is not guaranteed)
        assertThat(rendered, Matchers.allOf(
                Matchers.containsString("alpha=A"),
                Matchers.containsString("beta=B"),
                Matchers.containsString("gamma=123")
        ));
    }
}
