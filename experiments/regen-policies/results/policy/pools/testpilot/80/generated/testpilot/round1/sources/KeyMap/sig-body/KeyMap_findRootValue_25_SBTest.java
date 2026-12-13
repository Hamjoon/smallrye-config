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
        // Arrange – a spy of KeyMap so we can stub the protected find method
        KeyMap<String> keyMap = Mockito.spy(new KeyMap<>());

        // Mock NameIterator – its behaviour is irrelevant because we stub find()
        NameIterator nameIter = Mockito.mock(NameIterator.class);

        // First scenario: find() returns a child map with a root value
        @SuppressWarnings("unchecked")
        KeyMap<String> childMap = (KeyMap<String>) Mockito.mock(KeyMap.class);
        Mockito.when(childMap.getRootValue()).thenReturn("found-value");
        Mockito.when(keyMap.find(Mockito.eq(nameIter), Mockito.any(StringBuilder.class)))
               .thenReturn(childMap);

        // Act
        String result = keyMap.findRootValue(nameIter);

        // Assert
        assertThat("When find() returns a map, findRootValue should return its root value",
                result, is("found-value"));

        // Second scenario: find() returns null → findRootValue should return null
        Mockito.when(keyMap.find(Mockito.eq(nameIter), Mockito.any(StringBuilder.class)))
               .thenReturn(null);

        // Act
        String nullResult = keyMap.findRootValue(nameIter);

        // Assert
        assertThat("When find() returns null, findRootValue should return null",
                nullResult, is(nullValue()));
    }
}
