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

package walkingkooka.spreadsheet.server.datetimesymbols;

import org.junit.jupiter.api.Test;
import walkingkooka.compare.ComparableTesting2;
import walkingkooka.datetime.DateTimeSymbols;
import walkingkooka.datetime.HasDateTimeSymbolsTesting;
import walkingkooka.locale.LocaleLanguageTag;
import walkingkooka.net.http.server.hateos.HateosResourceTesting2;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.text.HasTextTesting;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerTesting2;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;

import java.text.DateFormatSymbols;
import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;

public final class DateTimeSymbolsHateosResourceTest implements HateosResourceTesting2<DateTimeSymbolsHateosResource, LocaleLanguageTag, JsonNodeMarshallUnmarshallContext>,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<DateTimeSymbolsHateosResource, JsonNodeMarshallContext>, DateTimeSymbolsHateosResource, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<DateTimeSymbolsHateosResource>,
    ComparableTesting2<DateTimeSymbolsHateosResource>,
    HasDateTimeSymbolsTesting,
    HasTextTesting,
    PublicClassTesting<DateTimeSymbolsHateosResource> {

    private final static Locale LOCALE = Locale.forLanguageTag("EN-AU");

    private final static LocaleLanguageTag LOCALE_TAG = LocaleLanguageTag.fromLocale(LOCALE);

    private final static String LOCALE_TEXT = "English (Australia)";

    @Test
    public void testWithNullLocaleLanguageTagFails() {
        assertThrows(
            NullPointerException.class,
            () -> DateTimeSymbolsHateosResource.with(
                null,
                LOCALE_TEXT,
                DATE_TIME_SYMBOLS
            )
        );
    }

    @Test
    public void testWithNullLocaleTextFails() {
        assertThrows(
            NullPointerException.class,
            () -> DateTimeSymbolsHateosResource.with(
                LOCALE_TAG,
                null,
                DATE_TIME_SYMBOLS
            )
        );
    }

    @Test
    public void testWithNullDateTimeSymbolsFails() {
        assertThrows(
            NullPointerException.class,
            () -> DateTimeSymbolsHateosResource.with(
                LOCALE_TAG,
                LOCALE_TEXT,
                null
            )
        );
    }

    @Test
    public void testWith() {
        final DateTimeSymbolsHateosResource resource = this.createHateosResource();

        this.checkEquals(
            "en-AU",
            resource.hateosLinkId()
        );
        this.textAndCheck(
            resource,
            LOCALE_TEXT
        );
        this.checkEquals(
            DATE_TIME_SYMBOLS,
            resource.value()
        );
    }

    @Override
    public DateTimeSymbolsHateosResource createHateosResource() {
        return DateTimeSymbolsHateosResource.with(
            LOCALE_TAG,
            LOCALE_TEXT,
            DATE_TIME_SYMBOLS
        );
    }

    // fromLocale.......................................................................................................

    @Test
    public void testFromLocaleWithNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> DateTimeSymbolsHateosResource.fromLocale(null)
        );
    }

    @Test
    public void testFromLocale() {
        final DateTimeSymbolsHateosResource resource = DateTimeSymbolsHateosResource.fromLocale(LOCALE);
        this.checkEquals(
            resource.id(),
            Optional.of(LOCALE_TAG)
        );

        this.checkEquals(
            DateTimeSymbols.fromDateFormatSymbols(
                new DateFormatSymbols(LOCALE)
            ),
            resource.value()
        );
    }

    // TreePrintable....................................................................................................

    @Test
    public void testTreePrintable() {
        this.treePrintAndCheck(
            this.createHateosResource(),
            "en-AU\n" +
                "  English (Australia)\n" +
                "  DateTimeSymbols\n" +
                "    ampms\n" +
                "      am\n" +
                "      pm\n" +
                "    monthNames\n" +
                "      January\n" +
                "      February\n" +
                "      March\n" +
                "      April\n" +
                "      May\n" +
                "      June\n" +
                "      July\n" +
                "      August\n" +
                "      September\n" +
                "      October\n" +
                "      November\n" +
                "      December\n" +
                "    monthNameAbbreviations\n" +
                "      Jan.\n" +
                "      Feb.\n" +
                "      Mar.\n" +
                "      Apr.\n" +
                "      May\n" +
                "      Jun.\n" +
                "      Jul.\n" +
                "      Aug.\n" +
                "      Sep.\n" +
                "      Oct.\n" +
                "      Nov.\n" +
                "      Dec.\n" +
                "    weekDayNames\n" +
                "      Sunday\n" +
                "      Monday\n" +
                "      Tuesday\n" +
                "      Wednesday\n" +
                "      Thursday\n" +
                "      Friday\n" +
                "      Saturday\n" +
                "    weekDayNameAbbreviations\n" +
                "      Sun.\n" +
                "      Mon.\n" +
                "      Tue.\n" +
                "      Wed.\n" +
                "      Thu.\n" +
                "      Fri.\n" +
                "      Sat.\n"
        );
    }

    // comparable.......................................................................................................

    @Test
    public void testComparableLess() {
        final Locale locale = Locale.FRANCE;

        this.compareToAndCheckLess(
            DateTimeSymbolsHateosResource.with(
                LocaleLanguageTag.fromLocale(locale),
                locale.getDisplayName(),
                DateTimeSymbols.fromDateFormatSymbols(
                    new DateFormatSymbols(locale)
                )
            )
        );
    }

    @Override
    public DateTimeSymbolsHateosResource createComparable() {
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
                "  \"dateTimeSymbols\": {\n" +
                "    \"ampms\": [\n" +
                "      \"am\",\n" +
                "      \"pm\"\n" +
                "    ],\n" +
                "    \"monthNames\": [\n" +
                "      \"January\",\n" +
                "      \"February\",\n" +
                "      \"March\",\n" +
                "      \"April\",\n" +
                "      \"May\",\n" +
                "      \"June\",\n" +
                "      \"July\",\n" +
                "      \"August\",\n" +
                "      \"September\",\n" +
                "      \"October\",\n" +
                "      \"November\",\n" +
                "      \"December\"\n" +
                "    ],\n" +
                "    \"monthNameAbbreviations\": [\n" +
                "      \"Jan.\",\n" +
                "      \"Feb.\",\n" +
                "      \"Mar.\",\n" +
                "      \"Apr.\",\n" +
                "      \"May\",\n" +
                "      \"Jun.\",\n" +
                "      \"Jul.\",\n" +
                "      \"Aug.\",\n" +
                "      \"Sep.\",\n" +
                "      \"Oct.\",\n" +
                "      \"Nov.\",\n" +
                "      \"Dec.\"\n" +
                "    ],\n" +
                "    \"weekDayNames\": [\n" +
                "      \"Sunday\",\n" +
                "      \"Monday\",\n" +
                "      \"Tuesday\",\n" +
                "      \"Wednesday\",\n" +
                "      \"Thursday\",\n" +
                "      \"Friday\",\n" +
                "      \"Saturday\"\n" +
                "    ],\n" +
                "    \"weekDayNameAbbreviations\": [\n" +
                "      \"Sun.\",\n" +
                "      \"Mon.\",\n" +
                "      \"Tue.\",\n" +
                "      \"Wed.\",\n" +
                "      \"Thu.\",\n" +
                "      \"Fri.\",\n" +
                "      \"Sat.\"\n" +
                "    ]\n" +
                "  }\n" +
                "}"
        );
    }

    @Override
    public JsonNodeMarshaller<DateTimeSymbolsHateosResource, JsonNodeMarshallContext> createJsonMarshaller() {
        return (final DateTimeSymbolsHateosResource dateTimeSymbolsHateosResource,
                final JsonNodeMarshallContext context) -> context.marshall(dateTimeSymbolsHateosResource);
    }

    @Override
    public DateTimeSymbolsHateosResource unmarshall(final JsonNode node,
                                                    final JsonNodeUnmarshallContext context) {
        return DateTimeSymbolsHateosResource.unmarshall(
            node,
            context
        );
    }

    @Override
    public DateTimeSymbolsHateosResource createJsonNodeMarshallingValue() {
        return this.createHateosResource();
    }

    @Override
    public Class<DateTimeSymbolsHateosResource> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // class............................................................................................................

    @Override
    public Class<DateTimeSymbolsHateosResource> type() {
        return DateTimeSymbolsHateosResource.class;
    }
}
