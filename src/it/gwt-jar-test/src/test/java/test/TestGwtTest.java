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

package test;

import com.google.gwt.junit.client.GWTTestCase;

import walkingkooka.Cast;
import walkingkooka.collect.list.Lists;
import walkingkooka.convert.BinaryNumberConverterFunctions;
import walkingkooka.convert.ConverterContexts;
import walkingkooka.convert.Converters;
import walkingkooka.convert.provider.ConverterSelector;
import walkingkooka.currency.CurrencyContexts;
import walkingkooka.currency.CurrencyLocaleContexts;
import walkingkooka.currency.provider.CurrencyExchangeRaterProviders;
import walkingkooka.environment.AuditInfo;
import walkingkooka.environment.EnvironmentContext;
import walkingkooka.environment.EnvironmentContexts;
import walkingkooka.locale.LocaleContexts;
import walkingkooka.logging.CanLog;
import walkingkooka.logging.CanLogs;
import walkingkooka.logging.LoggingLevel;
import walkingkooka.math.DecimalNumberContext;
import walkingkooka.math.DecimalNumberSymbols;
import walkingkooka.net.Url;
import walkingkooka.net.email.EmailAddress;
import walkingkooka.net.header.Accept;
import walkingkooka.net.header.CharsetName;
import walkingkooka.net.header.ETagComputers;
import walkingkooka.net.header.HasHateosContentType;
import walkingkooka.net.header.HttpHeaderName;
import walkingkooka.net.header.MediaType;
import walkingkooka.net.header.MediaTypeDetectors;
import walkingkooka.net.http.HttpEntity;
import walkingkooka.net.http.HttpMethod;
import walkingkooka.net.http.HttpProtocolVersion;
import walkingkooka.net.http.HttpStatusCode;
import walkingkooka.net.http.HttpTransport;
import walkingkooka.net.http.server.HttpHandler;
import walkingkooka.net.http.server.HttpHandlers;
import walkingkooka.net.http.server.HttpRequests;
import walkingkooka.net.http.server.HttpResponse;
import walkingkooka.net.http.server.HttpResponses;
import walkingkooka.net.http.server.HttpServer;
import walkingkooka.net.http.server.hateos.HateosHandlerContexts;
import walkingkooka.plugin.ProviderContext;
import walkingkooka.plugin.ProviderContexts;
import walkingkooka.spreadsheet.compare.provider.SpreadsheetComparatorAliasSet;
import walkingkooka.spreadsheet.compare.provider.SpreadsheetComparatorProviders;
import walkingkooka.spreadsheet.convert.provider.SpreadsheetConvertersConverterProviders;
import walkingkooka.spreadsheet.engine.SpreadsheetEngines;
import walkingkooka.spreadsheet.environment.SpreadsheetEnvironmentContext;
import walkingkooka.spreadsheet.environment.SpreadsheetEnvironmentContexts;
import walkingkooka.spreadsheet.export.provider.SpreadsheetExporterAliasSet;
import walkingkooka.spreadsheet.export.provider.SpreadsheetExporterProviders;
import walkingkooka.spreadsheet.expression.SpreadsheetExpressionFunctions;
import walkingkooka.spreadsheet.format.pattern.SpreadsheetPattern;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterAliasSet;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterProvider;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterProviders;
import walkingkooka.spreadsheet.importer.provider.SpreadsheetImporterAliasSet;
import walkingkooka.spreadsheet.importer.provider.SpreadsheetImporterProviders;
import walkingkooka.spreadsheet.meta.SpreadsheetId;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadata;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadataContexts;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadataLoaders;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadataPropertyName;
import walkingkooka.spreadsheet.meta.store.SpreadsheetMetadataStore;
import walkingkooka.spreadsheet.meta.store.SpreadsheetMetadataStores;
import walkingkooka.spreadsheet.parser.provider.SpreadsheetParserAliasSet;
import walkingkooka.spreadsheet.parser.provider.SpreadsheetParserProvider;
import walkingkooka.spreadsheet.parser.provider.SpreadsheetParserProviders;
import walkingkooka.spreadsheet.provider.SpreadsheetProviders;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.spreadsheet.server.FakeSpreadsheetServerContext;
import walkingkooka.spreadsheet.server.SpreadsheetHttpServer;
import walkingkooka.spreadsheet.server.SpreadsheetServerContexts;
import walkingkooka.spreadsheet.store.repo.SpreadsheetStoreRepositories;
import walkingkooka.storage.StorageContexts;
import walkingkooka.storage.StorageEnvironmentContexts;
import walkingkooka.storage.Storages;
import walkingkooka.terminal.server.TerminalServerContexts;
import walkingkooka.text.Indentation;
import walkingkooka.text.LineEnding;
import walkingkooka.text.TextPrinting;
import walkingkooka.tree.expression.ExpressionNumberKind;
import walkingkooka.tree.expression.function.provider.ExpressionFunctionProviders;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContexts;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContexts;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContexts;
import walkingkooka.tree.text.Length;
import walkingkooka.tree.text.TextStyle;
import walkingkooka.tree.text.TextStylePropertyName;
import walkingkooka.validation.form.provider.FormHandlerAliasSet;
import walkingkooka.validation.form.provider.FormHandlerProviders;
import walkingkooka.validation.form.provider.FormHandlerSelector;
import walkingkooka.validation.provider.ValidatorAliasSet;
import walkingkooka.validation.provider.ValidatorProviders;

import java.math.MathContext;
import java.math.RoundingMode;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.Locale;
import java.util.Optional;

@walkingkooka.j2cl.locale.LocaleAware
public class TestGwtTest extends GWTTestCase implements HasHateosContentType {

    @Override
    public String getModuleName() {
        return "test.Test";
    }

    public void testAssertEquals() {
        assertEquals(
            1,
            1
        );
    }

    private final static LocalDateTime NOW = LocalDateTime.of(
        1999,
        12,
        31,
        12,
        58,
        59
    );

    public void testCreateSpreadsheet() {
        final TestHttpServer httpServer = new TestHttpServer();
        spreadsheetHttpServer(httpServer);

        final HttpResponse response = HttpResponses.recording();

        httpServer.handler.handle(
            HttpRequests.value(
                HttpTransport.SECURED,
                HttpMethod.POST,
                Url.parseRelative("/api/spreadsheet"),
                HttpProtocolVersion.VERSION_1_0,
                HttpEntity.EMPTY.setAccept(
                    Accept.with(
                        Lists.of(HATEOS_CONTENT_TYPE)
                    )
                )
            ),
            response,
            new FakeSpreadsheetServerContext()
        );

        checkEquals(
            Optional.of(
                HttpStatusCode.CREATED.status()
            ),
            response.status(),
            "POST /api/spreadsheet status"
        );

        checkEquals(
            HttpEntity.EMPTY.setContentType(
                    MediaType.APPLICATION_JSON.setCharset(CharsetName.UTF_8)
                ).addHeader(
                    HttpHeaderName.with("X-Content-Type-Name"),
                    Cast.to(SpreadsheetMetadata.class.getSimpleName())
                ).setLastModified(NOW)
                .setBodyText(
                    "{\n" +
                        "    \"spreadsheetId\": \"1\",\n" +
                        "    \"auditInfo\": {\n" +
                        "        \"createdBy\": \"user@example.com\",\n" +
                        "        \"createdTimestamp\": \"1999-12-31T12:58:59\",\n" +
                        "        \"modifiedBy\": \"user@example.com\",\n" +
                        "        \"modifiedTimestamp\": \"1999-12-31T12:58:59\"\n" +
                        "    },\n" +
                        "    \"cellCharacterWidth\": 10,\n" +
                        "    \"comparators\": \"\",\n" +
                        "    \"converters\": \"binary, binary-to-text, boolean, boolean-to-text, collection, collection-to, collection-to-list, color, color-to-number, csv, currency, currency-code-to-currency, currency-value-to, currency-value-to-number, date-time, date-time-symbols, decimal-number-symbols, environment, environment-to-binary, environment-to-text, error-throwing, error-to-error, error-to-number, expression, form-and-validation, format-pattern-to-string, json, json-node-to, locale, locale-to-text, logging, net, never, null-to-number, number, number-to-color, number-to-currency-value, number-to-number, number-to-text, object-to-text, optional-to, pipe-string-list, plugins, properties, properties-to-date-time-symbols, properties-to-decimal-number-symbols, properties-to-spreadsheet-metadata, properties-to-text-style, semi-colon-string-list, simple, spreadsheet-cell-set, spreadsheet-id-to-spreadsheet-metadata, spreadsheet-metadata, spreadsheet-metadata-to-text, spreadsheet-selection, spreadsheet-selection-to-spreadsheet-selection, spreadsheet-selection-to-text, storage, storage-binary-to-storage-value-binary, storage-binary-to-storage-value-csv, storage-binary-to-storage-value-environment, storage-binary-to-storage-value-expression, storage-binary-to-storage-value-json, storage-binary-to-storage-value-pipe-string-list, storage-binary-to-storage-value-properties, storage-binary-to-storage-value-semi-colon-string-list, storage-binary-to-storage-value-tsv, storage-binary-to-storage-value-txt, storage-value-info-list-to-text, storage-value-to-multi-line-text-csv, storage-value-to-multi-line-text-environment, storage-value-to-multi-line-text-expression, storage-value-to-multi-line-text-json, storage-value-to-multi-line-text-pipe-string-list, storage-value-to-multi-line-text-properties, storage-value-to-multi-line-text-semi-colon-string-list, storage-value-to-multi-line-text-tsv, storage-value-to-multi-line-text-txt, storage-value-to-storage-binary-binary, storage-value-to-storage-binary-csv, storage-value-to-storage-binary-environment, storage-value-to-storage-binary-expression, storage-value-to-storage-binary-json, storage-value-to-storage-binary-multi-line-text, storage-value-to-storage-binary-pipe-string-list, storage-value-to-storage-binary-properties, storage-value-to-storage-binary-semi-colon-string-list, storage-value-to-storage-binary-tsv, storage-value-to-storage-binary-txt, style, system, template, text, text-node, text-to-binary, text-to-boolean-list, text-to-border, text-to-charset, text-to-color, text-to-converter-selector, text-to-csv-string-list, text-to-currency, text-to-currency-code, text-to-currency-exchange-rater-selector, text-to-currency-value, text-to-date-list, text-to-date-time-list, text-to-email-address, text-to-environment, text-to-environment-value-name, text-to-error, text-to-expression, text-to-expression-function-selector, text-to-flag, text-to-form-name, text-to-has-host-address, text-to-host-address, text-to-indentation, text-to-json-node, text-to-json-pointer, text-to-json-selector, text-to-line-ending, text-to-locale, text-to-locale-language-tag, text-to-logging-level, text-to-margin, text-to-media-type, text-to-number-list, text-to-object, text-to-padding, text-to-path, text-to-pipe-string-list, text-to-properties, text-to-semi-colon-string-list, text-to-spreadsheet-comparator-selector, text-to-spreadsheet-formatter-selector, text-to-spreadsheet-id, text-to-spreadsheet-metadata, text-to-spreadsheet-metadata-color, text-to-spreadsheet-metadata-property-name, text-to-spreadsheet-name, text-to-spreadsheet-parser-selector, text-to-spreadsheet-selection, text-to-spreadsheet-text, text-to-storage-path, text-to-string-list, text-to-template-value-name, text-to-text, text-to-text-node, text-to-text-style, text-to-text-style-property-name, text-to-time-list, text-to-tsv-string-list, text-to-url, text-to-url-fragment, text-to-url-query-string, text-to-validation-error, text-to-validator-selector, text-to-value-type, text-to-web-color-name, text-to-zone-offset, to-binary, to-boolean, to-color, to-color-properties, to-csv-string-list, to-currency, to-currency-code, to-currency-value, to-date-time-symbols, to-decimal-number-symbols, to-environment, to-expression, to-formatter-selector, to-has-host-address, to-host-address, to-json-node, to-locale, to-locale-language-tag, to-multi-line-text, to-number, to-parser-selector, to-pipe-string-list, to-properties, to-semi-colon-string-list, to-spreadsheet-id, to-spreadsheet-selection, to-style, to-styleable, to-text, to-text-node, to-tsv-string-list, to-validation-checkbox, to-validation-choice, to-validation-choice-list, to-validation-error-list, to-validator-selector, to-value, to-value-type, tsv, url, url-to-hyperlink, url-to-image, value\",\n" +
                        "    \"dateFormatter\": \"date DD/MM/YYYY\",\n" +
                        "    \"dateOffset\": \"0\",\n" +
                        "    \"dateParser\": \"date DD/MM/YYYYDDMMYYYY\",\n" +
                        "    \"dateTimeFormatter\": \"date-time DD/MM/YYYY hh:mm\",\n" +
                        "    \"dateTimeParser\": \"date-time DD/MM/YYYY hh:mmDDMMYYYYHHMMDDMMYYYY HHMM\",\n" +
                        "    \"decimalNumberDigitCount\": 9,\n" +
                        "    \"decimalNumberSymbols\": {\n" +
                        "        \"negativeSign\": \"-\",\n" +
                        "        \"positiveSign\": \"+\",\n" +
                        "        \"zeroDigit\": \"0\",\n" +
                        "        \"currencySymbol\": \"$AUD\",\n" +
                        "        \"decimalSeparator\": \".\",\n" +
                        "        \"exponentSymbol\": \"E\",\n" +
                        "        \"groupSeparator\": \",\",\n" +
                        "        \"infinitySymbol\": \"Infinity!\",\n" +
                        "        \"monetaryDecimalSeparator\": \".\",\n" +
                        "        \"nanSymbol\": \"Nan!\",\n" +
                        "        \"percentSymbol\": \"%\",\n" +
                        "        \"permillSymbol\": \"^\"\n" +
                        "    },\n" +
                        "    \"defaultFormHandler\": \"non-null\",\n" +
                        "    \"defaultYear\": 1900,\n" +
                        "    \"exporters\": \"\",\n" +
                        "    \"expressionNumberKind\": \"DOUBLE\",\n" +
                        "    \"formatters\": \"simple\",\n" +
                        "    \"formattingConverter\": \"simple\",\n" +
                        "    \"formHandlers\": \"basic\",\n" +
                        "    \"formulaConverter\": \"collection(null-to-number, simple, text, number, value)\",\n" +
                        "    \"formulaFunctions\": \"@\",\n" +
                        "    \"frozenColumns\": \"A:B\",\n" +
                        "    \"frozenRows\": \"1:2\",\n" +
                        "    \"functions\": \"@\",\n" +
                        "    \"importers\": \"\",\n" +
                        "    \"locale\": \"en-AU\",\n" +
                        "    \"numberFormatter\": \"number #0.0\",\n" +
                        "    \"numberParser\": \"number #\",\n" +
                        "    \"parsers\": \"\",\n" +
                        "    \"precision\": 123,\n" +
                        "    \"roundingMode\": \"FLOOR\",\n" +
                        "    \"style\": \"height: 50px; width: 50px\",\n" +
                        "    \"textFormatter\": \"text @@\",\n" +
                        "    \"timeFormatter\": \"time hh:mm\",\n" +
                        "    \"timeParser\": \"time hh:mmhh:mm:ss.000\",\n" +
                        "    \"twoDigitYear\": 31,\n" +
                        "    \"validationFunctions\": \"@\",\n" +
                        "    \"validationValidators\": \"\",\n" +
                        "    \"validators\": \"\",\n" +
                        "    \"valueSeparator\": \",\"\n" +
                        "}"
                ).setContentLength(),
            response.entity(),
            "POST /api/spreadsheet response"
        );
    }

    private static SpreadsheetHttpServer spreadsheetHttpServer(final TestHttpServer httpServer) {
        final SpreadsheetId createdId = SpreadsheetId.with(1);
        final Locale locale = Locale.forLanguageTag("en-AU");

        final ExpressionNumberKind expressionNumberKind = ExpressionNumberKind.DOUBLE;

        final SpreadsheetMetadata metadata = SpreadsheetMetadata.EMPTY.set(SpreadsheetMetadataPropertyName.CELL_CHARACTER_WIDTH, 10)
            .set(SpreadsheetMetadataPropertyName.COMPARATORS, SpreadsheetComparatorAliasSet.EMPTY)
            .set(SpreadsheetMetadataPropertyName.CONVERTERS, SpreadsheetConvertersConverterProviders.ALL.aliasSet())
            .set(SpreadsheetMetadataPropertyName.DATE_FORMATTER, SpreadsheetPattern.parseDateFormatPattern("DD/MM/YYYY").spreadsheetFormatterSelector())
            .set(SpreadsheetMetadataPropertyName.DATE_OFFSET, Converters.JAVA_EPOCH_OFFSET)
            .set(SpreadsheetMetadataPropertyName.DATE_PARSER, SpreadsheetPattern.parseDateParsePattern("DD/MM/YYYYDDMMYYYY").spreadsheetParserSelector())
            .set(SpreadsheetMetadataPropertyName.DATE_TIME_FORMATTER, SpreadsheetPattern.parseDateTimeFormatPattern("DD/MM/YYYY hh:mm").spreadsheetFormatterSelector())
            .set(SpreadsheetMetadataPropertyName.DATE_TIME_PARSER, SpreadsheetPattern.parseDateTimeParsePattern("DD/MM/YYYY hh:mmDDMMYYYYHHMMDDMMYYYY HHMM").spreadsheetParserSelector())
            .set(
                SpreadsheetMetadataPropertyName.DECIMAL_NUMBER_DIGIT_COUNT,
                DecimalNumberContext.DEFAULT_NUMBER_DIGIT_COUNT
            ).set(
                SpreadsheetMetadataPropertyName.DECIMAL_NUMBER_SYMBOLS,
                DecimalNumberSymbols.with(
                    '-',
                    '+',
                    '0',
                    "$AUD",
                    '.',
                    "E",
                    ',',
                    "Infinity!",
                    '.',
                    "Nan!",
                    '%',
                    '^'
                )
            ).set(
                SpreadsheetMetadataPropertyName.DEFAULT_FORM_HANDLER,
                FormHandlerSelector.parse("non-null")
            ).set(SpreadsheetMetadataPropertyName.DEFAULT_YEAR, 1900)
            .set(SpreadsheetMetadataPropertyName.EXPORTERS, SpreadsheetExporterAliasSet.EMPTY)
            .set(SpreadsheetMetadataPropertyName.EXPRESSION_NUMBER_KIND, expressionNumberKind)
            .set(SpreadsheetMetadataPropertyName.FORM_HANDLERS, FormHandlerAliasSet.parse("basic"))
            .set(SpreadsheetMetadataPropertyName.FORMATTERS, SpreadsheetFormatterAliasSet.parse("simple"))
            .set(SpreadsheetMetadataPropertyName.FORMATTING_CONVERTER, ConverterSelector.parse("simple"))
            .set(SpreadsheetMetadataPropertyName.FORMULA_CONVERTER, ConverterSelector.parse("collection(null-to-number, simple, text, number, value)"))
            .set(SpreadsheetMetadataPropertyName.FORMULA_FUNCTIONS, SpreadsheetExpressionFunctions.EMPTY_ALIAS_SET)
            .set(SpreadsheetMetadataPropertyName.FROZEN_COLUMNS, SpreadsheetSelection.parseColumnRange("A:B"))
            .set(SpreadsheetMetadataPropertyName.FROZEN_ROWS, SpreadsheetSelection.parseRowRange("1:2"))
            .set(SpreadsheetMetadataPropertyName.FUNCTIONS, SpreadsheetExpressionFunctions.EMPTY_ALIAS_SET)
            .set(SpreadsheetMetadataPropertyName.IMPORTERS, SpreadsheetImporterAliasSet.EMPTY)
            .set(SpreadsheetMetadataPropertyName.LOCALE, locale)
            .set(SpreadsheetMetadataPropertyName.NUMBER_FORMATTER, SpreadsheetPattern.parseNumberFormatPattern("#0.0").spreadsheetFormatterSelector())
            .set(SpreadsheetMetadataPropertyName.NUMBER_PARSER, SpreadsheetPattern.parseNumberParsePattern("#").spreadsheetParserSelector())
            .set(SpreadsheetMetadataPropertyName.PARSERS, SpreadsheetParserAliasSet.EMPTY)
            .set(SpreadsheetMetadataPropertyName.PRECISION, 123)
            .set(SpreadsheetMetadataPropertyName.ROUNDING_MODE, RoundingMode.FLOOR)
            .set(SpreadsheetMetadataPropertyName.SPREADSHEET_ID, createdId)
            .set(
                SpreadsheetMetadataPropertyName.STYLE,
                TextStyle.EMPTY.set(TextStylePropertyName.WIDTH, Length.pixel(50.0))
                    .set(TextStylePropertyName.HEIGHT, Length.pixel(50.0)))
            .set(SpreadsheetMetadataPropertyName.TEXT_FORMATTER, SpreadsheetPattern.parseTextFormatPattern("@@").spreadsheetFormatterSelector())
            .set(SpreadsheetMetadataPropertyName.TIME_FORMATTER, SpreadsheetPattern.parseTimeFormatPattern("hh:mm").spreadsheetFormatterSelector())
            .set(SpreadsheetMetadataPropertyName.TIME_PARSER, SpreadsheetPattern.parseTimeParsePattern("hh:mmhh:mm:ss.000").spreadsheetParserSelector())
            .set(SpreadsheetMetadataPropertyName.TWO_DIGIT_YEAR, 31)
            .set(SpreadsheetMetadataPropertyName.VALIDATORS, ValidatorAliasSet.EMPTY)
            .set(SpreadsheetMetadataPropertyName.VALIDATION_FUNCTIONS, SpreadsheetExpressionFunctions.EMPTY_ALIAS_SET)
            .set(SpreadsheetMetadataPropertyName.VALIDATION_VALIDATORS, ValidatorAliasSet.EMPTY)
            .set(SpreadsheetMetadataPropertyName.VALUE_SEPARATOR, ',');

        final SpreadsheetMetadataStore metadataStore = SpreadsheetMetadataStores.treeMap();

        final SpreadsheetFormatterProvider spreadsheetFormatterProvider = SpreadsheetFormatterProviders.spreadsheetFormatters();
        final SpreadsheetParserProvider spreadsheetParserProvider = SpreadsheetParserProviders.spreadsheetParsePattern(
            spreadsheetFormatterProvider
        );

        final CanLog canLog = CanLogs.nullCanLog();
        final Charset charset = StandardCharsets.UTF_8;
        final LineEnding lineEnding = LineEnding.NL;
        final LoggingLevel loggingLevel = LoggingLevel.NONE;

        return SpreadsheetHttpServer.with(
            HttpHandlers.fake(), // public HttpHandler,
            (handler) -> {
                httpServer.handler = handler;
                return httpServer;
            },
            (final Optional<EmailAddress> user, final Optional<Locale> optionalLocale) -> {
                final EnvironmentContext environmentContext = EnvironmentContexts.map(
                    canLog,
                    charset,
                    Currency.getInstance("AUD"),
                    Indentation.SPACES4,
                    lineEnding,
                    optionalLocale.orElse(locale),
                    loggingLevel,
                    () -> NOW,
                    user
                );
                environmentContext.setEnvironmentValue(
                    SpreadsheetEnvironmentContext.SERVER_URL,
                    Url.parseAbsolute("https://example.com")
                );

                return SpreadsheetServerContexts.basic(
                    MediaTypeDetectors.fake(),
                    BinaryNumberConverterFunctions.fake(),
                    SpreadsheetEngines.fake(),
                    (id) -> Optional.of(
                        SpreadsheetStoreRepositories.treeMap(metadataStore)
                    ),
                    SpreadsheetProviders.basic(
                        SpreadsheetComparatorProviders.spreadsheetComparators(),
                        SpreadsheetConvertersConverterProviders.spreadsheetConverters(
                            (ProviderContext p) -> SpreadsheetMetadata.EMPTY.set(
                                SpreadsheetMetadataPropertyName.LOCALE,
                                locale
                            ).dateTimeConverter(
                                spreadsheetFormatterProvider,
                                spreadsheetParserProvider,
                                p
                            )
                        ), // converterProvider
                        CurrencyExchangeRaterProviders.fake(),
                        SpreadsheetExporterProviders.spreadsheetExport(),
                        ExpressionFunctionProviders.empty(SpreadsheetExpressionFunctions.NAME_CASE_SENSITIVITY),
                        spreadsheetFormatterProvider,
                        FormHandlerProviders.validation(),
                        SpreadsheetImporterProviders.spreadsheetImport(),
                        spreadsheetParserProvider,
                        ValidatorProviders.validators()
                    ),
                    CurrencyContexts.fake()
                        .setLocaleContext(
                            LocaleContexts.jre(locale)
                        ),
                    SpreadsheetEnvironmentContexts.basic(
                        SpreadsheetMetadataLoaders.fake(),
                        Storages.fake(),
                        StorageEnvironmentContexts.basic(environmentContext)
                    ),
                    SpreadsheetMetadataContexts.basic(
                        (e, dl) -> metadataStore.save(
                            metadata.set(
                                SpreadsheetMetadataPropertyName.AUDIT_INFO,
                                AuditInfo.create(
                                    e,
                                    NOW
                                )
                            )
                        ),
                        metadataStore
                    ),
                    HateosHandlerContexts.basic(
                        TextPrinting.with(
                            Indentation.SPACES2,
                            lineEnding
                        ).setCharset(charset),
                        ETagComputers.fake(),
                        JsonNodeMarshallUnmarshallContexts.basic(
                            JsonNodeMarshallContexts.basic(),
                            JsonNodeUnmarshallContexts.basic(
                                expressionNumberKind,
                                (String name)-> {
                                    throw new UnsupportedOperationException();
                                }, // CanParseEnvironmentValueName
                                CurrencyLocaleContexts.fake(), // CurrencyCodeLanguageTagContext
                                MathContext.DECIMAL32
                            )
                        ),
                        environmentContext // LoggingContext
                    ),
                    ProviderContexts.basic(
                        StorageContexts.basic(
                            ConverterContexts.fake(), // ConverterLike
                            MediaTypeDetectors.fake(),
                            Storages.fake(),
                            StorageEnvironmentContexts.basic(
                                EnvironmentContexts.map(
                                    canLog,
                                    charset,
                                    Currency.getInstance("AUD"),
                                    Indentation.SPACES4,
                                    lineEnding,
                                    locale,
                                    loggingLevel,
                                    LocalDateTime::now,
                                    user
                                )
                            )
                        )
                    ),
                    TerminalServerContexts.fake()
                );
            },
            (r) -> Optional.of(
                EmailAddress.parse("user@example.com")
            )
        );
    }

    static final class TestHttpServer implements HttpServer {

        TestHttpServer() {
        }

        @Override
        public void start() {

        }

        @Override
        public void stop() {

        }

        HttpHandler handler;
    }

    private static void checkEquals(final Object expected,
                                    final Object actual,
                                    final String message) {
        assertEquals(
            message,
            expected,
            actual
        );
    }
}

