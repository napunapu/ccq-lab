import com.sap.gateway.ip.core.customdev.util.Message

/*
 * Kestrel Wholesale, customer requests: reads the request and passes the
 * customer's id on to the next step as the property CustomerId.
 */
def Message processData(Message message) {
    def request = new XmlSlurper().parseText(message.getBody(String))
    message.setProperty('CustomerId', request.customerId.text())
    return message
}
