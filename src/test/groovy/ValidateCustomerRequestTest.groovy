import com.sap.gateway.ip.core.customdev.util.Message
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension

import static org.mockito.Mockito.verify
import static org.mockito.Mockito.when

@ExtendWith(MockitoExtension.class)
class ValidateCustomerRequestTest {

    @Mock
    private Message message

    private def script

    @BeforeEach
    void setUp() {
        script = new GroovyShell(new Binding()).parse(new File('src/main/groovy/ValidateCustomerRequest.groovy'))
    }

    @Test
    @DisplayName('passes the customer id on')
    void passesCustomerId() {
        when(message.getBody(String)).thenReturn('<CustomerRequest><customerId>K-1001</customerId><type>address-change</type></CustomerRequest>')
        script.processData(message)
        verify(message).setProperty('CustomerId', 'K-1001')
    }
}
