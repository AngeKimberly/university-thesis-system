package com.university.thesis.pattern;

import com.university.thesis.model.Thesis;

/**
 * State interface for the Thesis workflow (Draft -> Pending -> Published).
 */
public interface ThesisState {
    void next(Thesis thesis);
    void prev(Thesis thesis);
    String name();
}
