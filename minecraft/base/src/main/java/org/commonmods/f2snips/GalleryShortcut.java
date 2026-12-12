package org.commonmods.f2snips;

import org.lwjgl.glfw.GLFW;

final class GalleryShortcut {
    private GalleryShortcut() {}

    static boolean matches(int configured, int key, int action, int modifiers) {
        int chord = GLFW.GLFW_MOD_CONTROL | GLFW.GLFW_MOD_SHIFT;
        return key > 0 && key == configured && action == GLFW.GLFW_PRESS
                && (modifiers & (chord | GLFW.GLFW_MOD_ALT | GLFW.GLFW_MOD_SUPER)) == chord;
    }
}
