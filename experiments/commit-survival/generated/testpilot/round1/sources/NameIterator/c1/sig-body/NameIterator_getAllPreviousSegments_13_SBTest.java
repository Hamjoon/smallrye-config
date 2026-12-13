package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NameIterator_getAllPreviousSegments_13_SBTest {

    @Test
    public void testGetAllPreviousSegments() {
        // Initialise a NameIterator with a known name.
        NameIterator iterator = new NameIterator("foo.bar.baz");
        // Spy the instance so we can control the result of getPosition().
        NameIterator spy = Mockito.spy(iterator);

        // -----------------------------------------------------------------
        // 1. When getPosition() returns -1 the method must return an empty string.
        // -----------------------------------------------------------------
        Mockito.doReturn(-1).when(spy).getPosition();
        assertEquals("When position is -1 the result should be empty", "", spy.getAllPreviousSegments());

        // -----------------------------------------------------------------
        // 2. When getPosition() points to the first separator (after "foo").
        //    Expected result: "foo"
        // -----------------------------------------------------------------
        Mockito.doReturn(3).when(spy).getPosition(); // "foo".length()
        assertEquals("When position is 3 the result should be \"foo\"", "foo", spy.getAllPreviousSegments());

        // -----------------------------------------------------------------
        // 3. When getPosition() points after the second separator (after "foo.bar").
        //    Expected result: "foo.bar"
        // -----------------------------------------------------------------
        Mockito.doReturn(7).when(spy).getPosition(); // "foo.bar".length()
        assertEquals("When position is 7 the result should be \"foo.bar\"", "foo.bar", spy.getAllPreviousSegments());
    }
}
