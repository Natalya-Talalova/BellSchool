import org.example.Payment;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class PaymentTest {

    @Test
    void testPaymentCreation() {
        Payment p = new Payment(1, new BigDecimal("1000.50"), false);
        assertEquals(1, p.getPaymentsNumber());
        assertEquals(new BigDecimal("1000.50"), p.getAmount());
        assertFalse(p.isStatus());
    }

    @Test
    void testSetStatus() {
        Payment p = new Payment(1, BigDecimal.ZERO, false);
        p.setStatus(true);
        assertTrue(p.isStatus());
    }
}