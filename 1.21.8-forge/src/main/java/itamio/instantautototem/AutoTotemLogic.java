package itamio.instantautototem;

import java.util.List;

/** Pure offhand-totem selection rules. No Minecraft classes, no chat side effects. */
public final class AutoTotemLogic {
    private AutoTotemLogic() {}
    public static final float SAFE_HEALTH = 6.0f;

    public static boolean needsTotem(float health, float maxHealth) {
        return health <= Math.min(SAFE_HEALTH, maxHealth);
    }

    public static int firstTotemSlot(List<String> slots) {
        for (int i = 0; i < slots.size(); i++) {
            if ("totem_of_undying".equals(slots.get(i))) return i;
        }
        return -1;
    }

    public static int chooseOffhandSlot(List<String> slots, int currentOffhand) {
        if (currentOffhand >= 0 && currentOffhand < slots.size()
                && "totem_of_undying".equals(slots.get(currentOffhand))) return currentOffhand;
        return firstTotemSlot(slots);
    }
}
