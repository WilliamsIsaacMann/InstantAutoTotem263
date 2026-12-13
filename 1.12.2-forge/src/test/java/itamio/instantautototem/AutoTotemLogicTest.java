package itamio.instantautototem;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class AutoTotemLogicTest {
    @Test void lowHealthNeedsTotem() {
        assertTrue(AutoTotemLogic.needsTotem(5.0f, 20.0f));
        assertFalse(AutoTotemLogic.needsTotem(10.0f, 20.0f));
        assertTrue(AutoTotemLogic.needsTotem(2.0f, 4.0f));
    }
    @Test void findsFirstTotem() {
        assertEquals(2, AutoTotemLogic.firstTotemSlot(Arrays.asList("sword", "apple", "totem_of_undying", "totem_of_undying")));
        assertEquals(-1, AutoTotemLogic.firstTotemSlot(Arrays.asList("sword", "apple")));
    }
    @Test void keepsExistingOffhandTotem() {
        List<String> slots = Arrays.asList("sword", "totem_of_undying", "totem_of_undying");
        assertEquals(1, AutoTotemLogic.chooseOffhandSlot(slots, 1));
        assertEquals(1, AutoTotemLogic.chooseOffhandSlot(slots, -1));
    }
}
