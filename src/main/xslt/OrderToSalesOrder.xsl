<?xml version="1.0" encoding="UTF-8"?>
<!-- Kestrel Wholesale's order export (schemas/order.xsd) to the sales
     order import of its ERP: one SalesOrder per Order. Synthetic. -->
<xsl:stylesheet version="3.0"
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns:xs="http://www.w3.org/2001/XMLSchema"
    exclude-result-prefixes="xs">

  <xsl:output method="xml" indent="yes"/>

  <xsl:template match="/">
    <SalesOrders>
      <xsl:apply-templates select="//Order"/>
    </SalesOrders>
  </xsl:template>

  <xsl:template match="Order">
    <SalesOrder>
      <ExternalReference>
        <xsl:value-of select="OrderId"/>
      </ExternalReference>
      <!-- The ERP takes dates as YYYYMMDD -->
      <DocumentDate>
        <xsl:value-of select="format-date(xs:date(OrderDate), '[Y0001][M01][D01]')"/>
      </DocumentDate>
      <SoldTo>
        <xsl:value-of select="Customer/CustomerId"/>
      </SoldTo>
      <NetValue currency="{Amount/@currency}">
        <xsl:value-of select="format-number(xs:decimal(Amount), '0.00')"/>
      </NetValue>
      <!-- The ERP's header text holds at most 40 characters -->
      <xsl:if test="Note">
        <HeaderText>
          <xsl:value-of select="substring(Note, 1, 40)"/>
        </HeaderText>
      </xsl:if>
    </SalesOrder>
  </xsl:template>

</xsl:stylesheet>
