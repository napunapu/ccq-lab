import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonOutput

/*
 * Kestrel Wholesale, order service: the response to the caller when the
 * flow fails, from the exception that Camel caught, as a JSON body that
 * says what kind of error it was.
 */
def Message processData(Message message) {
    def exception = message.getProperty('CamelExceptionCaught')
    def kind = exception instanceof IllegalArgumentException ? 'validation' : 'backend'
    message.setHeader('CamelHttpResponseCode', 500)
    message.setHeader('Content-Type', 'application/json')
    message.setBody(JsonOutput.toJson([error: kind, message: exception?.message]))
    return message
}
