---
title: "Kestrel Wholesale: invoice interface"
subtitle: "Functional specification, version 0.9 (synthetic, for the course's labs)"
---

# 1. Purpose

Kestrel Wholesale sends its customer invoices from the ERP to the
e-invoicing operator through SAP Cloud Integration. This document
describes the interface for the integration team.

# 2. Scope

In scope: sales invoices and credit notes to business customers. Out of
scope: invoices to consumers, which are printed, and payment
reminders.

# 3. Data

Each invoice has:

- invoice number, unique in the ERP
- invoice date and due date, both as `YYYY-MM-DD`
- the customer's business id and the operator's e-invoice address
- invoice lines: product code, quantity, unit price and VAT rate
- total amount without VAT, VAT amount and total with VAT, in EUR

# 4. Processing

1. The ERP sends invoices in batches every hour, as XML.
2. The flow splits a batch into single invoices.
3. Each invoice is mapped to the operator's format and sent.
4. The operator answers with an acknowledgement per invoice.
5. Invoices the operator rejects are reported to the finance team by
   email, once per batch.

Credit notes are sent as invoices with negative amounts; whether the
operator accepts this is still to be confirmed.

# 5. Example message

An invoice as the ERP sends it:

```xml
<Invoice>
  <Number>INV-2026-004811</Number>
  <InvoiceDate>14.11.2026</InvoiceDate>
  <DueDate>28.11.2026</DueDate>
  <Customer businessId="1234567-8" eInvoiceAddress="003712345678"/>
  <Line product="KW-1001" quantity="12" unitPrice="15.90" vatRate="25.5"/>
  <TotalWithoutVat>190.80</TotalWithoutVat>
  <Vat>48.65</Vat>
  <Total>239.45</Total>
</Invoice>
```

# 6. Volumes and timing

About 1,200 invoices a day, most of them between 16:00 and 18:00. An
invoice must reach the operator within two hours of leaving the ERP.
