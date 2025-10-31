import org.example.Car;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class CarTest {

    @Test
    void testCarCreation() {
        Car car = new Car("VIN123456789ABCDE", "Toyota", "Camry", 2023, new BigDecimal("3500000"), true);
        assertEquals("Toyota", car.getBrand());
        assertTrue(car.getStatus());
    }

    @Test
    void testSetStatus() {
        Car car = new Car("VIN123456789ABCDE", "Toyota", "Camry", 2023, new BigDecimal("3500000"), true);
        car.setStatus(false);
        assertFalse(car.getStatus());
    }

    @Test
    void testToString() {
        Car car = new Car("VIN123456789ABCDE", "Toyota", "Camry", 2023, new BigDecimal("3500000"), true);
        String str = car.toString();
        assertTrue(str.contains("Toyota"));
        assertTrue(str.contains("Camry"));
        assertTrue(str.contains("2023"));
    }
}