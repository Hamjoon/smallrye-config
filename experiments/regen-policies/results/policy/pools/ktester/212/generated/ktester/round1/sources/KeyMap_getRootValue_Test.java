package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class KeyMap_getRootValue_Test {

    @Test
    void getRootValueWhenPresent() {
        // Arrange: create a map and store a root value at the top level
        KeyMap<String> root = new KeyMap<>();
        root.putRootValue("top");
        // Act: retrieve the root value via the method under test
        String result = root.getRootValue();
        // Assert
        assertEquals("top", result, "getRootValue should return the stored root value");
    }

    @Test
    void getRootValueWhenAbsent() {
        // Arrange: a fresh map with no root value set
        KeyMap<String> root = new KeyMap<>();
        // Act
        String result = root.getRootValue();
        // Assert
        assertNull(result, "getRootValue should return null when no root value has been set");
    }

    @Test
    void getRootValueOrDefaultWhenAbsent() {
        // Arrange
        KeyMap<String> root = new KeyMap<>();
        // Act
        String result = root.getRootValueOrDefault("default");
        // Assert
        assertEquals("default", result, "getRootValueOrDefault should return the supplied default when no root value exists");
    }

    @Test
    void getRootValueOrDefaultWhenPresent() {
        // Arrange
        KeyMap<String> root = new KeyMap<>();
        root.putRootValue("actual");
        // Act
        String result = root.getRootValueOrDefault("default");
        // Assert
        assertEquals("actual", result, "getRootValueOrDefault should return the actual root value when it is present, ignoring the default");
    }

    @Test
    void getRootValueOnChildNodeDoesNotInheritParentValue() {
        // Arrange: build a hierarchy where only the parent has a root value
        KeyMap<String> root = new KeyMap<>();
        root.putRootValue("parent");
        KeyMap<String> child = root.findOrAdd("child");
        // No root value set on child
        // Act
        String childResult = child.getRootValue();
        // Assert
        assertNull(childResult, "Child node should not inherit the parent's root value");
    }

    @Test
    void getRootValueOnChildNodeWhenItHasOwnValue() {
        // Arrange: build a hierarchy where both parent and child have root values
        KeyMap<String> root = new KeyMap<>();
        root.putRootValue("parent");
        KeyMap<String> child = root.findOrAdd("child");
        child.putRootValue("child");
        // Act
        String childResult = child.getRootValue();
        // Assert
        assertEquals("child", childResult, "Child node should return its own root value, not the parent's");
    }

    @Test
    void getRootValueAfterPutRootValue() {
        // Arrange
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("ROOT");
        // Act
        String value = map.getRootValue();
        // Assert
        assertEquals("ROOT", value, "After putRootValue(\"ROOT\"), getRootValue() must return \"ROOT\"");
    }

    @Test
    void getRootValueWhenRootIsExplicitlyNull() {
        // Arrange
        KeyMap<String> map = new KeyMap<>();
        // store a null root value
        map.putRootValue(null);
        // Act
        String value = map.getRootValue();
        // Assert
        assertNull(value, "Explicitly stored null root value should be returned as null");
        assertTrue(map.hasRootValue(), "hasRootValue() must be true even when the stored root value is null");
    }

    @Test
    void getRootValueAfterRemovalFallsBackToDefault() {
        // Arrange
        KeyMap<String> map = new KeyMap<>();
        // set an initial value
        map.putRootValue("SOME");
        // remove it
        map.removeRootValue();
        // Act
        String value = map.getRootValue();
        // Assert
        assertNull(value, "After removal of the root value, getRootValue() should return null (the default)");
    }

    @Test
    void overwriteNonNullRootValue() {
        // Arrange
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("FIRST");
        // Overwrite with a new non‑null value
        map.putRootValue("SECOND");
        // Act
        String value = map.getRootValue();
        // Assert
        assertEquals("SECOND", value, "The latest non‑null root value must be returned after overwrite");
    }

    @Test
    void overwriteNullRootWithNonNull() {
        // Arrange
        KeyMap<String> map = new KeyMap<>();
        // first store null
        map.putRootValue(null);
        // then a non‑null value
        map.putRootValue("NEW");
        // Act
        String value = map.getRootValue();
        // Assert
        assertEquals("NEW", value, "After overwriting a null root with a non‑null value, getRootValue() must return the new value");
    }

    @Test
    void reAddRootAfterRemoval() {
        // Arrange
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("A");
        // remove the first value
        map.removeRootValue();
        // add a new one
        map.putRootValue("B");
        // Act
        String value = map.getRootValue();
        // Assert
        assertEquals("B", value, "After removal and re‑adding, getRootValue() must return the newly added value");
    }

    @Test
    void getRootValueWithChildrenButNoRoot() {
        // Arrange: create a child on a fresh map (no root value)
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("child");
        // Act
        String value = map.getRootValue();
        // Assert
        assertNull(value, "Children should not affect root lookup; getRootValue() must still be null");
    }

    @Test
    void getRootValueRootPresentWithChildren() {
        // Arrange
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("ROOT");
        // add a child after root is set
        map.findOrAdd("child");
        // Act
        String value = map.getRootValue();
        // Assert
        assertEquals("ROOT", value, "Root value must remain accessible even after children are added");
    }

    @Test
    void mutableObjectReferenceIsPreserved() {
        // Arrange: store a mutable object as the root value
        StringBuilder mutable = new StringBuilder("X");
        KeyMap<StringBuilder> map = new KeyMap<>();
        map.putRootValue(mutable);
        // Act: retrieve and mutate the object
        StringBuilder retrieved = map.getRootValue();
        assertSame(mutable, retrieved, "The same instance must be returned (reference equality)");
        retrieved.append("-modified");
        // Act again: fetch the value a second time
        StringBuilder secondFetch = map.getRootValue();
        // Assert: modifications are visible, proving reference preservation
        assertSame(mutable, secondFetch, "Subsequent calls must return the same mutated instance");
        assertEquals("X-modified", secondFetch.toString(), "Changes to the retrieved mutable object must be reflected in later calls");
    }

    @Test
    void getRootValueHasNoSideEffectOnMapSize() {
        // Arrange: map with a root value and a child
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("root");
        map.findOrAdd("child");
        int sizeBefore = map.size();
        // Act: invoke getRootValue()
        map.getRootValue();
        // Assert: size unchanged
        int sizeAfter = map.size();
        assertEquals(sizeBefore, sizeAfter, "Calling getRootValue() must not modify the map's size (no side‑effects)");
    }

    @Test
    void getRootValueHasNoSideEffectOnMapSizeWhenNoRoot() {
        // Arrange: map without a root value but with a child
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("child");
        int sizeBefore = map.size();
        // Act
        map.getRootValue();
        // Assert
        int sizeAfter = map.size();
        assertEquals(sizeBefore, sizeAfter, "Calling getRootValue() on a map without a root must also leave the size unchanged");
    }
}