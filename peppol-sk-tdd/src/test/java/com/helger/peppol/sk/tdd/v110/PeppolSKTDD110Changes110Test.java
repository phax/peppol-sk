/*
 * Copyright (C) 2026 Philip Helger
 * philip[at]helger[dot]com
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.helger.peppol.sk.tdd.v110;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

import org.junit.Test;

import com.helger.base.log.ILogHandler;
import com.helger.diagnostics.error.IError;
import com.helger.diagnostics.error.list.ErrorList;
import com.helger.io.resource.ClassPathResource;
import com.helger.io.resource.inmemory.ReadableResourceString;
import com.helger.peppol.sk.tdd.codelist.ESKTDDDocumentScope;
import com.helger.peppol.sk.tdd.codelist.ESKTDDReporterRole;
import com.helger.peppol.sk.tdd.codelist.ESKTDDTaxDataTypeCode;
import com.helger.peppol.sk.tdd.jaxb.PeppolSKTDD110Marshaller;
import com.helger.peppol.sk.tdd.v100.PeppolSKTDD100ReportedTransactionBuilder;
import com.helger.peppol.sk.tdd.v2026_04_14.TaxDataType;
import com.helger.peppol.sk.tdd.validate.PeppolSKTDDValidator;
import com.helger.peppolid.factory.IIdentifierFactory;
import com.helger.peppolid.factory.PeppolIdentifierFactory;
import com.helger.phive.api.result.ValidationResultList;
import com.helger.ubl21.UBL21Marshaller;

import oasis.names.specification.ubl.schema.xsd.commonaggregatecomponents_21.PartyLegalEntityType;
import oasis.names.specification.ubl.schema.xsd.commonbasiccomponents_21.CompanyIDType;
import oasis.names.specification.ubl.schema.xsd.creditnote_21.CreditNoteType;
import oasis.names.specification.ubl.schema.xsd.invoice_21.InvoiceType;

/**
 * Tests for the changes of the 1.1.0 builders compared to the 1.0.0 builders: the Buyer legal
 * registration identifier (BT-47) and the price base quantity (BT-149, BT-150) of 1.1.0-hotfix.
 *
 * @author Philip Helger
 */
public final class PeppolSKTDD110Changes110Test
{
  private static TaxDataType _build (final Consumer <PeppolSKTDD110ReportedTransactionBuilder> aInit)
  {
    final IIdentifierFactory aIF = PeppolIdentifierFactory.INSTANCE;
    final TaxDataType aTDD = new PeppolSKTDD110Builder ().taxDataTypeCode (ESKTDDTaxDataTypeCode.SUBMIT)
                                                         .documentScope (ESKTDDDocumentScope.DOMESTIC)
                                                         .reporterRole (ESKTDDReporterRole.SENDER)
                                                         .reportingParty (aIF.createParticipantIdentifierWithDefaultScheme ("9915:c1id"))
                                                         .receivingParty (aIF.createParticipantIdentifierWithDefaultScheme ("0242:c5id"))
                                                         .reportersRepresentative (aIF.createParticipantIdentifierWithDefaultScheme ("0242:987654"))
                                                         .taxAuthorityID ("XX")
                                                         .reportedTransaction (aInit)
                                                         .build ();
    assertNotNull (aTDD);
    return aTDD;
  }

  private static String _assertValid110 (final TaxDataType aTDD)
  {
    final String sXML = new PeppolSKTDD110Marshaller ().setFormattedOutput (true).getAsString (aTDD);
    assertNotNull (sXML);
    final ValidationResultList aVRL = PeppolSKTDDValidator.validateSK_TDD_110 (new ReadableResourceString (sXML,
                                                                                                           StandardCharsets.UTF_8));
    assertTrue (aVRL.getAllErrors ().getAllMapped (IError::getAsStringLocaleIndepdent).toString (),
                aVRL.getOverallValidity ().isValid ());
    return sXML;
  }

  @Test
  @SuppressWarnings ("deprecation")
  public void testBuyerLegalRegistrationIDInvoice () throws Exception
  {
    final InvoiceType aInvoice = UBL21Marshaller.invoice ()
                                                .read (new ClassPathResource ("external/invoice/good/base-example.xml"));
    assertNotNull (aInvoice);
    final PartyLegalEntityType aBuyerPLE = aInvoice.getAccountingCustomerParty ()
                                                   .getParty ()
                                                   .getPartyLegalEntityAtIndex (0);
    assertEquals ("39937423947", aBuyerPLE.getCompanyIDValue ());
    assertEquals ("0183", aBuyerPLE.getCompanyID ().getSchemeID ());

    // 1.0.0 builder does not take it over (ibr-tdd-86 of 1.0.0 forbids it)
    assertNull (new PeppolSKTDD100ReportedTransactionBuilder (ESKTDDTaxDataTypeCode.SUBMIT).initFromInvoice (aInvoice)
                                                                                           .build ()
                                                                                           .getReportedDocument ()
                                                                                           .getAccountingCustomerParty ()
                                                                                           .getParty ()
                                                                                           .getPartyLegalEntityAtIndex (0)
                                                                                           .getCompanyID ());

    // 1.1.0 builder takes it over
    final PeppolSKTDD110ReportedTransactionBuilder aRT = new PeppolSKTDD110ReportedTransactionBuilder (ESKTDDTaxDataTypeCode.SUBMIT).initFromInvoice (aInvoice);
    assertEquals ("39937423947", aRT.buyerLegalRegistrationID ());
    assertEquals ("0183", aRT.buyerLegalRegistrationIDSchemeID ());

    final TaxDataType aTDD = _build (rt -> rt.initFromInvoice (aInvoice));
    final String sXML = _assertValid110 (aTDD);
    final PartyLegalEntityType aPLE = aTDD.getReportedTransactionAtIndex (0)
                                          .getReportedDocument ()
                                          .getAccountingCustomerParty ()
                                          .getParty ()
                                          .getPartyLegalEntityAtIndex (0);
    assertEquals ("39937423947", aPLE.getCompanyIDValue ());
    assertEquals ("0183", aPLE.getCompanyID ().getSchemeID ());

    // The 1.0.0 rules reject it
    assertFalse (PeppolSKTDDValidator.validateSK_TDD_100 (new ReadableResourceString (sXML, StandardCharsets.UTF_8))
                                     .getOverallValidity ()
                                     .isValid ());
  }

  @Test
  public void testBuyerLegalRegistrationIDCreditNote () throws Exception
  {
    final CreditNoteType aCreditNote = UBL21Marshaller.creditNote ()
                                                      .read (new ClassPathResource ("external/creditnote/good/base-creditnote-correction.xml"));
    assertNotNull (aCreditNote);

    final PeppolSKTDD110ReportedTransactionBuilder aRT = new PeppolSKTDD110ReportedTransactionBuilder (ESKTDDTaxDataTypeCode.SUBMIT).initFromCreditNote (aCreditNote);
    assertEquals ("39937423947", aRT.buyerLegalRegistrationID ());
    assertEquals ("0183", aRT.buyerLegalRegistrationIDSchemeID ());

    final TaxDataType aTDD = _build (rt -> rt.initFromCreditNote (aCreditNote));
    _assertValid110 (aTDD);
    assertEquals ("39937423947",
                  aTDD.getReportedTransactionAtIndex (0)
                      .getReportedDocument ()
                      .getAccountingCustomerParty ()
                      .getParty ()
                      .getPartyLegalEntityAtIndex (0)
                      .getCompanyIDValue ());
  }

  @Test
  public void testBuyerLegalRegistrationIDSchemeWithoutID () throws Exception
  {
    final InvoiceType aInvoice = UBL21Marshaller.invoice ()
                                                .read (new ClassPathResource ("external/invoice/good/base-example.xml"));
    assertNotNull (aInvoice);

    final PeppolSKTDD110ReportedTransactionBuilder aRT = new PeppolSKTDD110ReportedTransactionBuilder (ESKTDDTaxDataTypeCode.SUBMIT).initFromInvoice (aInvoice);
    assertTrue (aRT.isEveryRequiredFieldSet (new ErrorList ()));

    aRT.buyerLegalRegistrationID (null);
    final ErrorList aErrorList = new ErrorList ();
    assertFalse (aRT.isEveryRequiredFieldSet (aErrorList));
    assertEquals (1, aErrorList.size ());
  }

  @Test
  public void testBuyerLegalRegistrationIDWithoutScheme () throws Exception
  {
    final InvoiceType aInvoice = UBL21Marshaller.invoice ()
                                                .read (new ClassPathResource ("external/invoice/good/base-example.xml"));
    assertNotNull (aInvoice);
    aInvoice.getAccountingCustomerParty ()
            .getParty ()
            .getPartyLegalEntityAtIndex (0)
            .getCompanyID ()
            .setSchemeID (null);

    final TaxDataType aTDD = _build (rt -> rt.initFromInvoice (aInvoice));
    _assertValid110 (aTDD);
    final PartyLegalEntityType aPLE = aTDD.getReportedTransactionAtIndex (0)
                                          .getReportedDocument ()
                                          .getAccountingCustomerParty ()
                                          .getParty ()
                                          .getPartyLegalEntityAtIndex (0);
    assertEquals ("39937423947", aPLE.getCompanyIDValue ());
    assertNull (aPLE.getCompanyID ().getSchemeID ());
  }

  @Test
  public void testNoBuyerLegalRegistrationID () throws Exception
  {
    final InvoiceType aInvoice = UBL21Marshaller.invoice ()
                                                .read (new ClassPathResource ("external/invoice/good/base-example.xml"));
    assertNotNull (aInvoice);
    final PartyLegalEntityType aBuyerPLE = aInvoice.getAccountingCustomerParty ()
                                                   .getParty ()
                                                   .getPartyLegalEntityAtIndex (0);

    // No CompanyID element at all
    aBuyerPLE.setCompanyID ((CompanyIDType) null);
    _assertNoBuyerCompanyID (aInvoice);

    // CompanyID element with a scheme, but without a value - the scheme must not be taken over
    // alone
    final CompanyIDType aEmpty = new CompanyIDType ();
    aEmpty.setSchemeID ("0183");
    aBuyerPLE.setCompanyID (aEmpty);
    _assertNoBuyerCompanyID (aInvoice);
  }

  private static void _assertNoBuyerCompanyID (final InvoiceType aInvoice)
  {
    final PeppolSKTDD110ReportedTransactionBuilder aRT = new PeppolSKTDD110ReportedTransactionBuilder (ESKTDDTaxDataTypeCode.SUBMIT).initFromInvoice (aInvoice);
    assertNull (aRT.buyerLegalRegistrationID ());
    assertNull (aRT.buyerLegalRegistrationIDSchemeID ());

    final TaxDataType aTDD = _build (rt -> rt.initFromInvoice (aInvoice));
    final String sXML = _assertValid110 (aTDD);
    assertNull (aTDD.getReportedTransactionAtIndex (0)
                    .getReportedDocument ()
                    .getAccountingCustomerParty ()
                    .getParty ()
                    .getPartyLegalEntityAtIndex (0)
                    .getCompanyID ());
    assertFalse (sXML.contains ("39937423947"));
  }

  @Test
  public void testTaxRepresentativeWithoutID () throws Exception
  {
    final InvoiceType aInvoice = UBL21Marshaller.invoice ()
                                                .read (new ClassPathResource ("external/invoice/good/base-example.xml"));
    assertNotNull (aInvoice);

    final PeppolSKTDD110ReportedTransactionBuilder aRT = new PeppolSKTDD110ReportedTransactionBuilder (ESKTDDTaxDataTypeCode.SUBMIT).initFromInvoice (aInvoice)
                                                                                                                                    .taxRepresentativeCountryCode ("CH")
                                                                                                                                    .taxRepresentativeID (null);
    // cac:TaxRepresentativeParty/cac:PartyTaxScheme is 1..1 since 1.1.0
    final ErrorList aErrorList = new ErrorList ();
    assertFalse (aRT.isEveryRequiredFieldSet (aErrorList));
    assertEquals (1, aErrorList.size ());

    aRT.taxRepresentativeID ("CHE123456789");
    assertTrue (aRT.isEveryRequiredFieldSet (new ErrorList ()));
  }

  @Test
  public void testTaxRepresentativeWithoutCountryCode () throws Exception
  {
    final InvoiceType aInvoice = UBL21Marshaller.invoice ()
                                                .read (new ClassPathResource ("external/invoice/good/base-example.xml"));
    assertNotNull (aInvoice);

    final PeppolSKTDD110ReportedTransactionBuilder aRT = new PeppolSKTDD110ReportedTransactionBuilder (ESKTDDTaxDataTypeCode.SUBMIT).initFromInvoice (aInvoice)
                                                                                                                                    .taxRepresentativeCountryCode (null)
                                                                                                                                    .taxRepresentativeID ("CHE123456789");
    // BR-19 and BR-20
    final ErrorList aErrorList = new ErrorList ();
    assertFalse (aRT.isEveryRequiredFieldSet (aErrorList));
    assertEquals (1, aErrorList.size ());

    aRT.taxRepresentativeCountryCode ("CH");
    assertTrue (aRT.isEveryRequiredFieldSet (new ErrorList ()));
  }

  @Test
  public void testPriceBaseQuantityCreditNote () throws Exception
  {
    final CreditNoteType aCreditNote = UBL21Marshaller.creditNote ()
                                                      .read (new ClassPathResource ("external/creditnote/good/base-creditnote-correction.xml"));
    assertNotNull (aCreditNote);
    // Set a price of 800 for a base quantity of 2 days in the first line (credited quantity in days)
    final var aPrice = aCreditNote.getCreditNoteLineAtIndex (0).getPrice ();
    aPrice.setPriceAmount (aPrice.getPriceAmountValue ().multiply (BigDecimal.valueOf (2)));
    aPrice.setBaseQuantity (BigDecimal.valueOf (2)).setUnitCode ("DAY");

    final PeppolSKTDD110DocumentLineBuilder aDL = new PeppolSKTDD110DocumentLineBuilder ("EUR").initFromCreditNote (aCreditNote.getCreditNoteLineAtIndex (0));
    assertEquals (0, new BigDecimal ("800").compareTo (aDL.priceAmount ()));
    assertEquals (0, new BigDecimal ("2").compareTo (aDL.priceBaseQuantity ()));
    assertEquals ("DAY", aDL.priceBaseQuantityUnitCode ());

    final String sXML = _assertValid110 (_build (rt -> rt.initFromCreditNote (aCreditNote)));
    assertTrue (sXML, sXML.contains ("<cbc:BaseQuantity unitCode=\"DAY\">2</cbc:BaseQuantity>"));
  }

  @Test
  public void testPriceBaseQuantity () throws Exception
  {
    // Line 2 has a price of 200 for a base quantity of 2
    final InvoiceType aInvoice = UBL21Marshaller.invoice ()
                                                .read (new ClassPathResource ("external/invoice/good/Allowance-example.xml"));
    assertNotNull (aInvoice);

    // 1.1.0-hotfix: taken over as is - ibr-tdd-82 allows cbc:BaseQuantity (BT-149) again, with its
    // unit code (BT-150)
    final PeppolSKTDD110DocumentLineBuilder aDL110 = new PeppolSKTDD110DocumentLineBuilder ("EUR").initFromInvoice (aInvoice.getInvoiceLineAtIndex (1));
    assertEquals (0, new BigDecimal ("200").compareTo (aDL110.priceAmount ()));
    assertEquals (0, new BigDecimal ("2").compareTo (aDL110.priceBaseQuantity ()));
    assertEquals ("C62", aDL110.priceBaseQuantityUnitCode ());

    final TaxDataType aTDD = _build (rt -> rt.initFromInvoice (aInvoice));
    _assertValid110 (aTDD);
    final var aTDDPrice = aTDD.getReportedTransactionAtIndex (0)
                              .getReportedDocument ()
                              .getDocumentLineAtIndex (1)
                              .getPrice ();
    assertEquals (0, new BigDecimal ("200").compareTo (aTDDPrice.getPriceAmountValue ()));
    assertEquals (0, new BigDecimal ("2").compareTo (aTDDPrice.getBaseQuantityValue ()));
    assertEquals ("C62", aTDDPrice.getBaseQuantity ().getUnitCode ());
  }

  @Test
  public void testPriceBaseQuantityWithoutUnitCode () throws Exception
  {
    final InvoiceType aInvoice = UBL21Marshaller.invoice ()
                                                .read (new ClassPathResource ("external/invoice/good/Allowance-example.xml"));
    assertNotNull (aInvoice);
    // BT-150 is optional - PEPPOL-EN16931-R130 only checks a provided unit code
    aInvoice.getInvoiceLineAtIndex (1).getPrice ().getBaseQuantity ().setUnitCode (null);

    final TaxDataType aTDD = _build (rt -> rt.initFromInvoice (aInvoice));
    _assertValid110 (aTDD);
    final var aTDDPrice = aTDD.getReportedTransactionAtIndex (0)
                              .getReportedDocument ()
                              .getDocumentLineAtIndex (1)
                              .getPrice ();
    assertEquals (0, new BigDecimal ("2").compareTo (aTDDPrice.getBaseQuantityValue ()));
    assertNull (aTDDPrice.getBaseQuantity ().getUnitCode ());
  }

  @Test
  public void testPriceBaseQuantityOtherUnitCode () throws Exception
  {
    final InvoiceType aInvoice = UBL21Marshaller.invoice ()
                                                .read (new ClassPathResource ("external/invoice/good/Allowance-example.xml"));
    assertNotNull (aInvoice);
    // The invoiced quantity is in C62
    aInvoice.getInvoiceLineAtIndex (1).getPrice ().getBaseQuantity ().setUnitCode ("H87");

    // PEPPOL-EN16931-R130 is checked by the builder - the validation is covered by
    // bad-peppol-en16931-r130.xml
    final PeppolSKTDD110DocumentLineBuilder aDL = new PeppolSKTDD110DocumentLineBuilder ("EUR").initFromInvoice (aInvoice.getInvoiceLineAtIndex (1));
    final ErrorList aErrorList = new ErrorList ();
    assertFalse (aDL.isEveryRequiredFieldSet (aErrorList));
    assertEquals (1, aErrorList.size ());
    assertTrue (aErrorList.getFirstOrNull ().getAsStringLocaleIndepdent ().contains ("PriceBaseQuantityUnitCode 'H87'"));
    aDL.logHandler (ILogHandler.createNoOp ());
    assertNull (aDL.build ());

    aDL.priceBaseQuantityUnitCode ("C62");
    assertTrue (aDL.isEveryRequiredFieldSet (new ErrorList ()));
  }

  @Test
  public void testPriceBaseQuantityUnitCodeWithoutBaseQuantity () throws Exception
  {
    final InvoiceType aInvoice = UBL21Marshaller.invoice ()
                                                .read (new ClassPathResource ("external/invoice/good/Allowance-example.xml"));
    assertNotNull (aInvoice);

    final PeppolSKTDD110DocumentLineBuilder aDL = new PeppolSKTDD110DocumentLineBuilder ("EUR").initFromInvoice (aInvoice.getInvoiceLineAtIndex (1))
                                                                                             .priceBaseQuantity (null);
    final ErrorList aErrorList = new ErrorList ();
    assertFalse (aDL.isEveryRequiredFieldSet (aErrorList));
    assertEquals (1, aErrorList.size ());

    aDL.priceBaseQuantityUnitCode (null);
    assertTrue (aDL.isEveryRequiredFieldSet (new ErrorList ()));
  }

  @Test
  @SuppressWarnings ("removal")
  public void testGetPriceAmountPerUnit ()
  {
    assertNull (PeppolSKTDD110DocumentLineBuilder.getPriceAmountPerUnit (null, BigDecimal.TEN));
    assertEquals (new BigDecimal ("5.50"),
                  PeppolSKTDD110DocumentLineBuilder.getPriceAmountPerUnit (new BigDecimal ("5.50"), null));
    assertEquals (new BigDecimal ("5.50"),
                  PeppolSKTDD110DocumentLineBuilder.getPriceAmountPerUnit (new BigDecimal ("5.50"), BigDecimal.ZERO));
    assertEquals (new BigDecimal ("5.50"),
                  PeppolSKTDD110DocumentLineBuilder.getPriceAmountPerUnit (new BigDecimal ("5.50"),
                                                                           new BigDecimal ("1.00")));
    assertEquals (new BigDecimal ("100"),
                  PeppolSKTDD110DocumentLineBuilder.getPriceAmountPerUnit (new BigDecimal ("200"),
                                                                           new BigDecimal ("2")));
    assertEquals (new BigDecimal ("0.25"),
                  PeppolSKTDD110DocumentLineBuilder.getPriceAmountPerUnit (new BigDecimal ("25.00"),
                                                                           new BigDecimal ("100")));
    assertEquals (new BigDecimal ("3.333333333333333"),
                  PeppolSKTDD110DocumentLineBuilder.getPriceAmountPerUnit (new BigDecimal ("10"),
                                                                           new BigDecimal ("3")));
  }

  @Test
  public void testPriceBaseQuantityReusedBuilder () throws Exception
  {
    final InvoiceType aInvoice = UBL21Marshaller.invoice ()
                                                .read (new ClassPathResource ("external/invoice/good/Allowance-example.xml"));
    assertNotNull (aInvoice);
    // Line 2 has a base quantity of 2 C62, line 3 has none
    assertNull (aInvoice.getInvoiceLineAtIndex (2).getPrice ().getBaseQuantity ());

    final PeppolSKTDD110DocumentLineBuilder aDL = new PeppolSKTDD110DocumentLineBuilder ("EUR").initFromInvoice (aInvoice.getInvoiceLineAtIndex (1));
    assertEquals (0, new BigDecimal ("2").compareTo (aDL.priceBaseQuantity ()));
    assertEquals ("C62", aDL.priceBaseQuantityUnitCode ());

    aDL.initFromInvoice (aInvoice.getInvoiceLineAtIndex (2));
    assertNull (aDL.priceBaseQuantity ());
    assertNull (aDL.priceBaseQuantityUnitCode ());
    assertNull (aDL.build ().getPrice ().getBaseQuantity ());
  }
}
