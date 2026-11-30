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
class BuildErrorResponseTest {

    @Mock
    private Message message

    private def script

    @BeforeEach
    void setUp() {
        script = new GroovyShell(new Binding()).parse(new File('src/main/groovy/BuildErrorResponse.groovy'))
    }

    @Test
    @DisplayName('returns the error text with status 500')
    void returnsErrorText() {
        when(message.getProperty('CamelExceptionCaught')).thenReturn(new IOException('ERP not reachable'))
        script.processData(message)
        verify(message).setHeader('CamelHttpResponseCode', 500)
        verify(message).setBody('Order service error: ERP not reachable')
    }
}
