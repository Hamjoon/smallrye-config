package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_hashCode_3_SBTest {

    /**
     * Replicates the hashCode algorithm from {@link PropertyName#hashCode()}.
     */
    private int expectedHash(String name) {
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

    @Test
    public void testHashCode() {
        // Various property name patterns covering quotes, brackets and delimiters
        String[] names = {
                "simple.name",
                "array[0].value",
                "\"quoted.name\".inner",
                "mixed[\"inner\"].part",
                "\"complex[0].name\"",
                "noDelimiters",
                "\"\"",
                "\"a.b\"[\"c.d\"]",
                "a..b[[]].c"
        };

        for (String name : names) {
            // Create the PropertyName instance – the API provides a static factory method `of`
            PropertyName pn = PropertyName.of(name);

            // Compute the expected hash using the same algorithm
            int expected = expectedHash(name);

            // Verify that the instance's hashCode matches the expected value
            assertEquals("Hash code mismatch for name: " + name, expected, pn.hashCode());

            // Verify that two distinct PropertyName objects with the same underlying name
            // produce identical hash codes (contract of hashCode)
            PropertyName pn2 = PropertyName.of(name);
            assertEquals("Hash codes differ for two equal PropertyName objects: " + name,
                    pn.hashCode(), pn2.hashCode());
        }

        // Additional sanity check: different names should (very likely) produce different hash codes
        PropertyName pnA = PropertyName.of("a.b");
        PropertyName pnB = PropertyName.of("a.c");
        assertNotEquals("Different names produced identical hash codes", pnA.hashCode(), pnB.hashCode());
    }
}
