package lab

import com.sap.gateway.ip.core.customdev.util.Message

/** A message in memory for the lab's checks: body, headers and properties, as a script sees them. */
class LabMessage {

    static Message create(Object body, Map headers = [:], Map properties = [:]) {
        def state = [body: body, headers: new LinkedHashMap(headers), properties: new LinkedHashMap(properties)]
        return [
            getBody      : { Class type = null -> type == String ? state.body?.toString() : state.body },
            setBody      : { Object value -> state.body = value },
            getHeaders   : { -> state.headers },
            getHeader    : { String name, Class type = null -> state.headers[name] },
            setHeader    : { String name, Object value -> state.headers[name] = value },
            setHeaders   : { Map values -> state.headers = new LinkedHashMap(values) },
            getProperties: { -> state.properties },
            getProperty  : { String name -> state.properties[name] },
            setProperty  : { String name, Object value -> state.properties[name] = value },
            setProperties: { Map values -> state.properties = new LinkedHashMap(values) },
        ] as Message
    }
}
