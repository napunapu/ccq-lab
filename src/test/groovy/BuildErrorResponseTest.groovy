import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource
import org.mockito.ArgumentCaptor
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension

import static org.junit.jupiter.api.Assertions.assertEquals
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

    static List<Exception> errors() {
        [new IllegalArgumentException('customerId missing'),
         new SocketTimeoutException('ERP did not answer in 30 s'),
         new ConnectException('ERP not reachable')]
    }

    @ParameterizedTest(name = '{0}')
    @MethodSource('errors')
    @DisplayName('returns the exception\'s message in a JSON body')
    void returnsMessage(Exception exception) {
        when(message.getProperty('CamelExceptionCaught')).thenReturn(exception)
        script.processData(message)
        ArgumentCaptor<Object> body = ArgumentCaptor.forClass(Object)
        verify(message).setBody(body.capture())
        assertEquals(exception.message, new JsonSlurper().parseText(body.value as String).message)
    }
}
