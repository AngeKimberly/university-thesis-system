package com.university.thesis.pattern;

import com.university.thesis.model.Thesis;

public class DraftState implements ThesisState {
    @Override
    public void next(Thesis thesis) {
        thesis.setStatus("PENDING");
    }

    @Override
    public void prev(Thesis thesis) {
        throw new IllegalStateException("Cannot move back from DRAFT (initial state).");
    }

    @Override
    public String name() {
        return "DRAFT";
    }
}
