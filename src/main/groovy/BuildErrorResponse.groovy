import com.sap.gateway.ip.core.customdev.util.Message

/*
 * Kestrel Wholesale, order service: the response to the caller when the
 * flow fails, from the exception that Camel caught.
 */
def Message processData(Message message) {
    def exception = message.getProperty('CamelExceptionCaught')
    message.setHeader('CamelHttpResponseCode', 500)
    message.setHeader('Content-Type', 'text/plain')
    message.setBody("Order service error: ${exception?.message}".toString())
    return message
}
