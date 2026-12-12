package org.commonmods.f2snips;

import com.mojang.blaze3d.platform.InputConstants;

final class GalleryShortcut {
    private GalleryShortcut() {}

    static boolean matches(int configured, int key, int action, int modifiers) {
        // SDL carries separate bits for the left and right side of each modifier.
        return configured > 0 && key > 0 && action == InputConstants.PRESS
                && (modifiers & InputConstants.MOD_CONTROL) != 0
                && (modifiers & InputConstants.MOD_SHIFT) != 0
                && (modifiers & (InputConstants.MOD_ALT | InputConstants.MOD_SUPER)) == 0
                && key == scancode(configured);
    }

    // Preserve the numeric key values stored by the older GLFW clients.
    private static int scancode(int key) {
        if (key >= 'A' && key <= 'Z') return InputConstants.KEY_A + key - 'A';
        if (key >= '1' && key <= '9') return InputConstants.KEY_1 + key - '1';
        if (key >= 290 && key <= 301) return InputConstants.KEY_F1 + key - 290;
        if (key >= 302 && key <= 313) return InputConstants.KEY_F13 + key - 302;
        if (key >= 321 && key <= 329) return InputConstants.KEY_NUMPAD1 + key - 321;
        return switch (key) {
            case '0' -> InputConstants.KEY_0;
            case ' ' -> InputConstants.KEY_SPACE;
            case 39 -> InputConstants.KEY_APOSTROPHE;
            case ',' -> InputConstants.KEY_COMMA;
            case '-' -> InputConstants.KEY_MINUS;
            case '.' -> InputConstants.KEY_PERIOD;
            case '/' -> InputConstants.KEY_SLASH;
            case ';' -> InputConstants.KEY_SEMICOLON;
            case '=' -> InputConstants.KEY_EQUALS;
            case '[' -> InputConstants.KEY_LBRACKET;
            case 92 -> InputConstants.KEY_BACKSLASH;
            case ']' -> InputConstants.KEY_RBRACKET;
            case 96 -> InputConstants.KEY_GRAVE;
            case 256 -> InputConstants.KEY_ESCAPE;
            case 257 -> InputConstants.KEY_RETURN;
            case 258 -> InputConstants.KEY_TAB;
            case 259 -> InputConstants.KEY_BACKSPACE;
            case 260 -> InputConstants.KEY_INSERT;
            case 261 -> InputConstants.KEY_DELETE;
            case 262 -> InputConstants.KEY_RIGHT;
            case 263 -> InputConstants.KEY_LEFT;
            case 264 -> InputConstants.KEY_DOWN;
            case 265 -> InputConstants.KEY_UP;
            case 266 -> InputConstants.KEY_PAGEUP;
            case 267 -> InputConstants.KEY_PAGEDOWN;
            case 268 -> InputConstants.KEY_HOME;
            case 269 -> InputConstants.KEY_END;
            case 280 -> InputConstants.KEY_CAPSLOCK;
            case 281 -> InputConstants.KEY_SCROLLLOCK;
            case 282 -> InputConstants.KEY_NUMLOCK;
            case 283 -> InputConstants.KEY_PRINTSCREEN;
            case 284 -> InputConstants.KEY_PAUSE;
            case 320 -> InputConstants.KEY_NUMPAD0;
            case 332 -> InputConstants.KEY_MULTIPLY;
            case 334 -> InputConstants.KEY_ADD;
            case 335 -> InputConstants.KEY_NUMPADENTER;
            case 336 -> InputConstants.KEY_NUMPADEQUALS;
            default -> -1;
        };
    }
}
