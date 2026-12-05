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

package walkingkooka.spreadsheet.server.parser;

import org.junit.jupiter.api.Test;
import walkingkooka.collect.list.Lists;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterName;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterProvider;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterSample;
import walkingkooka.spreadsheet.meta.HasSpreadsheetMetadataTesting;
import walkingkooka.spreadsheet.parser.provider.SpreadsheetParserName;
import walkingkooka.spreadsheet.parser.provider.SpreadsheetParserSelector;
import walkingkooka.spreadsheet.parser.provider.SpreadsheetParserSelectorToken;
import walkingkooka.spreadsheet.parser.provider.SpreadsheetParserSelectorTokenAlternative;
import walkingkooka.test.ParseStringTesting;
import walkingkooka.text.printer.TreePrintableTesting;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;

public final class SpreadsheetParserSelectorEditTest implements ParseStringTesting<SpreadsheetParserSelectorEdit>,
    TreePrintableTesting,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<SpreadsheetParserSelectorEdit, JsonNodeMarshallContext>, SpreadsheetParserSelectorEdit, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<SpreadsheetParserSelectorEdit>,
    JsonNodeMarshallerUnmarshallerTesting<SpreadsheetParserSelectorEdit, JsonNodeMarshallUnmarshallContext>,
    HasSpreadsheetMetadataTesting,
    PublicClassTesting<SpreadsheetParserSelectorEdit> {

    @Test
    public void testParseWithNullContextFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetParserSelectorEdit.parse(
                "",
                null
            )
        );
    }

    @Override
    public void testParseStringEmptyFails() {
        throw new UnsupportedOperationException();
    }

    @Test
    public void testParseStringEmpty() {
        this.parseStringAndCheck(
            "",
            SpreadsheetParserSelectorEdit.with(
                Optional.empty(), // selector
                "Empty \"text\"",
                Lists.empty(),
                Optional.empty(),
                Lists.empty()
            )
        );
    }

    @Test
    public void testParseInvalidSpreadsheetParserName() {
        this.parseStringAndCheck(
            "12",
            SpreadsheetParserSelectorEdit.with(
                Optional.empty(),
                "Invalid \"SpreadsheetParserName\" character '1' at 0",
                Lists.empty(),
                Optional.empty(),
                Lists.empty()
            )
        );
    }

    @Test
    public void testParseOnlySpreadsheetParserName() {
        this.parseStringAndCheck(
            SpreadsheetParserName.DATE.value(),
            SpreadsheetParserSelectorEdit.with(
                Optional.of(
                    SpreadsheetParserName.DATE.setValueText("")
                ),
                "Empty \"text\"",
                Lists.empty(),
                Optional.empty(),
                dateFormatSamples("")
            )
        );
    }

    @Test
    public void testParseSpreadsheetParserNameInvalidPattern() {
        final String selector = SpreadsheetParserName.DATE + " !";

        final IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> SpreadsheetParserSelector.parse(selector)
                .spreadsheetParsePattern()
        );

        this.parseStringAndCheck(
            selector,
            SpreadsheetParserSelectorEdit.with(
                Optional.of(
                    SpreadsheetParserName.DATE.setValueText("!")
                ),
                thrown.getMessage(),
                Lists.empty(),
                Optional.empty(),
                dateFormatSamples("!")
            )
        );
    }

    @Test
    public void testParse() {
        this.parseStringAndCheck(
            SpreadsheetParserName.DATE + " yyyy",
            SpreadsheetParserSelectorEdit.with(
                Optional.of(
                    SpreadsheetParserName.DATE.setValueText("yyyy")
                ),
                "",
                Lists.of(
                    SpreadsheetParserSelectorToken.with(
                        "yyyy",
                        "yyyy",
                        Lists.of(
                            SpreadsheetParserSelectorTokenAlternative.with(
                                "yy",
                                "yy"
                            )
                        )
                    )
                ),
                Optional.of(
                    SpreadsheetParserSelectorToken.with(
                        "",
                        "",
                        Lists.of(
                            SpreadsheetParserSelectorTokenAlternative.with(
                                "d",
                                "d"
                            ),
                            SpreadsheetParserSelectorTokenAlternative.with(
                                "dd",
                                "dd"
                            ),
                            SpreadsheetParserSelectorTokenAlternative.with(
                                "ddd",
                                "ddd"
                            ),
                            SpreadsheetParserSelectorTokenAlternative.with(
                                "dddd",
                                "dddd"
                            ),
                            SpreadsheetParserSelectorTokenAlternative.with(
                                "m",
                                "m"
                            ),
                            SpreadsheetParserSelectorTokenAlternative.with(
                                "mm",
                                "mm"
                            ),
                            SpreadsheetParserSelectorTokenAlternative.with(
                                "mmm",
                                "mmm"
                            ),
                            SpreadsheetParserSelectorTokenAlternative.with(
                                "mmmm",
                                "mmmm"
                            ),
                            SpreadsheetParserSelectorTokenAlternative.with(
                                "mmmmm",
                                "mmmmm"
                            )
                        )
                    )
                ),
                dateFormatSamples("yyyy")
            )
        );
    }

    @Override
    public SpreadsheetParserSelectorEdit parseString(final String selector) {
        return SpreadsheetParserSelectorEdit.parse(
            selector,
            SpreadsheetParserSelectorEditContexts.basic(
                SPREADSHEET_PARSER_PROVIDER,
                SPREADSHEET_PARSER_CONTEXT,
                SPREADSHEET_FORMATTER_CONTEXT,
                SPREADSHEET_FORMATTER_PROVIDER,
                PROVIDER_CONTEXT
            )
        );
    }

    private static List<SpreadsheetFormatterSample> dateFormatSamples(final String text) {
        return SPREADSHEET_FORMATTER_PROVIDER.spreadsheetFormatterSamples(
            SpreadsheetFormatterName.DATE.setValueText(text),
            SpreadsheetFormatterProvider.INCLUDE_SAMPLES,
            SPREADSHEET_FORMATTER_PROVIDER_SAMPLES_CONTEXT
        );
    }

    // TreePrintable....................................................................................................

    @Test
    public void testTreePrint() {
        this.treePrintAndCheck(
            this.parseString("date yyyy/mm/dd"),
            "SpreadsheetParserSelectorEdit\n" +
                "  selector\n" +
                "    date\n" +
                "      \"yyyy/mm/dd\"\n" +
                "  text-components\n" +
                "    yyyy\n" +
                "    yyyy\n" +
                "      yy\n" +
                "      yy\n" +
                "    /\n" +
                "    /\n" +
                "    mm\n" +
                "    mm\n" +
                "      m\n" +
                "      m\n" +
                "      mmm\n" +
                "      mmm\n" +
                "      mmmm\n" +
                "      mmmm\n" +
                "      mmmmm\n" +
                "      mmmmm\n" +
                "    /\n" +
                "    /\n" +
                "    dd\n" +
                "    dd\n" +
                "      d\n" +
                "      d\n" +
                "      ddd\n" +
                "      ddd\n" +
                "      dddd\n" +
                "      dddd\n" +
                "  next\n" +
                "    \n" +
                "    \n" +
                "      m\n" +
                "      m\n" +
                "      mm\n" +
                "      mm\n" +
                "      mmm\n" +
                "      mmm\n" +
                "      mmmm\n" +
                "      mmmm\n" +
                "      mmmmm\n" +
                "      mmmmm\n" +
                "      yy\n" +
                "      yy\n" +
                "      yyyy\n" +
                "      yyyy\n" +
                "  samples\n" +
                "    Short\n" +
                "      date\n" +
                "        \"d/m/yy\"\n" +
                "      Text \"31/12/99\"\n" +
                "    Medium\n" +
                "      date\n" +
                "        \"d mmm yyyy\"\n" +
                "      Text \"31 Dec. 1999\"\n" +
                "    Long\n" +
                "      date\n" +
                "        \"d mmmm yyyy\"\n" +
                "      Text \"31 December 1999\"\n" +
                "    Full\n" +
                "      date\n" +
                "        \"dddd, d mmmm yyyy\"\n" +
                "      Text \"Friday, 31 December 1999\"\n" +
                "    Sample\n" +
                "      date\n" +
                "        \"yyyy/mm/dd\"\n" +
                "      Text \"1999/12/31\"\n"
        );
    }

    // json............................................................................................................

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            this.createJsonNodeMarshallingValue(),
            "{\n" +
                "  \"selector\": \"date dd/mm/yyyy\",\n" +
                "  \"message\": \"\",\n" +
                "  \"tokens\": [\n" +
                "    {\n" +
                "      \"label\": \"dd\",\n" +
                "      \"text\": \"dd\",\n" +
                "      \"alternatives\": [\n" +
                "        {\n" +
                "          \"label\": \"d\",\n" +
                "          \"text\": \"d\"\n" +
                "        },\n" +
                "        {\n" +
                "          \"label\": \"ddd\",\n" +
                "          \"text\": \"ddd\"\n" +
                "        },\n" +
                "        {\n" +
                "          \"label\": \"dddd\",\n" +
                "          \"text\": \"dddd\"\n" +
                "        }\n" +
                "      ]\n" +
                "    },\n" +
                "    {\n" +
                "      \"label\": \"/\",\n" +
                "      \"text\": \"/\"\n" +
                "    },\n" +
                "    {\n" +
                "      \"label\": \"mm\",\n" +
                "      \"text\": \"mm\",\n" +
                "      \"alternatives\": [\n" +
                "        {\n" +
                "          \"label\": \"m\",\n" +
                "          \"text\": \"m\"\n" +
                "        },\n" +
                "        {\n" +
                "          \"label\": \"mmm\",\n" +
                "          \"text\": \"mmm\"\n" +
                "        },\n" +
                "        {\n" +
                "          \"label\": \"mmmm\",\n" +
                "          \"text\": \"mmmm\"\n" +
                "        },\n" +
                "        {\n" +
                "          \"label\": \"mmmmm\",\n" +
                "          \"text\": \"mmmmm\"\n" +
                "        }\n" +
                "      ]\n" +
                "    },\n" +
                "    {\n" +
                "      \"label\": \"/\",\n" +
                "      \"text\": \"/\"\n" +
                "    },\n" +
                "    {\n" +
                "      \"label\": \"yyyy\",\n" +
                "      \"text\": \"yyyy\",\n" +
                "      \"alternatives\": [\n" +
                "        {\n" +
                "          \"label\": \"yy\",\n" +
                "          \"text\": \"yy\"\n" +
                "        }\n" +
                "      ]\n" +
                "    }\n" +
                "  ],\n" +
                "  \"next\": {\n" +
                "    \"alternatives\": [\n" +
                "      {\n" +
                "        \"label\": \"d\",\n" +
                "        \"text\": \"d\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"label\": \"dd\",\n" +
                "        \"text\": \"dd\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"label\": \"ddd\",\n" +
                "        \"text\": \"ddd\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"label\": \"dddd\",\n" +
                "        \"text\": \"dddd\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"label\": \"m\",\n" +
                "        \"text\": \"m\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"label\": \"mm\",\n" +
                "        \"text\": \"mm\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"label\": \"mmm\",\n" +
                "        \"text\": \"mmm\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"label\": \"mmmm\",\n" +
                "        \"text\": \"mmmm\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"label\": \"mmmmm\",\n" +
                "        \"text\": \"mmmmm\"\n" +
                "      }\n" +
                "    ]\n" +
                "  },\n" +
                "  \"samples\": [\n" +
                "    {\n" +
                "      \"label\": \"Short\",\n" +
                "      \"selector\": \"date d/m/yy\",\n" +
                "      \"value\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"value\": \"31/12/99\"\n" +
                "      }\n" +
                "    },\n" +
                "    {\n" +
                "      \"label\": \"Medium\",\n" +
                "      \"selector\": \"date d mmm yyyy\",\n" +
                "      \"value\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"value\": \"31 Dec. 1999\"\n" +
                "      }\n" +
                "    },\n" +
                "    {\n" +
                "      \"label\": \"Long\",\n" +
                "      \"selector\": \"date d mmmm yyyy\",\n" +
                "      \"value\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"value\": \"31 December 1999\"\n" +
                "      }\n" +
                "    },\n" +
                "    {\n" +
                "      \"label\": \"Full\",\n" +
                "      \"selector\": \"date dddd, d mmmm yyyy\",\n" +
                "      \"value\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"value\": \"Friday, 31 December 1999\"\n" +
                "      }\n" +
                "    },\n" +
                "    {\n" +
                "      \"label\": \"Sample\",\n" +
                "      \"selector\": \"date dd/mm/yyyy\",\n" +
                "      \"value\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"value\": \"31/12/1999\"\n" +
                "      }\n" +
                "    }\n" +
                "  ]\n" +
                "}"
        );
    }

    @Test
    public void testUnmarshall() {
        this.unmarshallAndCheck(
            "{\n" +
                "  \"selector\": \"date dd/mm/yyyy\",\n" +
                "  \"message\": \"\",\n" +
                "  \"tokens\": [\n" +
                "    {\n" +
                "      \"label\": \"dd\",\n" +
                "      \"text\": \"dd\",\n" +
                "      \"alternatives\": [\n" +
                "        {\n" +
                "          \"label\": \"d\",\n" +
                "          \"text\": \"d\"\n" +
                "        },\n" +
                "        {\n" +
                "          \"label\": \"ddd\",\n" +
                "          \"text\": \"ddd\"\n" +
                "        },\n" +
                "        {\n" +
                "          \"label\": \"dddd\",\n" +
                "          \"text\": \"dddd\"\n" +
                "        }\n" +
                "      ]\n" +
                "    },\n" +
                "    {\n" +
                "      \"label\": \"/\",\n" +
                "      \"text\": \"/\"\n" +
                "    },\n" +
                "    {\n" +
                "      \"label\": \"mm\",\n" +
                "      \"text\": \"mm\",\n" +
                "      \"alternatives\": [\n" +
                "        {\n" +
                "          \"label\": \"m\",\n" +
                "          \"text\": \"m\"\n" +
                "        },\n" +
                "        {\n" +
                "          \"label\": \"mmm\",\n" +
                "          \"text\": \"mmm\"\n" +
                "        },\n" +
                "        {\n" +
                "          \"label\": \"mmmm\",\n" +
                "          \"text\": \"mmmm\"\n" +
                "        },\n" +
                "        {\n" +
                "          \"label\": \"mmmmm\",\n" +
                "          \"text\": \"mmmmm\"\n" +
                "        }\n" +
                "      ]\n" +
                "    },\n" +
                "    {\n" +
                "      \"label\": \"/\",\n" +
                "      \"text\": \"/\"\n" +
                "    },\n" +
                "    {\n" +
                "      \"label\": \"yyyy\",\n" +
                "      \"text\": \"yyyy\",\n" +
                "      \"alternatives\": [\n" +
                "        {\n" +
                "          \"label\": \"yy\",\n" +
                "          \"text\": \"yy\"\n" +
                "        }\n" +
                "      ]\n" +
                "    }\n" +
                "  ],\n" +
                "  \"next\": {\n" +
                "    \"alternatives\": [\n" +
                "      {\n" +
                "        \"label\": \"d\",\n" +
                "        \"text\": \"d\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"label\": \"dd\",\n" +
                "        \"text\": \"dd\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"label\": \"ddd\",\n" +
                "        \"text\": \"ddd\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"label\": \"dddd\",\n" +
                "        \"text\": \"dddd\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"label\": \"m\",\n" +
                "        \"text\": \"m\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"label\": \"mm\",\n" +
                "        \"text\": \"mm\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"label\": \"mmm\",\n" +
                "        \"text\": \"mmm\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"label\": \"mmmm\",\n" +
                "        \"text\": \"mmmm\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"label\": \"mmmmm\",\n" +
                "        \"text\": \"mmmmm\"\n" +
                "      }\n" +
                "    ]\n" +
                "  },\n" +
                "  \"samples\": [\n" +
                "    {\n" +
                "      \"label\": \"Short\",\n" +
                "      \"selector\": \"date d/m/yy\",\n" +
                "      \"value\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"value\": \"31/12/99\"\n" +
                "      }\n" +
                "    },\n" +
                "    {\n" +
                "      \"label\": \"Medium\",\n" +
                "      \"selector\": \"date d mmm yyyy\",\n" +
                "      \"value\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"value\": \"31 Dec. 1999\"\n" +
                "      }\n" +
                "    },\n" +
                "    {\n" +
                "      \"label\": \"Long\",\n" +
                "      \"selector\": \"date d mmmm yyyy\",\n" +
                "      \"value\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"value\": \"31 December 1999\"\n" +
                "      }\n" +
                "    },\n" +
                "    {\n" +
                "      \"label\": \"Full\",\n" +
                "      \"selector\": \"date dddd, d mmmm yyyy\",\n" +
                "      \"value\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"value\": \"Friday, 31 December 1999\"\n" +
                "      }\n" +
                "    },\n" +
                "    {\n" +
                "      \"label\": \"Sample\",\n" +
                "      \"selector\": \"date dd/mm/yyyy\",\n" +
                "      \"value\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"value\": \"31/12/1999\"\n" +
                "      }\n" +
                "    }\n" +
                "  ]\n" +
                "}",
            this.createJsonNodeMarshallingValue()
        );
    }

    @Override
    public JsonNodeMarshaller<SpreadsheetParserSelectorEdit, JsonNodeMarshallContext> createJsonMarshaller() {
        return (final SpreadsheetParserSelectorEdit edit,
                final JsonNodeMarshallContext context) -> context.marshall(edit);
    }

    @Override
    public SpreadsheetParserSelectorEdit unmarshall(final JsonNode json,
                                                    final JsonNodeUnmarshallContext context) {
        return SpreadsheetParserSelectorEdit.unmarshall(
            json,
            context
        );
    }

    @Override
    public SpreadsheetParserSelectorEdit createJsonNodeMarshallingValue() {
        return this.parseString("date dd/mm/yyyy");
    }

    @Override
    public Class<SpreadsheetParserSelectorEdit> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetParserSelectorEdit> type() {
        return SpreadsheetParserSelectorEdit.class;
    }
}
