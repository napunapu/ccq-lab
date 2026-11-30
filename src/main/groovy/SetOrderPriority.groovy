import com.sap.gateway.ip.core.customdev.util.Message

/*
 * Kestrel Wholesale, order replication: marks large orders for the
 * warehouse's priority queue. Sets the header OrderPriority to HIGH for
 * orders at or above the limit, otherwise NORMAL. The limit comes from the
 * property HighPriorityLimit, so that it can be externalised; by default
 * it is 10,000 EUR.
 */
def Message processData(Message message) {
    def order = new XmlSlurper().parseText(message.getBody(String))
    def amount = order.Amount.text()
    def limit = message.getProperty('HighPriorityLimit') ?: '10000'
    message.setHeader('OrderPriority', amount >= limit ? 'HIGH' : 'NORMAL')
    return message
}
