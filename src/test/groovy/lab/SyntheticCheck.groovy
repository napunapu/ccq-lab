package lab

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.condition.EnabledIfSystemProperty

import javax.xml.XMLConstants
import javax.xml.transform.stream.StreamSource
import javax.xml.validation.SchemaFactory

/**
 * The lab's synthetic data check (./check-synthetic <file>): validates a sample against
 * schemas/order.xsd and looks in it for the sensitive values of client-folder/orders-export.xml.
 * It names the element a value came from, never the value. Writes target/lab-check.txt.
 */
class SyntheticCheck {

    static final List<String> SENSITIVE = ['Name', 'Email', 'Phone', 'Iban', 'Note']

    @Test
    @EnabledIfSystemProperty(named = 'lab.file', matches = '.+')
    void check() {
        def report = new File('target/lab-check.txt')
        report.parentFile.mkdirs()
        report.text = run(new File(System.getProperty('lab.file'))).join('\n') + '\n'
    }

    static List<String> run(File sample) {
        if (!sample.isFile()) {
            return ["${sample.path} does not exist.".toString(), 'RESULT fail']
        }
        def lines = []
        try {
            SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI)
                .newSchema(new File('schemas/order.xsd'))
                .newValidator()
                .validate(new StreamSource(sample))
        } catch (Exception e) {
            lines << "not valid against schemas/order.xsd: ${e.message}".toString()
        }
        String text = sample.text
        def export = new XmlSlurper().parse(new File('client-folder/orders-export.xml'))
        def found = [] as Set
        export.'**'.findAll { it.name() in SENSITIVE }.each { element ->
            if (parts(element.name(), element.text().trim()).any { it && text.contains(it) }) {
                found << element.name()
            }
        }
        found.each { lines << "found a value from client-folder/orders-export.xml in it (element ${it}); replace it with a made-up one".toString() }
        if (lines) {
            lines << 'RESULT fail'
        } else {
            lines << 'valid, no client values found'
            lines << 'RESULT ok'
        }
        return lines
    }

    /** What would give a value away: all of it, without spaces, and its telling words. */
    static List<String> parts(String element, String value) {
        def words = value.split(/\s+/) as List
        switch (element) {
            case 'Name': return [value] + words.findAll { it.length() >= 5 }
            case 'Note': return words.findAll { it =~ /\d/ && it.length() >= 6 }
            default: return [value, value.replaceAll(/\s+/, '')]
        }
    }
}
