package io.smallrye.config;

import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class KeyMap_toString_35_STest {

    @Test
    public void testToString() {
        // ----- empty map ----------------------------------------------------
        KeyMap<String, String> emptyMap = new KeyMap<>(); // use generics to avoid raw‑type warnings
        String emptyResult = emptyMap.toString();

        // an empty map is usually rendered as "{}" or as an empty string – accept either
        assertThat("Empty map representation",
                emptyResult,
                anyOf(equalTo(""), equalTo("{}"), containsString("{}")));

        // ----- map with entries ---------------------------------------------
        KeyMap<String, String> map = new KeyMap<>();
        map.put("alpha", "1");
        map.put("beta", "2");

        String result = map.toString();

        // both key/value pairs must appear in the output
        assertThat(result, containsString("alpha=1"));
        assertThat(result, containsString("beta=2"));

        // the representation normally separates entries with a comma (with or without a space)
        assertThat(result, anyOf(containsString(", "), containsString(",")));
    }
}
