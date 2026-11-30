package org.apache.camel;

/**
 * A stand-in for Camel 2's attachment type, which SAP's script API (Message, AttachmentWrapper)
 * refers to. Only the test classpath has it; the labs' scripts never use attachments.
 */
public interface Attachment {
}
