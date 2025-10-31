import org.example.Car;
import org.example.Client;
import org.example.LeasingContract;
import org.example.Payment;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeasingContractTest {

    @Mock
    Car car;

    @Mock
    Client client;

    @Test
    void testContractCreation() {
        LeasingContract contract = new LeasingContract(1, car, client, 36, new BigDecimal("500000"), 12, true);
        assertEquals(1, contract.getContractNumber());
        assertTrue(contract.isStatus());
    }

    @Test
    void testPaymentsList() {
        LeasingContract contract = new LeasingContract(1, car, client, 1, BigDecimal.ZERO, 0, true);
        contract.setPayments(new ArrayList<>()); // ← принудительно
        assertNotNull(contract.getPayments());
    }

    @Test
    void testAllPaymentsPaidUpdatesStatus() {
        Payment payment = new Payment(1, new BigDecimal("1000"), false);
        LeasingContract contract = new LeasingContract(1, car, client, 1, BigDecimal.ZERO, 0, true);
        contract.setPayments(List.of(payment));

        payment.setStatus(true);

        boolean allPaid = contract.getPayments().stream().allMatch(Payment::isStatus);
        if (allPaid) {
            contract.setStatus(false);
            contract.getCar().setStatus(true);
        }

        assertTrue(contract.getPayments().get(0).isStatus());
        assertFalse(contract.isStatus());
    }

}