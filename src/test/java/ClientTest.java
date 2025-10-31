import org.example.Client;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ClientTest {

    @Test
    void testClientCreation() {
        Client client = new Client(1L, "Иванов Иван", 1234567890, "+79161234567");
        assertEquals("Иванов Иван", client.getFullName());
        assertEquals(1234567890, client.getPassportNumber());
    }

    @Test
    void testClientCreationWithValidData() {
        Client client = new Client(1L, "Иванов Иван", 1234567890, "+79161234567");
        assertEquals("+79161234567", client.getPhoneNumber());
        assertEquals(1234567890, client.getPassportNumber());
    }
}