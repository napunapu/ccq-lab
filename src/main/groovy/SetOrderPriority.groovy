import com.sap.gateway.ip.core.customdev.util.Message

/*
 * Kestrel Wholesale, order replication: marks large orders for the
 * warehouse's priority queue. Sets the header OrderPriority to HIGH for
 * orders of 5,000 EUR or more, otherwise NORMAL.
 */
def Message processData(Message message) {
    def order = new XmlSlurper().parseText(message.getBody(String))
    def amount = new BigDecimal(order.Amount.text())
    message.setHeader('OrderPriority', amount >= 5000 ? 'HIGH' : 'NORMAL')
    return message
}
