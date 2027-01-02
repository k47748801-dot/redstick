package com.example.eraser;

/** Добавляется мобам через mixin: насколько стёрта текстура (0–16). */
public interface Erasable {
    int eraser$getStage();
    void eraser$setStage(int stage);
    /** Стереть ещё немного; false — если нечего или слишком часто. */
    boolean eraser$wipe();
}
