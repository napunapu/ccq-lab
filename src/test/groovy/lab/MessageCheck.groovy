package lab

import groovy.json.JsonSlurper
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.condition.EnabledIfSystemProperty

/**
 * The lab's message check (./check-messages <script or mapping>): runs a script, or an XSLT
 * mapping of src/main/xslt/, on each prepared message in messages/<name>/ and compares its output
 * with the expected output that a person wrote in <message>.expected. Writes its report to
 * target/lab-check.txt; the test itself never fails.
 */
class MessageCheck {

    @Test
    @EnabledIfSystemProperty(named = 'lab.cases', matches = '.+')
    void check() {
        String cases = System.getProperty('lab.cases')
        def report = new File('target/lab-check.txt')
        report.parentFile.mkdirs()
        report.text = run(cases).join('\n') + '\n'
    }

    static List<String> run(String cases) {
        def dir = new File("messages/${cases}")
        def scriptFile = new File("src/main/groovy/${cases.split('-').collect { it.capitalize() }.join()}.groovy")
        def mappingFile = Xslt.mapping(cases)
        if (!dir.isDirectory() || !(scriptFile.isFile() || mappingFile.isFile())) {
            return ["No messages, script or mapping for \"${cases}\".".toString(), 'RESULT fail']
        }
        def inputs = dir.listFiles().findAll { it.name ==~ /.+\.(xml|json)/ }.sort { it.name }
        def lines = []
        int asExpected = 0
        for (input in inputs) {
            String name = input.name.replaceAll(/\.(xml|json)$/, '')
            def expectedFile = new File(dir, "${name}.expected")
            if (!expectedFile.isFile() || !expectedFile.text.trim()) {
                lines << "${name}: no expected output yet; write it in messages/${cases}/${name}.expected first".toString()
                continue
            }
            def differences
            if (mappingFile.isFile()) {
                try {
                    differences = compareXml(Xslt.transform(mappingFile, input.text), expectedFile.text)
                } catch (Throwable e) {
                    differences = ["the mapping failed: ${e.class.simpleName}: ${e.message}".toString()]
                }
            } else {
                try {
                    def script = new GroovyShell(new Binding()).parse(scriptFile)
                    differences = compare(cases, run(cases, script, input), expectedFile.text.trim())
                } catch (Throwable e) {
                    differences = ["the script failed: ${e.class.simpleName}: ${e.message}".toString()]
                }
            }
            if (differences) {
                differences.each { lines << "${name}: ${it}".toString() }
            } else {
                asExpected++
            }
        }
        lines << "${asExpected} of ${inputs.size()} messages as expected".toString()
        lines << (asExpected == inputs.size() ? 'RESULT ok' : 'RESULT fail')
        return lines
    }

    /** The script's output as the expected outputs state it. */
    static String run(String cases, def script, File input) {
        switch (cases) {
            case 'validate-customer-request':
                try {
                    script.processData(LabMessage.create(input.text))
                    return 'ACCEPTED'
                } catch (Exception e) {
                    return "REJECTED: ${e.message}".toString()
                }
            case 'build-error-response':
                def given = new JsonSlurper().parseText(input.text)
                def exception = exceptionOf(given.exception)
                def message = LabMessage.create('', given.headers ?: [:], [CamelExceptionCaught: exception])
                script.processData(message)
                return "status ${message.getHeaders()['CamelHttpResponseCode']}\n${message.getBody(String)}".toString()
            default:
                def message = LabMessage.create(input.text)
                script.processData(message)
                return String.valueOf(message.getHeaders()['OrderPriority'])
        }
    }

    static Exception exceptionOf(Map given) {
        switch (given.kind) {
            case 'validation': return new IllegalArgumentException(given.message as String)
            case 'timeout': return new SocketTimeoutException(given.message as String)
            default: return new ConnectException(given.message as String)
        }
    }

    /** A mapping's output against the expected XML, white space between elements aside. */
    static List<String> compareXml(String actual, String expected) {
        String got = Xslt.normalised(actual)
        String want = Xslt.normalised(expected)
        if (got == want) {
            return []
        }
        int at = (0..<Math.min(got.length(), want.length())).find { got[it] != want[it] } ?: Math.min(got.length(), want.length())
        int from = Math.max(0, at - 30)
        return ["differs from the expected output at: expected …${want.substring(from, Math.min(want.length(), at + 40))}…, got …${got.substring(from, Math.min(got.length(), at + 40))}…".toString()]
    }

    static List<String> compare(String cases, String actual, String expected) {
        if (cases != 'build-error-response') {
            return actual == expected ? [] : ["expected ${expected}, got ${actual}".toString()]
        }
        def (expectedStatus, expectedBody) = split(expected)
        def (actualStatus, actualBody) = split(actual)
        def differences = []
        if (expectedStatus != actualStatus) {
            differences << "expected ${expectedStatus}, got ${actualStatus}".toString()
        }
        def want = parse(expectedBody)
        def got = parse(actualBody)
        if (!(want instanceof Map)) {
            differences << 'the expected body is not a JSON object; write it after the status line'
        } else if (!(got instanceof Map)) {
            differences << "the body is not a JSON object: ${actualBody.take(60)}".toString()
        } else {
            want.each { key, value ->
                if (!got.containsKey(key)) {
                    differences << "the body lacks ${key}".toString()
                } else if (got[key] != value) {
                    differences << "the body's ${key}: expected \"${value}\", got \"${got[key]}\"".toString()
                }
            }
        }
        return differences
    }

    private static List<String> split(String output) {
        def lines = output.readLines()
        return [lines ? lines[0].trim() : '', lines.size() > 1 ? lines[1..-1].join('\n').trim() : '']
    }

    private static Object parse(String json) {
        try {
            return json ? new JsonSlurper().parseText(json) : null
        } catch (Exception ignored) {
            return null
        }
    }
}
