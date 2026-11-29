package nye.valyis.progtech;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BookOrderManagerTest {

    private BookOrderManager manager;
    private Book sampleBook;

    @BeforeEach
    void setUp() {
        manager = new BookOrderManager();
        sampleBook = new Book("Java Programming", 100.0, 10);
        manager.addBookToInventory(sampleBook);
    }

    @AfterEach
    void tearDown() {
        manager = null;
        sampleBook = null;
    }

    @Test
    void testCalculateOrderTotalStandard() {
        double total = manager.calculateOrderTotal("Java Programming", 2);
        assertEquals(200.0, total, 0.001, "Total should be 200.0 without discount.");
    }

    @Test
    void testCalculateOrderTotalWithDiscount() {
        manager.setDiscountRate(0.1);
        double total = manager.calculateOrderTotal("Java Programming", 2);
        assertEquals(180.0, total, 0.001, "Total should be 180.0 with 10% discount.");
    }

    @Test
    void testCalculateOrderTotalNullTitleThrowsException() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            manager.calculateOrderTotal(null, 1);
        });
        assertEquals("Book title cannot be null or empty.", exception.getMessage());
    }

    @Test
    void testCalculateOrderTotalEmptyTitleThrowsException() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            manager.calculateOrderTotal("   ", 1);
        });
        assertEquals("Book title cannot be null or empty.", exception.getMessage());
    }

    @Test
    void testCalculateOrderTotalInvalidQuantityThrowsException() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            manager.calculateOrderTotal("Java Programming", 0);
        });
        assertEquals("Quantity must be greater than zero.", exception.getMessage());
    }

    @Test
    void testCalculateOrderTotalBookNotFoundThrowsException() {
        Exception exception = assertThrows(IllegalStateException.class, () -> {
            manager.calculateOrderTotal("Python Programming", 1);
        });
        assertEquals("Book not found in inventory.", exception.getMessage());
    }

    // ---------------------------------------------------------
    // HOMEWORK SECTION + FULL BRANCH COVERAGE TESTS
    // ---------------------------------------------------------

    @Test
    void testAddNullBookThrowsException() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            manager.addBookToInventory(null);
        });
        assertEquals("Book cannot be null.", exception.getMessage());
    }

    @Test
    void testSetInvalidDiscountRateThrowsException() {
        Exception lowEx = assertThrows(IllegalArgumentException.class, () -> {
            manager.setDiscountRate(-0.1);
        });
        assertEquals("Discount rate must be between 0.0 and 1.0.", lowEx.getMessage());

        Exception highEx = assertThrows(IllegalArgumentException.class, () -> {
            manager.setDiscountRate(1.1);
        });
        assertEquals("Discount rate must be between 0.0 and 1.0.", highEx.getMessage());
    }

    @Test
    void testCalculateOrderTotalInsufficientStock() {
        Exception exception = assertThrows(IllegalStateException.class, () -> {
            manager.calculateOrderTotal("Java Programming", 15);
        });
        assertEquals("Insufficient stock available.", exception.getMessage());
    }

    @Test
    void testProcessCheckoutSuccessAndStockReduction() {
        boolean result = manager.processCheckout("Java Programming", 3, true);
        assertTrue(result, "Checkout should succeed.");
        assertEquals(7, sampleBook.getStock(), "Stock should be reduced from 10 to 7.");
    }

    @Test
    void testProcessCheckoutInvalidInputsReturnFalse() {
        assertFalse(manager.processCheckout(null, 2, false));
        assertFalse(manager.processCheckout("Java Programming", 0, false));
    }

    @Test
    void testProcessCheckoutMatchesSecondBookInInventory() {
        Book secondBook = new Book("Clean Code", 50.0, 5);
        manager.addBookToInventory(secondBook);

        boolean result = manager.processCheckout("Clean Code", 2, false);
        assertTrue(result);
        assertEquals(3, secondBook.getStock());
    }
}