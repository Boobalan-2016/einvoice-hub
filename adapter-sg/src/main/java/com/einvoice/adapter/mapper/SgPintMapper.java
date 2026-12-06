package com.einvoice.adapter.mapper;

import com.einvoice.adapter.exception.InvoiceMappingException;

import java.io.StringWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

import org.springframework.stereotype.Component;

@Component
public class SgPintMapper implements CountryInvoiceMapper
{

	private static final String NS_INVOICE = "urn:oasis:names:specification:ubl:schema:xsd:Invoice-2";
	private static final String NS_CAC = "urn:oasis:names:specification:ubl:schema:xsd:CommonAggregateComponents-2";
	private static final String NS_CBC = "urn:oasis:names:specification:ubl:schema:xsd:CommonBasicComponents-2";
	private static final ZoneId SINGAPORE = ZoneId.of("Asia/Singapore");
	private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

	private final Clock clock;

	public SgPintMapper(Clock clock)
	{
		this.clock = clock;
	}

	@Override
	public String countryCode()
	{
		return "SG";
	}

	@Override
	public String toDocument(CanonicalInvoice invoice)
	{
		if(invoice.lines() == null || invoice.lines().isEmpty())
		{
			throw new InvoiceMappingException("Invoice has no lines");
		}

		BigDecimal excl = BigDecimal.ZERO;
		BigDecimal tax = BigDecimal.ZERO;
		for(var line : invoice.lines())
		{
			BigDecimal amount = lineAmount(line);
			excl = excl.add(amount);
			tax = tax.add(lineTax(line, amount));
		}
		BigDecimal incl = excl.add(tax);

		if(incl.compareTo(invoice.totalAmount()) != 0)
		{
			throw new InvoiceMappingException("Total " + invoice.totalAmount()
				+ " does not match the lines (" + incl + ")");
		}

		try
		{
			return write(invoice, excl, tax, incl);
		}
		catch(XMLStreamException e)
		{
			throw new IllegalStateException("Cannot build PINT-SG document", e);
		}
	}

	private BigDecimal lineAmount(CanonicalInvoice.Line line)
	{
		return line.quantity().multiply(line.unitPrice()).setScale(2, RoundingMode.HALF_UP);
	}

	private BigDecimal lineTax(CanonicalInvoice.Line line, BigDecimal amount)
	{
		return amount.multiply(line.taxRate()).setScale(2, RoundingMode.HALF_UP);
	}

	private String write(CanonicalInvoice inv, BigDecimal excl, BigDecimal tax, BigDecimal incl)
		throws XMLStreamException
	{
		StringWriter out = new StringWriter();
		XMLStreamWriter w = XMLOutputFactory.newFactory().createXMLStreamWriter(out);
		String cur = inv.currency();

		w.writeStartDocument("UTF-8", "1.0");
		w.writeStartElement("Invoice");
		w.writeDefaultNamespace(NS_INVOICE);
		w.writeNamespace("cac", NS_CAC);
		w.writeNamespace("cbc", NS_CBC);

		cbc(w, "CustomizationID", "urn:peppol:pint:billing-1@sg-1");
		cbc(w, "ProfileID", "urn:peppol:bis:billing");
		cbc(w, "ID", inv.invoiceNumber());
		cbc(w, "IssueDate", LocalDate.now(clock.withZone(SINGAPORE)).toString());
		cbc(w, "InvoiceTypeCode", "380");
		cbc(w, "DocumentCurrencyCode", cur);

		party(w, "AccountingSupplierParty", inv.sellerId());
		party(w, "AccountingCustomerParty", inv.buyerId());

		cac(w, "TaxTotal");
		amount(w, "TaxAmount", cur, tax);
		end(w);

		cac(w, "LegalMonetaryTotal");
		amount(w, "LineExtensionAmount", cur, excl);
		amount(w, "TaxExclusiveAmount", cur, excl);
		amount(w, "TaxInclusiveAmount", cur, incl);
		amount(w, "PayableAmount", cur, incl);
		end(w);

		int number = 1;
		for(var line : inv.lines())
		{
			cac(w, "InvoiceLine");
			cbc(w, "ID", String.valueOf(number++));
			w.writeStartElement("cbc", "InvoicedQuantity", NS_CBC);
			w.writeAttribute("unitCode", "C62");
			w.writeCharacters(line.quantity().toPlainString());
			w.writeEndElement();
			amount(w, "LineExtensionAmount", cur, lineAmount(line));

			cac(w, "Item");
			cbc(w, "Name", line.description());
			cac(w, "ClassifiedTaxCategory");
			cbc(w, "ID", line.taxRate().signum() > 0 ? "S" : "Z");
			cbc(w, "Percent", line.taxRate().multiply(HUNDRED).setScale(2, RoundingMode.HALF_UP).toPlainString());
			cac(w, "TaxScheme");
			cbc(w, "ID", "GST");
			end(w); // TaxScheme
			end(w); // ClassifiedTaxCategory
			end(w); // Item

			cac(w, "Price");
			amount(w, "PriceAmount", cur, line.unitPrice());
			end(w); // Price
			end(w); // InvoiceLine
		}

		w.writeEndElement(); // Invoice
		w.writeEndDocument();
		w.close();
		return out.toString();
	}

	private void party(XMLStreamWriter w, String role, String id) throws XMLStreamException
	{
		cac(w, role);
		cac(w, "Party");
		cac(w, "PartyIdentification");
		cbc(w, "ID", id);
		end(w);
		end(w);
		end(w);
	}

	private void cac(XMLStreamWriter w, String name) throws XMLStreamException
	{
		w.writeStartElement("cac", name, NS_CAC);
	}

	private void cbc(XMLStreamWriter w, String name, String value) throws XMLStreamException
	{
		w.writeStartElement("cbc", name, NS_CBC);
		w.writeCharacters(value);
		w.writeEndElement();
	}

	private void amount(XMLStreamWriter w, String name, String currency, BigDecimal value)
		throws XMLStreamException
	{
		w.writeStartElement("cbc", name, NS_CBC);
		w.writeAttribute("currencyID", currency);
		w.writeCharacters(value.toPlainString());
		w.writeEndElement();
	}

	private void end(XMLStreamWriter w) throws XMLStreamException
	{
		w.writeEndElement();
	}
}