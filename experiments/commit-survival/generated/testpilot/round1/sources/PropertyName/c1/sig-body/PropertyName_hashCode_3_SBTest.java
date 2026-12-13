package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_hashCode_3_SBTest {

    @Test
    public void testHashCode() {
        // Simple name with delimiters outside quotes
        PropertyName pn1 = new PropertyName("a.b[c]d");
        // Expected hash: ((0 * 31 + '.') * 31 + '[') * 31 + ']'
        int expected1 = ((31 * 0 + '.') );          // after '.'
        expected1 = 31 * expected1 + '[';           // after '['
        expected1 = 31 * expected1 + ']';           // after ']'
        assertEquals(expected1, pn1.hashCode());

        // Name with delimiters inside quotes – they must be ignored
        PropertyName pn2 = new PropertyName("\"a.b\"c[d]");
        // Expected hash: only '[' and ']' are counted
        int expected2 = 0;
        expected2 = 31 * expected2 + '[';           // after '['
        expected2 = 31 * expected2 + ']';           // after ']'
        assertEquals(expected2, pn2.hashCode());

        // Two different names that contain the same delimiters should yield the same hash
        PropertyName pn3 = new PropertyName("x.y[z]");
        PropertyName pn4 = new PropertyName("foo.bar[qux]");
        assertEquals(pn3.hashCode(), pn4.hashCode());
    }
}
