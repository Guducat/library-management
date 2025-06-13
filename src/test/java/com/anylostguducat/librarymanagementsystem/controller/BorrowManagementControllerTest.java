package com.anylostguducat.librarymanagementsystem.controller;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BorrowManagementControllerTest {

    @Test
    void getEffectiveStatus_defaultsToCurrent_whenNull() {
        assertEquals("current", BorrowManagementController.getEffectiveStatus(null));
    }

    @Test
    void getEffectiveStatus_defaultsToCurrent_whenBlank() {
        assertEquals("current", BorrowManagementController.getEffectiveStatus("   "));
    }

    @Test
    void getEffectiveStatus_preservesKnownValues() {
        assertEquals("current", BorrowManagementController.getEffectiveStatus("current"));
        assertEquals("history", BorrowManagementController.getEffectiveStatus("history"));
        assertEquals("reservation", BorrowManagementController.getEffectiveStatus("reservation"));
        assertEquals("overdue", BorrowManagementController.getEffectiveStatus("overdue"));
    }
}

