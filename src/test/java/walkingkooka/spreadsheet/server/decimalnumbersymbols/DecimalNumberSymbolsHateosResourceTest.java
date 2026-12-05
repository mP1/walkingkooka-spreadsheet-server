/*
 * Copyright 2019 Miroslav Pokorny (github.com/mP1)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package walkingkooka.spreadsheet.server.decimalnumbersymbols;

import org.junit.jupiter.api.Test;
import walkingkooka.compare.ComparableTesting2;
import walkingkooka.locale.LocaleLanguageTag;
import walkingkooka.math.DecimalNumberSymbols;
import walkingkooka.net.http.server.hateos.HateosResourceTesting2;
import walkingkooka.reflect.ClassTesting2;
import walkingkooka.text.HasTextTesting;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerTesting2;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;

import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;

public final class DecimalNumberSymbolsHateosResourceTest implements HateosResourceTesting2<DecimalNumberSymbolsHateosResource, LocaleLanguageTag, JsonNodeMarshallUnmarshallContext>,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<DecimalNumberSymbolsHateosResource, JsonNodeMarshallContext>, DecimalNumberSymbolsHateosResource, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<DecimalNumberSymbolsHateosResource>,
    ComparableTesting2<DecimalNumberSymbolsHateosResource>,
    HasTextTesting,
    ClassTesting2<DecimalNumberSymbolsHateosResource> {

    private final static Locale LOCALE = Locale.forLanguageTag("EN-AU");

    private final static LocaleLanguageTag LOCALE_TAG = LocaleLanguageTag.fromLocale(LOCALE);

    private final static String LOCALE_TEXT = "English (Australia)";

    private final static DecimalNumberSymbols DECIMAL_NUMBER_SYMBOLS = DecimalNumberSymbols.fromDecimalFormatSymbols(
        '+',
        new DecimalFormatSymbols(LOCALE)
    );

    @Test
    public void testWithNullLocaleLanguageTagFails() {
        assertThrows(
            NullPointerException.class,
            () -> DecimalNumberSymbolsHateosResource.with(
                null,
                LOCALE_TEXT,
                DECIMAL_NUMBER_SYMBOLS
            )
        );
    }

    @Test
    public void testWithNullLocaleTextFails() {
        assertThrows(
            NullPointerException.class,
            () -> DecimalNumberSymbolsHateosResource.with(
                LOCALE_TAG,
                null,
                DECIMAL_NUMBER_SYMBOLS
            )
        );
    }

    @Test
    public void testWithNullDecimalNumberSymbolsFails() {
        assertThrows(
            NullPointerException.class,
            () -> DecimalNumberSymbolsHateosResource.with(
                LOCALE_TAG,
                LOCALE_TEXT,
                null
            )
        );
    }

    @Test
    public void testWith() {
        final DecimalNumberSymbolsHateosResource resource = DecimalNumberSymbolsHateosResource.with(
            LOCALE_TAG,
            LOCALE_TEXT,
            DECIMAL_NUMBER_SYMBOLS
        );
        this.checkEquals(
            DECIMAL_NUMBER_SYMBOLS,
            resource.value()
        );

        this.hateosLinkIdAndCheck(
            resource,
            "en-AU"
        );

        this.textAndCheck(
            resource,
            LOCALE_TEXT
        );
    }

    @Override
    public DecimalNumberSymbolsHateosResource createHateosResource() {
        return DecimalNumberSymbolsHateosResource.with(
            LOCALE_TAG,
            LOCALE_TEXT,
            DECIMAL_NUMBER_SYMBOLS
        );
    }

    // fromLocale.......................................................................................................

    @Test
    public void testFromLocaleWithNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> DecimalNumberSymbolsHateosResource.fromLocale(null)
        );
    }

    @Test
    public void testFromLocale() {
        final DecimalNumberSymbolsHateosResource resource = DecimalNumberSymbolsHateosResource.fromLocale(LOCALE);
        this.checkEquals(
            resource.id(),
            Optional.of(LOCALE_TAG)
        );

        this.checkEquals(
            DecimalNumberSymbols.fromDecimalFormatSymbols(
                '+',
                new DecimalFormatSymbols(LOCALE)
            ),
            resource.value()
        );
    }

    // TreePrintable....................................................................................................

    @Test
    public void testTreePrintable() {
        this.treePrintAndCheck(
            DecimalNumberSymbolsHateosResource.with(
                LOCALE_TAG,
                LOCALE_TEXT,
                DECIMAL_NUMBER_SYMBOLS
            ),
            "en-AU\n" +
                "  English (Australia)\n" +
                "  DecimalNumberSymbols\n" +
                "    negativeSign\n" +
                "      '-'\n" +
                "    positiveSign\n" +
                "      '+'\n" +
                "    zeroDigit\n" +
                "      '0'\n" +
                "    currencySymbol\n" +
                "      \"$\"\n" +
                "    decimalSeparator\n" +
                "      '.'\n" +
                "    exponentSymbol\n" +
                "      \"e\"\n" +
                "    groupSeparator\n" +
                "      ','\n" +
                "    infinitySymbol\n" +
                "      \"∞\"\n" +
                "    monetaryDecimalSeparator\n" +
                "      '.'\n" +
                "    nanSymbol\n" +
                "      \"NaN\"\n" +
                "    percentSymbol\n" +
                "      '%'\n" +
                "    permillSymbol\n" +
                "      '‰'\n"
        );
    }

    // comparable.......................................................................................................

    @Test
    public void testComparableLess() {
        final Locale locale = Locale.FRANCE;

        this.compareToAndCheckLess(
            DecimalNumberSymbolsHateosResource.with(
                LocaleLanguageTag.fromLocale(locale),
                locale.getDisplayName(),
                DecimalNumberSymbols.fromDecimalFormatSymbols(
                    '+',
                    new DecimalFormatSymbols(locale)
                )
            )
        );
    }

    @Override
    public DecimalNumberSymbolsHateosResource createComparable() {
        return this.createHateosResource();
    }

    // json.............................................................................................................

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            this.createJsonNodeMarshallingValue(),
            "{\n" +
                "  \"locale\": \"en-AU\",\n" +
                "  \"text\": \"English (Australia)\",\n" +
                "  \"decimalNumberSymbols\": {\n" +
                "    \"negativeSign\": \"-\",\n" +
                "    \"positiveSign\": \"+\",\n" +
                "    \"zeroDigit\": \"0\",\n" +
                "    \"currencySymbol\": \"$\",\n" +
                "    \"decimalSeparator\": \".\",\n" +
                "    \"exponentSymbol\": \"e\",\n" +
                "    \"groupSeparator\": \",\",\n" +
                "    \"infinitySymbol\": \"∞\",\n" +
                "    \"monetaryDecimalSeparator\": \".\",\n" +
                "    \"nanSymbol\": \"NaN\",\n" +
                "    \"percentSymbol\": \"%\",\n" +
                "    \"permillSymbol\": \"‰\"\n" +
                "  }\n" +
                "}"
        );
    }

    @Override
    public JsonNodeMarshaller<DecimalNumberSymbolsHateosResource, JsonNodeMarshallContext> createJsonMarshaller() {
        return (final DecimalNumberSymbolsHateosResource decimalNumberSymbolsHateosResource,
                final JsonNodeMarshallContext context) -> context.marshall(decimalNumberSymbolsHateosResource);
    }

    @Override
    public DecimalNumberSymbolsHateosResource unmarshall(final JsonNode node,
                                                         final JsonNodeUnmarshallContext context) {
        return DecimalNumberSymbolsHateosResource.unmarshall(
            node,
            context
        );
    }

    @Override
    public DecimalNumberSymbolsHateosResource createJsonNodeMarshallingValue() {
        return this.createHateosResource();
    }

    @Override
    public Class<DecimalNumberSymbolsHateosResource> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // class............................................................................................................

    @Override
    public Class<DecimalNumberSymbolsHateosResource> type() {
        return DecimalNumberSymbolsHateosResource.class;
    }
}
