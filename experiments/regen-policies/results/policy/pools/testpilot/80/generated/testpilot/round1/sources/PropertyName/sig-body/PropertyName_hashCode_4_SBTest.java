package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_hashCode_4_SBTest {

    @Test
    public void testHashCode() {
        // A set of representative property names covering quoted sections,
        // delimiters (., [, ]), and ordinary characters.
        String[] names = {
                "simple.name",
                "array[0].value",
                "\"quoted.name\".inner",
                "mixed[\"inner\"].part",
                "noDelimiters",
                "\"onlyquoted\"",
                "a.b.c[1].d[2].e",
                "\"a.b\"[\"c.d\"]",
                "....[[[]]]", // only delimiters
                "" // empty name
        };

        for (String name : names) {
            int expected = computeExpectedHash(name);
            PropertyName pn = PropertyName.of(name);
            assertEquals("Hash code mismatch for name: \"" + name + "\"", expected, pn.hashCode());
        }
    }

    /**
     * Replicates the hashCode algorithm from {@link PropertyName#hashCode()}.
     */
    private static int computeExpectedHash(String name) {
        int h = 0;
        int length = name.length();
        boolean quotesOpen = false;
        for (int i = 0; i < length; i++) {
            char c = name.charAt(i);
            if (quotesOpen) {
                if (c == '"') {
                    quotesOpen = false;
                }
                continue;
            } else if (c == '"') {
                quotesOpen = true;
                continue;
            } else if (c != '.' && c != '[' && c != ']') {
                continue;
            }
            h = 31 * h + c;
        }
        return h;
    }
}
