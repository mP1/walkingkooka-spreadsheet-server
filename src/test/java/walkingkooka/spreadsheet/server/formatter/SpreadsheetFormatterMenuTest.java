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

package walkingkooka.spreadsheet.server.formatter;

import org.junit.jupiter.api.Test;
import walkingkooka.collect.list.Lists;
import walkingkooka.convert.ConverterContext;
import walkingkooka.plugin.PluginSelectorMenuLikeTesting;
import walkingkooka.plugin.ProviderContext;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.spreadsheet.format.SpreadsheetFormatterContext;
import walkingkooka.spreadsheet.format.SpreadsheetFormatterContextDelegator;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterName;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterProvider;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterProviderDelegator;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterProviderSamplesContext;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterSelector;
import walkingkooka.spreadsheet.meta.HasSpreadsheetMetadataTesting;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContextObjectPostProcessor;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContextPreProcessor;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;

import java.time.LocalDateTime;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertThrows;

public final class SpreadsheetFormatterMenuTest implements PluginSelectorMenuLikeTesting<SpreadsheetFormatterMenu, SpreadsheetFormatterSelector, SpreadsheetFormatterName>,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<SpreadsheetFormatterMenu, JsonNodeMarshallContext>, SpreadsheetFormatterMenu, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<SpreadsheetFormatterMenu>,
    JsonNodeMarshallerUnmarshallerTesting<SpreadsheetFormatterMenu, JsonNodeMarshallUnmarshallContext>,
    HasSpreadsheetMetadataTesting,
    PublicClassTesting<SpreadsheetFormatterMenu> {

    @Override
    public SpreadsheetFormatterMenu createPluginSelectorMenu(final String label,
                                                             final SpreadsheetFormatterSelector selector) {
        return SpreadsheetFormatterMenu.with(
            label,
            selector
        );
    }

    @Override
    public SpreadsheetFormatterSelector createPluginSelector() {
        return SpreadsheetFormatterSelector.DEFAULT_TEXT_FORMAT;
    }

    @Override
    public SpreadsheetFormatterSelector createDifferentPluginSelector() {
        return SpreadsheetFormatterName.DATE.setValueText("yyyy/mm");
    }

    // prepare..........................................................................................................

    @Test
    public void testPrepareWithContextFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetFormatterMenu.prepare(
                null
            )
        );
    }

    @Test
    public void testPrepare() {
        this.checkEquals(
            Lists.of(
                SpreadsheetFormatterMenu.with(
                    "Accounting",
                    SpreadsheetFormatterName.ACCOUNTING.setValueText("")
                ),
                SpreadsheetFormatterMenu.with(
                    "Currency",
                    SpreadsheetFormatterName.CURRENCY.setValueText("")
                ),
                SpreadsheetFormatterMenu.with(
                    "Short",
                    SpreadsheetFormatterName.DATE.setValueText("d/m/yy")
                ),
                SpreadsheetFormatterMenu.with(
                    "Medium",
                    SpreadsheetFormatterName.DATE.setValueText("d mmm yyyy")
                ),
                SpreadsheetFormatterMenu.with(
                    "Long",
                    SpreadsheetFormatterName.DATE.setValueText("d mmmm yyyy")
                ),
                SpreadsheetFormatterMenu.with(
                    "Full",
                    SpreadsheetFormatterName.DATE.setValueText("dddd, d mmmm yyyy")
                ),
                SpreadsheetFormatterMenu.with(
                    "Short",
                    SpreadsheetFormatterName.DATE_TIME.setValueText("d/m/yy, h:mm AM/PM")
                ),
                SpreadsheetFormatterMenu.with(
                    "Medium",
                    SpreadsheetFormatterName.DATE_TIME.setValueText("d mmm yyyy, h:mm:ss AM/PM")
                ),
                SpreadsheetFormatterMenu.with(
                    "Long",
                    SpreadsheetFormatterName.DATE_TIME.setValueText("d mmmm yyyy \\a\\t h:mm:ss AM/PM")
                ),
                SpreadsheetFormatterMenu.with(
                    "Full",
                    SpreadsheetFormatterName.DATE_TIME.setValueText("dddd, d mmmm yyyy \\a\\t h:mm:ss AM/PM")
                ),
                SpreadsheetFormatterMenu.with(
                    "Default",
                    SpreadsheetFormatterName.TEXT.setValueText("@")
                ),
                SpreadsheetFormatterMenu.with(
                    "Full Date",
                    SpreadsheetFormatterName.FULL_DATE.setValueText("")
                ),
                SpreadsheetFormatterMenu.with(
                    "Full Date Time",
                    SpreadsheetFormatterName.FULL_DATE_TIME.setValueText("")
                ),
                SpreadsheetFormatterMenu.with(
                    "Full Time",
                    SpreadsheetFormatterName.FULL_TIME.setValueText("")
                ),
                SpreadsheetFormatterMenu.with(
                    "General",
                    SpreadsheetFormatterName.GENERAL.setValueText("")
                ),
                SpreadsheetFormatterMenu.with(
                    "Long Date",
                    SpreadsheetFormatterName.LONG_DATE.setValueText("")
                ),
                SpreadsheetFormatterMenu.with(
                    "Long Date Time",
                    SpreadsheetFormatterName.LONG_DATE_TIME.setValueText("")
                ),
                SpreadsheetFormatterMenu.with(
                    "Long Time",
                    SpreadsheetFormatterName.LONG_TIME.setValueText("")
                ),
                SpreadsheetFormatterMenu.with(
                    "Medium Date",
                    SpreadsheetFormatterName.MEDIUM_DATE.setValueText("")
                ),
                SpreadsheetFormatterMenu.with(
                    "Medium Date Time",
                    SpreadsheetFormatterName.MEDIUM_DATE_TIME.setValueText("")
                ),
                SpreadsheetFormatterMenu.with(
                    "Medium Time",
                    SpreadsheetFormatterName.MEDIUM_TIME.setValueText("")
                ),
                SpreadsheetFormatterMenu.with(
                    "Number",
                    SpreadsheetFormatterName.NUMBER.setValueText("\"#,##0.###\"")
                ),
                SpreadsheetFormatterMenu.with(
                    "Integer",
                    SpreadsheetFormatterName.NUMBER.setValueText("#,##0")
                ),
                SpreadsheetFormatterMenu.with(
                    "Percent",
                    SpreadsheetFormatterName.NUMBER.setValueText("#,##0%")
                ),
                SpreadsheetFormatterMenu.with(
                    "Currency",
                    SpreadsheetFormatterName.NUMBER.setValueText("$#,##0.00")
                ),
                SpreadsheetFormatterMenu.with(
                    "Percent",
                    SpreadsheetFormatterName.PERCENT.setValueText("")
                ),
                SpreadsheetFormatterMenu.with(
                    "Scientific",
                    SpreadsheetFormatterName.SCIENTIFIC.setValueText("")
                ),
                SpreadsheetFormatterMenu.with(
                    "Short Date",
                    SpreadsheetFormatterName.SHORT_DATE.setValueText("")
                ),
                SpreadsheetFormatterMenu.with(
                    "Short Date Time",
                    SpreadsheetFormatterName.SHORT_DATE_TIME.setValueText("")
                ),
                SpreadsheetFormatterMenu.with(
                    "Short Time",
                    SpreadsheetFormatterName.SHORT_TIME.setValueText("")
                ),
                SpreadsheetFormatterMenu.with(
                    "Default",
                    SpreadsheetFormatterName.TEXT.setValueText("@")
                ),
                SpreadsheetFormatterMenu.with(
                    "Short",
                    SpreadsheetFormatterName.TIME.setValueText("h:mm AM/PM")
                ),
                SpreadsheetFormatterMenu.with(
                    "Long",
                    SpreadsheetFormatterName.TIME.setValueText("h:mm:ss AM/PM")
                )
            ),
            SpreadsheetFormatterMenu.prepare(
                new TestSpreadsheetFormatterMenuContext()
            ),
            "prepare"
        );
    }

    final static class TestSpreadsheetFormatterMenuContext implements SpreadsheetFormatterMenuContext,
        SpreadsheetFormatterProviderDelegator,
        SpreadsheetFormatterContextDelegator {

        @Override
        public Locale locale() {
            return PROVIDER_CONTEXT.locale();
        }

        @Override
        public SpreadsheetFormatterProviderSamplesContext setObjectPostProcessor(final JsonNodeMarshallContextObjectPostProcessor processor) {
            throw new UnsupportedOperationException();
        }

        @Override
        public SpreadsheetFormatterProviderSamplesContext setPreProcessor(final JsonNodeUnmarshallContextPreProcessor processor) {
            throw new UnsupportedOperationException();
        }

        @Override
        public SpreadsheetFormatterContext spreadsheetFormatterContext() {
            return SPREADSHEET_FORMATTER_CONTEXT;
        }

        @Override
        public SpreadsheetFormatterProvider spreadsheetFormatterProvider() {
            return SPREADSHEET_FORMATTER_PROVIDER;
        }

        @Override
        public ProviderContext providerContext() {
            return PROVIDER_CONTEXT;
        }

        @Override
        public ConverterContext converterLike() {
            return SPREADSHEET_FORMATTER_CONTEXT;
        }

        @Override
        public LocalDateTime now() {
            return SPREADSHEET_FORMATTER_CONTEXT.now();
        }
    }

    // json.............................................................................................................

    @Override
    public JsonNodeMarshaller<SpreadsheetFormatterMenu, JsonNodeMarshallContext> createJsonMarshaller() {
        return (final SpreadsheetFormatterMenu spreadsheetFormatterMenu,
                final JsonNodeMarshallContext context) -> context.marshall(spreadsheetFormatterMenu);
    }

    @Override
    public SpreadsheetFormatterMenu unmarshall(final JsonNode json,
                                               final JsonNodeUnmarshallContext context) {
        return SpreadsheetFormatterMenu.unmarshall(
            json,
            context
        );
    }

    @Override
    public SpreadsheetFormatterMenu createJsonNodeMarshallingValue() {
        return SpreadsheetFormatterMenu.with(
            "Label123",
            this.createPluginSelector()
        );
    }

    @Override
    public Class<SpreadsheetFormatterMenu> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetFormatterMenu> type() {
        return SpreadsheetFormatterMenu.class;
    }
}
