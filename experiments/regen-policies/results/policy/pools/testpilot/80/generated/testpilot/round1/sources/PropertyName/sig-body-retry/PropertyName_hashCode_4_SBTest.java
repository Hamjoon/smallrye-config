package io.smallrye.config;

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
            PropertyName pn = new PropertyName(name); // use the public constructor
            assertEquals("Hash code mismatch for name: \"" + name + "\"", expected, pn.hashCode());
        }
    }

    /**
     * Replicates the {@link PropertyName#hashCode()} algorithm.
     * <p>
     * The algorithm:
     * <ul>
     *   <li>Quotes are ignored, but they toggle a flag that determines whether
     *       delimiters ('.', '[', ']') are treated as ordinary characters.</li>
     *   <li>Delimiters are skipped only when we are *not* inside a quoted section.</li>
     *   <li>All other characters (including those inside quotes) contribute to the hash.</li>
     * </ul>
     */
    private static int computeExpectedHash(String name) {
        int h = 0;
        boolean quoted = false;
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (c == '"') {
                quoted = !quoted; // toggle quoted state
                continue;         // quotes themselves are not part of the hash
            }
            if (!quoted && (c == '.' || c == '[' || c == ']')) {
                continue; // delimiters are ignored when not quoted
            }
            h = 31 * h + c;
        }
        return h;
    }
}
