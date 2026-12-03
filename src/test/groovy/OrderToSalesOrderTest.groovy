import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse

import lab.Xslt
import org.junit.jupiter.api.Test

class OrderToSalesOrderTest {

    static final File MAPPING = new File('src/main/xslt/OrderToSalesOrder.xsl')

    static def salesOrder(String order) {
        new XmlSlurper().parseText(Xslt.transform(MAPPING, order)).SalesOrder
    }

    static String order(String extra = '', String amount = '1000.00') {
        """<Order>
             <OrderId>T-1</OrderId>
             <OrderDate>2026-11-02</OrderDate>
             <Customer><CustomerId>T-100</CustomerId><Name>Test</Name><Email>t@kestrel.example</Email></Customer>
             <Amount currency="EUR">${amount}</Amount>
             ${extra}
           </Order>"""
    }

    @Test
    void theDateIsWrittenAsYearMonthDay() {
        assertEquals('20261102', salesOrder(order()).DocumentDate.text())
    }

    @Test
    void theAmountKeepsTwoDecimals() {
        assertEquals('2499.50', salesOrder(order('', '2499.5')).NetValue.text())
        assertEquals('EUR', salesOrder(order()).NetValue.@currency.text())
    }

    @Test
    void aNoteIsCutToFortyCharacters() {
        def text = salesOrder(order('<Note>Deliver to loading dock 3, behind the main warehouse</Note>')).HeaderText.text()
        assertEquals(40, text.length())
    }

    @Test
    void anOrderWithoutANoteHasNoHeaderText() {
        assertFalse(salesOrder(order()).HeaderText.size() > 0)
    }
}
