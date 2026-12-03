# Kestrel Wholesale: sales order import

Synthetic; for the course's labs.

## 1. Purpose

How the order export (`schemas/order.xsd`) is mapped to the ERP's sales
order import. The mapping is `src/main/xslt/OrderToSalesOrder.xsl`.

## 2. Fields

| ERP field | From the order | Rule |
| :- | :- | :- |
| `ExternalReference` | `OrderId` | As it is |
| `DocumentDate` | `OrderDate` | `YYYYMMDD` |
| `SoldTo` | `Customer/CustomerId` | As it is |
| `NetValue` | `Amount` | Two decimals; `currency` as it is |
| `HeaderText` | `Note` | The first 40 characters; left out without a note |
| `PaymentMethod` | `Payment/Method` | Section 3; left out without a payment |

The ERP takes the customer's name, e-mail address and phone number
from its own customer master, so the mapping leaves them out.

## 3. Payment methods

| `Payment/Method` | `PaymentMethod` |
| :- | :- |
| `invoice` | `INV` |
| `card` | `CRD` |

Any other method fails the mapping, so that the order is not imported
with a wrong payment method.

The ERP keeps bank details in its customer master. An IBAN in the order
is never sent on.

## 4. Status

The mapping does not yet write `PaymentMethod` (section 3).
