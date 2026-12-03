package lab

import javax.xml.transform.stream.StreamSource

import net.sf.saxon.s9api.Processor
import net.sf.saxon.s9api.Serializer

/**
 * Runs an XSLT mapping of src/main/xslt/ on a message with Saxon-HE 9.9.1, the open-source edition
 * of the Saxon-EE 9.9.1 that SAP Cloud Integration's runtime reports.
 */
class Xslt {

    private static final Processor PROCESSOR = new Processor(false)

    /** The mapping's output for the message. */
    static String transform(File mapping, String message) {
        def transformer = PROCESSOR.newXsltCompiler().compile(new StreamSource(mapping)).load30()
        def out = new StringWriter()
        Serializer serializer = PROCESSOR.newSerializer(out)
        transformer.transform(new StreamSource(new StringReader(message)), serializer)
        return out.toString()
    }

    /** The mapping in src/main/xslt/ for a folder of messages: order-to-sales-order is OrderToSalesOrder.xsl. */
    static File mapping(String cases) {
        return new File("src/main/xslt/${cases.split('-').collect { it.capitalize() }.join()}.xsl")
    }

    /** XML with the white space between elements and the XML declaration left out, to compare. */
    static String normalised(String xml) {
        return xml.replaceFirst(/^\s*<\?xml[^>]*\?>/, '').replaceAll(/>\s+</, '><').trim()
    }
}
