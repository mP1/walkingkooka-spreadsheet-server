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
import walkingkooka.collect.set.ImmutableSortedSetTesting;
import walkingkooka.collect.set.SortedSets;
import walkingkooka.locale.LocaleLanguageTag;
import walkingkooka.net.http.server.hateos.HateosResourceSetTesting2;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.text.printer.TreePrintableTesting;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerTesting2;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;

import java.util.Arrays;
import java.util.Locale;
import java.util.SortedSet;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertSame;

public final class DecimalNumberSymbolsHateosResourceSetTest implements HateosResourceSetTesting2<DecimalNumberSymbolsHateosResourceSet, DecimalNumberSymbolsHateosResource, LocaleLanguageTag, JsonNodeMarshallUnmarshallContext>,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<DecimalNumberSymbolsHateosResourceSet, JsonNodeMarshallContext>, DecimalNumberSymbolsHateosResourceSet, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<DecimalNumberSymbolsHateosResourceSet>,
    ImmutableSortedSetTesting<DecimalNumberSymbolsHateosResourceSet, DecimalNumberSymbolsHateosResource>,
    PublicClassTesting<DecimalNumberSymbolsHateosResourceSet>,
    TreePrintableTesting {

    private final static DecimalNumberSymbolsHateosResource EN_AU = DecimalNumberSymbolsHateosResource.fromLocale(LOCALE);

    private final static DecimalNumberSymbolsHateosResource EN_NZ = DecimalNumberSymbolsHateosResource.fromLocale(DIFFERENT_LOCALE);

    @Test
    public void testDeleteBecomesEmpty() {
        assertSame(
            DecimalNumberSymbolsHateosResourceSet.EMPTY,
            DecimalNumberSymbolsHateosResourceSet.EMPTY.concat(EN_AU)
                .delete(EN_AU)
        );
    }

    @Override
    public DecimalNumberSymbolsHateosResourceSet createSet() {
        final SortedSet<DecimalNumberSymbolsHateosResource> sortedSet = SortedSets.tree();

        final DecimalNumberSymbolsHateosResource english = DecimalNumberSymbolsHateosResource.fromLocale(
            Locale.forLanguageTag("EN")
        );

        sortedSet.add(english);
        sortedSet.add(EN_AU);
        sortedSet.add(EN_NZ);

        return DecimalNumberSymbolsHateosResourceSet.withCopy(
            SortedSets.of(
                english,
                EN_AU,
                EN_NZ
            )
        );
    }

    @Test
    @Override
    public void testSetElementsSame() {
        HateosResourceSetTesting2.super.testSetElementsSame();
    }

    @Test
    @Override
    public void testSetElementsNullFails() {
        HateosResourceSetTesting2.super.testSetElementsNullFails();
    }

    // TreePrintable....................................................................................................

    @Test
    public void testTreePrint() {
        this.treePrintAndCheck(
            this.createSet(),
            "DecimalNumberSymbolsHateosResourceSet\n" +
                "  en\n" +
                "    English\n" +
                "    DecimalNumberSymbols\n" +
                "      negativeSign\n" +
                "        '-'\n" +
                "      positiveSign\n" +
                "        '+'\n" +
                "      zeroDigit\n" +
                "        '0'\n" +
                "      currencySymbol\n" +
                "        \"¤\"\n" +
                "      decimalSeparator\n" +
                "        '.'\n" +
                "      exponentSymbol\n" +
                "        \"E\"\n" +
                "      groupSeparator\n" +
                "        ','\n" +
                "      infinitySymbol\n" +
                "        \"∞\"\n" +
                "      monetaryDecimalSeparator\n" +
                "        '.'\n" +
                "      nanSymbol\n" +
                "        \"NaN\"\n" +
                "      percentSymbol\n" +
                "        '%'\n" +
                "      permillSymbol\n" +
                "        '‰'\n" +
                "  en-AU\n" +
                "    English (Australia)\n" +
                "    DecimalNumberSymbols\n" +
                "      negativeSign\n" +
                "        '-'\n" +
                "      positiveSign\n" +
                "        '+'\n" +
                "      zeroDigit\n" +
                "        '0'\n" +
                "      currencySymbol\n" +
                "        \"$\"\n" +
                "      decimalSeparator\n" +
                "        '.'\n" +
                "      exponentSymbol\n" +
                "        \"e\"\n" +
                "      groupSeparator\n" +
                "        ','\n" +
                "      infinitySymbol\n" +
                "        \"∞\"\n" +
                "      monetaryDecimalSeparator\n" +
                "        '.'\n" +
                "      nanSymbol\n" +
                "        \"NaN\"\n" +
                "      percentSymbol\n" +
                "        '%'\n" +
                "      permillSymbol\n" +
                "        '‰'\n" +
                "  en-NZ\n" +
                "    English (New Zealand)\n" +
                "    DecimalNumberSymbols\n" +
                "      negativeSign\n" +
                "        '-'\n" +
                "      positiveSign\n" +
                "        '+'\n" +
                "      zeroDigit\n" +
                "        '0'\n" +
                "      currencySymbol\n" +
                "        \"$\"\n" +
                "      decimalSeparator\n" +
                "        '.'\n" +
                "      exponentSymbol\n" +
                "        \"E\"\n" +
                "      groupSeparator\n" +
                "        ','\n" +
                "      infinitySymbol\n" +
                "        \"∞\"\n" +
                "      monetaryDecimalSeparator\n" +
                "        '.'\n" +
                "      nanSymbol\n" +
                "        \"NaN\"\n" +
                "      percentSymbol\n" +
                "        '%'\n" +
                "      permillSymbol\n" +
                "        '‰'\n"
        );
    }

    // json.............................................................................................................

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            this.createJsonNodeMarshallingValue(),
            "[\n" +
                "  {\n" +
                "    \"locale\": \"en\",\n" +
                "    \"text\": \"English\",\n" +
                "    \"decimalNumberSymbols\": {\n" +
                "      \"negativeSign\": \"-\",\n" +
                "      \"positiveSign\": \"+\",\n" +
                "      \"zeroDigit\": \"0\",\n" +
                "      \"currencySymbol\": \"¤\",\n" +
                "      \"decimalSeparator\": \".\",\n" +
                "      \"exponentSymbol\": \"E\",\n" +
                "      \"groupSeparator\": \",\",\n" +
                "      \"infinitySymbol\": \"∞\",\n" +
                "      \"monetaryDecimalSeparator\": \".\",\n" +
                "      \"nanSymbol\": \"NaN\",\n" +
                "      \"percentSymbol\": \"%\",\n" +
                "      \"permillSymbol\": \"‰\"\n" +
                "    }\n" +
                "  },\n" +
                "  {\n" +
                "    \"locale\": \"en-AU\",\n" +
                "    \"text\": \"English (Australia)\",\n" +
                "    \"decimalNumberSymbols\": {\n" +
                "      \"negativeSign\": \"-\",\n" +
                "      \"positiveSign\": \"+\",\n" +
                "      \"zeroDigit\": \"0\",\n" +
                "      \"currencySymbol\": \"$\",\n" +
                "      \"decimalSeparator\": \".\",\n" +
                "      \"exponentSymbol\": \"e\",\n" +
                "      \"groupSeparator\": \",\",\n" +
                "      \"infinitySymbol\": \"∞\",\n" +
                "      \"monetaryDecimalSeparator\": \".\",\n" +
                "      \"nanSymbol\": \"NaN\",\n" +
                "      \"percentSymbol\": \"%\",\n" +
                "      \"permillSymbol\": \"‰\"\n" +
                "    }\n" +
                "  },\n" +
                "  {\n" +
                "    \"locale\": \"en-NZ\",\n" +
                "    \"text\": \"English (New Zealand)\",\n" +
                "    \"decimalNumberSymbols\": {\n" +
                "      \"negativeSign\": \"-\",\n" +
                "      \"positiveSign\": \"+\",\n" +
                "      \"zeroDigit\": \"0\",\n" +
                "      \"currencySymbol\": \"$\",\n" +
                "      \"decimalSeparator\": \".\",\n" +
                "      \"exponentSymbol\": \"E\",\n" +
                "      \"groupSeparator\": \",\",\n" +
                "      \"infinitySymbol\": \"∞\",\n" +
                "      \"monetaryDecimalSeparator\": \".\",\n" +
                "      \"nanSymbol\": \"NaN\",\n" +
                "      \"percentSymbol\": \"%\",\n" +
                "      \"permillSymbol\": \"‰\"\n" +
                "    }\n" +
                "  }\n" +
                "]"
        );
    }

    @Test
    public void testUnmarshall() {
        this.unmarshallAndCheck(
            "[\n" +
                "  {\n" +
                "    \"locale\": \"en\",\n" +
                "    \"text\": \"English\",\n" +
                "    \"decimalNumberSymbols\": {\n" +
                "      \"negativeSign\": \"-\",\n" +
                "      \"positiveSign\": \"+\",\n" +
                "      \"zeroDigit\": \"0\",\n" +
                "      \"currencySymbol\": \"¤\",\n" +
                "      \"decimalSeparator\": \".\",\n" +
                "      \"exponentSymbol\": \"E\",\n" +
                "      \"groupSeparator\": \",\",\n" +
                "      \"infinitySymbol\": \"∞\",\n" +
                "      \"monetaryDecimalSeparator\": \".\",\n" +
                "      \"nanSymbol\": \"NaN\",\n" +
                "      \"percentSymbol\": \"%\",\n" +
                "      \"permillSymbol\": \"‰\"\n" +
                "    }\n" +
                "  },\n" +
                "  {\n" +
                "    \"locale\": \"en-AU\",\n" +
                "    \"text\": \"English (Australia)\",\n" +
                "    \"decimalNumberSymbols\": {\n" +
                "      \"negativeSign\": \"-\",\n" +
                "      \"positiveSign\": \"+\",\n" +
                "      \"zeroDigit\": \"0\",\n" +
                "      \"currencySymbol\": \"$\",\n" +
                "      \"decimalSeparator\": \".\",\n" +
                "      \"exponentSymbol\": \"e\",\n" +
                "      \"groupSeparator\": \",\",\n" +
                "      \"infinitySymbol\": \"∞\",\n" +
                "      \"monetaryDecimalSeparator\": \".\",\n" +
                "      \"nanSymbol\": \"NaN\",\n" +
                "      \"percentSymbol\": \"%\",\n" +
                "      \"permillSymbol\": \"‰\"\n" +
                "    }\n" +
                "  },\n" +
                "  {\n" +
                "    \"locale\": \"en-NZ\",\n" +
                "    \"text\": \"English (New Zealand)\",\n" +
                "    \"decimalNumberSymbols\": {\n" +
                "      \"negativeSign\": \"-\",\n" +
                "      \"positiveSign\": \"+\",\n" +
                "      \"zeroDigit\": \"0\",\n" +
                "      \"currencySymbol\": \"$\",\n" +
                "      \"decimalSeparator\": \".\",\n" +
                "      \"exponentSymbol\": \"E\",\n" +
                "      \"groupSeparator\": \",\",\n" +
                "      \"infinitySymbol\": \"∞\",\n" +
                "      \"monetaryDecimalSeparator\": \".\",\n" +
                "      \"nanSymbol\": \"NaN\",\n" +
                "      \"percentSymbol\": \"%\",\n" +
                "      \"permillSymbol\": \"‰\"\n" +
                "    }\n" +
                "  }\n" +
                "]",
            this.createJsonNodeMarshallingValue()
        );
    }

    @Test
    public void testMarshallUnmarshallAllAvailableDecimalNumberSymbolsHateosResources() {
        final SortedSet<DecimalNumberSymbolsHateosResource> set = SortedSets.tree();
        set.addAll(
            Arrays.stream(
                    Locale.getAvailableLocales()
                ).filter(l -> false == l.getDisplayName().isEmpty() && false == l.getLanguage().contains("ar") // BUG: JRE has some AR locales with with RTL \\u200E and not the actual printable char.
                ).map(DecimalNumberSymbolsHateosResource::fromLocale)
                .collect(Collectors.toList())
        );

        this.checkNotEquals(
            SortedSets.empty(),
            set
        );

        this.marshallUnmarshallTwiceAndCheck(
            DecimalNumberSymbolsHateosResourceSet.withCopy(set)
        );
    }

    @Override
    public JsonNodeMarshaller<DecimalNumberSymbolsHateosResourceSet, JsonNodeMarshallContext> createJsonMarshaller() {
        return (final DecimalNumberSymbolsHateosResourceSet set,
                final JsonNodeMarshallContext context) -> context.marshall(set);
    }

    @Override
    public DecimalNumberSymbolsHateosResourceSet unmarshall(final JsonNode jsonNode,
                                                            final JsonNodeUnmarshallContext context) {
        return DecimalNumberSymbolsHateosResourceSet.unmarshall(
            jsonNode,
            context
        );
    }

    @Override
    public DecimalNumberSymbolsHateosResourceSet createJsonNodeMarshallingValue() {
        return this.createSet();
    }

    @Override
    public Class<DecimalNumberSymbolsHateosResourceSet> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // class............................................................................................................

    @Override
    public Class<DecimalNumberSymbolsHateosResourceSet> type() {
        return DecimalNumberSymbolsHateosResourceSet.class;
    }
}