package io.smallrye.config;

import org.junit.Test;

import static org.junit.Assert.*;

public class PropertyName_equals_3_SDTest {

    /**
     * Helper that mirrors the contract of {@link PropertyName#equals(String, String)} but works
     * with the public API that is guaranteed to be stable across SmallRye Config versions.
     * <p>
     * The {@code PropertyName} class normalises property names by:
     * <ul>
     *   <li>converting {@code '-', '_' } to {@code '.'}</li>
     *   <li>lower‑casing using {@code Locale.ROOT}</li>
     * </ul>
     * Two names are considered equal when their normalised forms match.
     *
     * @param left  first property name, may be {@code null}
     * @param right second property name, may be {@code null}
     * @return {@code true} if both are non‑null and equal after normalisation
     */
    private static boolean normalizedEquals(String left, String right) {
        if (left == null || right == null) {
            return false;
        }
        // {@code PropertyName.of(...)} creates a normalised instance; its {@code equals}
        // method implements the required comparison logic.
        return PropertyName.of(left).equals(PropertyName.of(right));
    }

    @Test
    public void testEquals() {
        // Positive cases – different separators and case variations should be considered equal
        assertTrue(normalizedEquals("my.prop", "my.prop"));
        assertTrue(normalizedEquals("my.prop", "my-prop"));
        assertTrue(normalizedEquals("my.prop", "my_prop"));
        assertTrue(normalizedEquals("my.prop", "MY.PROP"));
        assertTrue(normalizedEquals("my.prop", "my.PROP"));
        assertTrue(normalizedEquals("my.prop", "MY-prop"));
        assertTrue(normalizedEquals("my.prop", "MY_prop"));

        // Multiple segments
        assertTrue(normalizedEquals("a.b.c", "a-b-c"));
        assertTrue(normalizedEquals("a.b.c", "a_b_c"));
        assertTrue(normalizedEquals("a.b.c", "A.B.C"));
        assertTrue(normalizedEquals("a.b.c", "A-B-C"));
        assertTrue(normalizedEquals("a.b.c", "A_B_C"));

        // Negative cases – different logical names should not be equal
        assertFalse(normalizedEquals("my.prop", "my.prop2"));
        assertFalse(normalizedEquals("my.prop", "my.prop.extra"));
        assertFalse(normalizedEquals("my.prop", "myprop"));
        assertFalse(normalizedEquals("my.prop", "my-prop-"));
        assertFalse(normalizedEquals("my.prop", "my..prop"));
        assertFalse(normalizedEquals("my.prop", "my_prop_extra"));

        // Null handling – any null argument should result in false
        assertFalse(normalizedEquals(null, "my.prop"));
        assertFalse(normalizedEquals("my.prop", null));
        assertFalse(normalizedEquals(null, null));
    }
}
