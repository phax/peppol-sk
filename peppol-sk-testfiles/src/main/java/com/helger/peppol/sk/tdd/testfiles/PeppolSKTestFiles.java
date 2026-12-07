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
package com.helger.peppol.sk.tdd.testfiles;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.Nonempty;
import com.helger.annotation.style.ReturnsMutableCopy;
import com.helger.collection.commons.CommonsArrayList;
import com.helger.collection.commons.ICommonsList;
import com.helger.io.resource.ClassPathResource;

/**
 * Sanity methods to get all Peppol SK test files
 *
 * @author Philip Helger
 */
public final class PeppolSKTestFiles
{
  private PeppolSKTestFiles ()
  {}

  @NonNull
  private static ClassLoader _getCL ()
  {
    return PeppolSKTestFiles.class.getClassLoader ();
  }

  @NonNull
  @ReturnsMutableCopy
  private static ICommonsList <@NonNull ClassPathResource> _getAll (@NonNull final String sPrefix,
                                                                    @NonNull final String @NonNull... aFilenames)
  {
    final ICommonsList <ClassPathResource> ret = new CommonsArrayList <> (aFilenames.length);
    for (final String s : aFilenames)
      ret.add (new ClassPathResource ("external/" + sPrefix + s, _getCL ()));
    return ret;
  }

  @NonNull
  @Nonempty
  @ReturnsMutableCopy
  public static ICommonsList <@NonNull ClassPathResource> getAllGoodBillingInvoiceFiles ()
  {
    return _getAll ("invoice/good/",
                    "Allowance-example.xml",
                    "base-example.xml",
                    "base-negative-inv-correction.xml",
                    "sales-order-example.xml",
                    "sk-direct-debit.xml",
                    "sk-invoice-period-description-code.xml",
                    "sk-tax-point-date.xml",
                    "sk-tax-scheme-order.xml",
                    "sk-uuid-inputs.xml",
                    "vat-category-AE.xml",
                    "vat-category-E.xml",
                    "vat-category-O.xml",
                    "Vat-category-S.xml",
                    "vat-category-Z.xml");
  }

  @NonNull
  @Nonempty
  @ReturnsMutableCopy
  public static ICommonsList <@NonNull ClassPathResource> getAllGoodBillingCreditNoteFiles ()
  {
    return _getAll ("creditnote/good/",
                    "base-creditnote-correction.xml",
                    "sk-direct-debit.xml",
                    "sk-invoice-period-description-code.xml",
                    "sk-tax-point-date.xml",
                    "sk-tax-scheme-order.xml");
  }

  @NonNull
  @Nonempty
  @ReturnsMutableCopy
  public static ICommonsList <@NonNull ClassPathResource> getAllGoodTDD100Files ()
  {
    return _getAll ("tdd/1.0.0/good/",
                    "Allowance-example.xml",
                    "base-creditnote-correction.xml",
                    "base-example.xml",
                    "base-negative-inv-correction.xml",
                    "SB-Allowance-example.xml",
                    "SB-base-creditnote-correction.xml",
                    "SB-base-example.xml",
                    "SB-base-negative-inv-correction.xml",
                    "SB-Vat-category-S.xml",
                    "SB-vat-category-E.xml",
                    "SB-vat-category-O.xml",
                    "SB-vat-category-Z.xml",
                    // SB-WithoutTaxes-example.xml omitted (XSD-invalid: cac:TaxTotal lacks the
                    // required cbc:TaxAmount; same issue as WithoutTaxes-example.xml)
                    "vat-category-E.xml",
                    "vat-category-O.xml",
                    "Vat-category-S.xml",
                    "vat-category-Z.xml");
  }

  /**
   * @return All the TDD sample files of the specification version 1.1.0 that are valid according to
   *         the 1.1.0 rules.
   * @since 0.9.3
   */
  @NonNull
  @Nonempty
  @ReturnsMutableCopy
  public static ICommonsList <@NonNull ClassPathResource> getAllGoodTDD110Files ()
  {
    return _getAll ("tdd/1.1.0/good/",
                    "Allowance-example.xml",
                    "base-creditnote-correction.xml",
                    "base-example.xml",
                    "base-negative-inv-correction.xml",
                    "buyer-without-vat-identifier.xml",
                    "commercial-invoice-without-preceding-reference.xml",
                    "corrected-invoice-with-preceding-reference.xml",
                    "item-price-with-base-quantity.xml",
                    "SB-Allowance-example.xml",
                    "SB-base-creditnote-correction.xml",
                    "SB-base-example.xml",
                    "SB-base-negative-inv-correction.xml",
                    "SB-Vat-category-S.xml",
                    "SB-vat-category-E.xml",
                    "SB-vat-category-O.xml",
                    "SB-vat-category-Z.xml",
                    // SB-WithoutTaxes-example.xml and WithoutTaxes-example.xml omitted
                    // (XSD-invalid: cac:TaxTotal lacks the required cbc:TaxAmount; unchanged
                    // since 1.0.0)
                    "vat-category-AE-BT-47.xml",
                    "vat-category-AE.xml",
                    "vat-category-E.xml",
                    "vat-category-G.xml",
                    "vat-category-K.xml",
                    "vat-category-L.xml",
                    "vat-category-M.xml",
                    "vat-category-O.xml",
                    "Vat-category-S.xml",
                    "vat-category-Z.xml");
  }

  /**
   * @return TDD files that are valid according to the XML Schema, but violate a Schematron rule of
   *         the specification version 1.1.0. The base name of each file ends with the ID of the
   *         violated rule (e.g. <code>bad-ibr-tdd-05.xml</code>).
   * @since 0.9.3
   */
  @NonNull
  @Nonempty
  @ReturnsMutableCopy
  public static ICommonsList <@NonNull ClassPathResource> getAllSchematronBadTDD110Files ()
  {
    return _getAll ("tdd/1.1.0/bad/",
                    "bad-ibr-tdd-05.xml",
                    "bad-ibr-tdd-29.xml",
                    "bad-ibr-tdd-36.xml",
                    "bad-ibr-tdd-82.xml",
                    "bad-ibr-tdd-101.xml",
                    "bad-peppol-en16931-r130.xml");
  }

  /**
   * @return TDD files of the specification version 1.1.0 with an invalid payload. Currently empty.
   * @since 0.9.3
   */
  @NonNull
  @ReturnsMutableCopy
  public static ICommonsList <@NonNull ClassPathResource> getAllPayloadBadTDD110Files ()
  {
    return new CommonsArrayList <> ();
  }

  @NonNull
  @ReturnsMutableCopy
  public static ICommonsList <@NonNull ClassPathResource> getAllSchematronBadTDD100Files ()
  {
    return new CommonsArrayList <> ();
  }

  @NonNull
  @ReturnsMutableCopy
  public static ICommonsList <@NonNull ClassPathResource> getAllPayloadBadTDD100Files ()
  {
    return new CommonsArrayList <> ();
  }
}
