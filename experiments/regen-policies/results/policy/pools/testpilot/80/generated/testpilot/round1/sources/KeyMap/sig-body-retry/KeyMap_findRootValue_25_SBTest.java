package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link KeyMap#findRootValue(NameIterator)}.
 */
public class KeyMap_findRootValue_25_SBTest {

    @Test
    public void testFindRootValue() {
        // -----------------------------------------------------------------
        // Arrange – a spy of KeyMap so we can stub the protected find method
        // -----------------------------------------------------------------
        KeyMap<String> keyMap = Mockito.spy(new KeyMap<>());

        // Use a real NameIterator (the actual iteration is irrelevant for the test)
        NameIterator nameIter = NameIterator.of("any-key");

        // -----------------------------------------------------------------
        // First scenario: find() returns a child map that has a root value
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        KeyMap<String> childMap = (KeyMap<String>) Mockito.mock(KeyMap.class);
        Mockito.when(childMap.getRootValue()).thenReturn("found-value");

        // Stub the protected find method – use doReturn to avoid calling the real method
        Mockito.doReturn(childMap)
               .when(keyMap)
               .find(Mockito.eq(nameIter), Mockito.any(StringBuilder.class));

        // Act
        String result = keyMap.findRootValue(nameIter);

        // Assert
        assertThat("When find() returns a map, findRootValue should return its root value",
                result, is("found-value"));

        // -----------------------------------------------------------------
        // Second scenario: find() returns null → findRootValue should return null
        // -----------------------------------------------------------------
        Mockito.doReturn(null)
               .when(keyMap)
               .find(Mockito.eq(nameIter), Mockito.any(StringBuilder.class));

        // Act
        String nullResult = keyMap.findRootValue(nameIter);

        // Assert
        assertThat("When find() returns null, findRootValue should return null",
                nullResult, is(nullValue()));
    }
}
