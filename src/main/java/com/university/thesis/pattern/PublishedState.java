package com.university.thesis.pattern;

import com.university.thesis.model.Thesis;

public class PublishedState implements ThesisState {
    @Override
    public void next(Thesis thesis) {
        throw new IllegalStateException("Cannot move forward from PUBLISHED (final state).");
    }

    @Override
    public void prev(Thesis thesis) {
        thesis.setStatus("PENDING");
    }

    @Override
    public String name() {
        return "PUBLISHED";
    }
}
