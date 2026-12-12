package dio.budgeting.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TransactionTest {

    @Test
    void shouldRejectBlankDescription() {
        assertThrows(IllegalArgumentException.class,
                () -> new Transaction("   ", 1000, Category.GROCERIES));
    }

    @Test
    void shouldRejectNullDescription() {
        assertThrows(IllegalArgumentException.class,
                () -> new Transaction(null, 1000, Category.GROCERIES));
    }

    @Test
    void shouldRejectZeroAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> new Transaction("Lunch", 0, Category.GROCERIES));
    }

    @Test
    void shouldRejectNegativeAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> new Transaction("Lunch", -5, Category.GROCERIES));
    }

    @Test
    void shouldRejectNullCategory() {
        assertThrows(IllegalArgumentException.class,
                () -> new Transaction("Lunch", 1000, null));
    }

    @Test
    void shouldAcceptValidTransaction() {
        assertDoesNotThrow(() -> new Transaction("Lunch", 1000, Category.GROCERIES));
    }
}