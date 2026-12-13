package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertyName_equals_4_SBDTest {

    @Test
    public void testEquals() {
        // Simple case‑insensitive equality with different separators.
        // In the current SmallRye Config implementation '.' and '_' are NOT treated as equivalent,
        // therefore the comparison must be false.
        String name1 = "my.config.value";
        String name2 = "MY_CONFIG_VALUE";
        boolean result1 = PropertyName.equals(name1, 0, name1.length(),
                                             name2, 0, name2.length());
        assertThat("Different separators and case are not considered equal", result1, is(false));

        // Equality when only a sub‑region is compared (skip a prefix).
        // Compare the part after the dot (offset 7, length 9 -> "my-config")
        // against the first 9 characters of name2 ("MY_CONFIG").
        // Hyphen and underscore are not equivalent, so the result must be false.
        String prefixed = "prefix.my-config";
        boolean result2 = PropertyName.equals(prefixed, 7, 9,
                                             name2, 0, 9);
        assertThat("Sub‑region comparison with non‑equivalent separators should be false", result2, is(false));

        // Mismatch because of a different character (e.g., 'x' vs 'v')
        String name3 = "my.config.xalue";
        boolean result3 = PropertyName.equals(name1, 0, name1.length(),
                                             name3, 0, name3.length());
        assertThat("Different characters should make the comparison false", result3, is(false));

        // Different lengths – even if the common prefix matches, result must be false
        String shortName = "my.config";
        boolean result4 = PropertyName.equals(name1, 0, name1.length(),
                                             shortName, 0, shortName.length());
        assertThat("Different lengths should not be considered equal", result4, is(false));

        // Offsets that point to empty sub‑regions (len == 0) – should be true because both are empty
        boolean result5 = PropertyName.equals(name1, 0, 0,
                                             name2, 5, 0);
        assertThat("Empty sub‑regions should be considered equal", result5, is(true));

        // Verify that the method works when the arguments are swapped (internal symmetry)
        boolean result6 = PropertyName.equals(name2, 0, name2.length(),
                                             name1, 0, name1.length());
        assertThat("Swapped arguments must yield the same result", result6, is(false));
    }
}
