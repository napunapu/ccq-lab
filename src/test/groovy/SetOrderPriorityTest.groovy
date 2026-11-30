import com.sap.gateway.ip.core.customdev.util.Message
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension

import static org.mockito.Mockito.verify
import static org.mockito.Mockito.when

@ExtendWith(MockitoExtension.class)
class SetOrderPriorityTest {

    @Mock
    private Message message

    private def script

    @BeforeEach
    void setUp() {
        script = new GroovyShell(new Binding()).parse(new File('src/main/groovy/SetOrderPriority.groovy'))
    }

    @ParameterizedTest(name = '{0} EUR is {1}')
    @DisplayName('sets the priority by the order amount')
    @CsvSource(['1000.00, NORMAL', '4999.99, NORMAL', '5000.00, HIGH', '15000.00, HIGH'])
    void setsPriority(String amount, String priority) {
        when(message.getBody(String)).thenReturn("<Order><OrderId>T-1</OrderId><Amount currency=\"EUR\">${amount}</Amount></Order>".toString())
        script.processData(message)
        verify(message).setHeader('OrderPriority', priority)
    }
}
