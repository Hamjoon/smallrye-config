package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class KeyMap_toString_35_STest {

    @Test
    public void testToString() {
        // ----- empty map ----------------------------------------------------
        KeyMap emptyMap = new KeyMap();               // raw type to avoid generic issues
        StringBuilder sbEmpty = new StringBuilder();
        StringBuilder retEmpty = emptyMap.toString(sbEmpty);

        // the method must return the same StringBuilder instance
        assertSame("toString should return the supplied StringBuilder", sbEmpty, retEmpty);

        String emptyResult = retEmpty.toString();
        // an empty map is usually rendered as "{}" or as an empty string – accept either
        assertThat("Empty map representation",
                emptyResult,
                anyOf(equalTo(""), containsString("{}")));

        // ----- map with entries ---------------------------------------------
        KeyMap map = new KeyMap();
        map.put("alpha", "1");
        map.put("beta", "2");

        StringBuilder sb = new StringBuilder();
        StringBuilder ret = map.toString(sb);
        assertSame("toString should return the supplied StringBuilder", sb, ret);

        String result = ret.toString();

        // both key/value pairs must appear in the output
        assertThat(result, containsString("alpha=1"));
        assertThat(result, containsString("beta=2"));

        // the representation normally separates entries with a comma (with or without a space)
        assertThat(result, anyOf(containsString(", "), containsString(",")));
    }
}
