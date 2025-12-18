package com.university.thesis.pattern;

import com.university.thesis.model.Thesis;

public class PendingState implements ThesisState {
    @Override
    public void next(Thesis thesis) {
        thesis.setStatus("PUBLISHED");
    }

    @Override
    public void prev(Thesis thesis) {
        thesis.setStatus("DRAFT");
    }

    @Override
    public String name() {
        return "PENDING";
    }
}
