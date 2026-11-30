package org.apache.camel.impl;

import javax.activation.DataHandler;
import javax.activation.DataSource;

import org.apache.camel.Attachment;

/** A stand-in for Camel 2's DefaultAttachment, the superclass of SAP's AttachmentWrapper; tests only. */
public class DefaultAttachment implements Attachment {

    private final DataHandler dataHandler;

    public DefaultAttachment(DataHandler dataHandler) {
        this.dataHandler = dataHandler;
    }

    public DefaultAttachment(DataSource dataSource) {
        this(new DataHandler(dataSource));
    }

    public DataHandler getDataHandler() {
        return dataHandler;
    }
}
