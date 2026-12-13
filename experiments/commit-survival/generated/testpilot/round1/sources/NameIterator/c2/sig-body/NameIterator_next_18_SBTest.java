// Use this package and copy the imports your test needs.
package io.smallrye.config;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// io.smallrye.config.NameIterator
// public void next(int segments)
// public void next(int segments) {
//         for (int i = 0; i < segments; i++) {
//             next();
//         }
//     }
public class NameIterator_next_18_SBTest {

    @Test
    public void testNext() {
        // Advance by multiple segments and verify the final segment
        NameIterator it = new NameIterator("first.second.third");
        it.next(2); // should skip "first" and "second"
        assertEquals("third", it.next());
        assertFalse(it.hasNext());

        // Advancing by zero segments must leave the iterator unchanged
        NameIterator itZero = new NameIterator("alpha.beta");
        itZero.next(0); // no movement
        assertEquals("alpha", itZero.next());
        assertEquals("beta", itZero.next());
        assertFalse(itZero.hasNext());
    }
}
