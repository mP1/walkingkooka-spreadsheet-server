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

package walkingkooka.spreadsheet.server;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import walkingkooka.Binary;
import walkingkooka.Cast;
import walkingkooka.Either;
import walkingkooka.ToStringTesting;
import walkingkooka.collect.list.Lists;
import walkingkooka.collect.map.Maps;
import walkingkooka.collect.set.Sets;
import walkingkooka.convert.ConverterLikeTesting;
import walkingkooka.convert.provider.ConverterInfo;
import walkingkooka.convert.provider.ConverterInfoSet;
import walkingkooka.convert.provider.ConverterSelector;
import walkingkooka.currency.provider.CurrencyExchangeRaterInfo;
import walkingkooka.currency.provider.CurrencyExchangeRaterInfoSet;
import walkingkooka.datetime.HasLastModified;
import walkingkooka.datetime.HasOptionalLastModified;
import walkingkooka.environment.AuditInfo;
import walkingkooka.net.RelativeUrl;
import walkingkooka.net.Url;
import walkingkooka.net.UrlPath;
import walkingkooka.net.UrlQueryString;
import walkingkooka.net.email.EmailAddress;
import walkingkooka.net.header.AcceptCharset;
import walkingkooka.net.header.AcceptEncoding;
import walkingkooka.net.header.AcceptEncodingValue;
import walkingkooka.net.header.ContentEncoding;
import walkingkooka.net.header.ETag;
import walkingkooka.net.header.HasHateosContentType;
import walkingkooka.net.header.HttpHeaderName;
import walkingkooka.net.header.MediaType;
import walkingkooka.net.header.MediaTypeDetector;
import walkingkooka.net.header.MediaTypeParameterName;
import walkingkooka.net.http.HttpEntity;
import walkingkooka.net.http.HttpMethod;
import walkingkooka.net.http.HttpProtocolVersion;
import walkingkooka.net.http.HttpStatus;
import walkingkooka.net.http.HttpStatusCode;
import walkingkooka.net.http.HttpTransport;
import walkingkooka.net.http.server.FakeHttpHandler;
import walkingkooka.net.http.server.FakeHttpHandlerContext;
import walkingkooka.net.http.server.FakeHttpRequest;
import walkingkooka.net.http.server.HttpHandler;
import walkingkooka.net.http.server.HttpHandlerContext;
import walkingkooka.net.http.server.HttpHandlers;
import walkingkooka.net.http.server.HttpRequest;
import walkingkooka.net.http.server.HttpRequestParameterName;
import walkingkooka.net.http.server.HttpRequests;
import walkingkooka.net.http.server.HttpResponse;
import walkingkooka.net.http.server.HttpResponses;
import walkingkooka.net.http.server.HttpServer;
import walkingkooka.net.http.server.WebFile;
import walkingkooka.net.http.server.hateos.HateosHandlerContextTesting;
import walkingkooka.net.http.server.hateos.HateosResourceMappings;
import walkingkooka.plugin.JarFileTesting;
import walkingkooka.plugin.ProviderContext;
import walkingkooka.plugin.ProviderContexts;
import walkingkooka.predicate.Predicates;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.reflect.TypeNameTesting;
import walkingkooka.spreadsheet.compare.provider.SpreadsheetComparatorInfo;
import walkingkooka.spreadsheet.compare.provider.SpreadsheetComparatorInfoSet;
import walkingkooka.spreadsheet.convert.provider.MissingConverterSet;
import walkingkooka.spreadsheet.engine.SpreadsheetDelta;
import walkingkooka.spreadsheet.environment.SpreadsheetEnvironmentContext;
import walkingkooka.spreadsheet.environment.SpreadsheetEnvironmentContextTesting;
import walkingkooka.spreadsheet.environment.SpreadsheetEnvironmentContexts;
import walkingkooka.spreadsheet.export.provider.SpreadsheetExporterInfo;
import walkingkooka.spreadsheet.export.provider.SpreadsheetExporterInfoSet;
import walkingkooka.spreadsheet.expression.SpreadsheetExpressionEvaluationContext;
import walkingkooka.spreadsheet.expression.SpreadsheetExpressionFunctions;
import walkingkooka.spreadsheet.format.pattern.SpreadsheetPattern;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterInfo;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterInfoSet;
import walkingkooka.spreadsheet.formula.SpreadsheetFormula;
import walkingkooka.spreadsheet.importer.provider.SpreadsheetImporterInfo;
import walkingkooka.spreadsheet.importer.provider.SpreadsheetImporterInfoSet;
import walkingkooka.spreadsheet.meta.HasSpreadsheetMetadataTesting;
import walkingkooka.spreadsheet.meta.SpreadsheetId;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadata;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadataContexts;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadataPropertyName;
import walkingkooka.spreadsheet.meta.store.SpreadsheetMetadataStore;
import walkingkooka.spreadsheet.meta.store.SpreadsheetMetadataStores;
import walkingkooka.spreadsheet.parser.provider.SpreadsheetParserInfo;
import walkingkooka.spreadsheet.parser.provider.SpreadsheetParserInfoSet;
import walkingkooka.spreadsheet.provider.SpreadsheetProviders;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.spreadsheet.reference.SpreadsheetLabelMapping;
import walkingkooka.spreadsheet.reference.SpreadsheetLabelName;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.spreadsheet.server.currency.CurrencyHateosResource;
import walkingkooka.spreadsheet.server.currency.CurrencyHateosResourceSet;
import walkingkooka.spreadsheet.server.datetimesymbols.DateTimeSymbolsHateosResource;
import walkingkooka.spreadsheet.server.datetimesymbols.DateTimeSymbolsHateosResourceSet;
import walkingkooka.spreadsheet.server.decimalnumbersymbols.DecimalNumberSymbolsHateosResource;
import walkingkooka.spreadsheet.server.decimalnumbersymbols.DecimalNumberSymbolsHateosResourceSet;
import walkingkooka.spreadsheet.server.formatter.SpreadsheetFormatterMenuList;
import walkingkooka.spreadsheet.server.formatter.SpreadsheetFormatterSelectorEdit;
import walkingkooka.spreadsheet.server.locale.LocaleHateosResource;
import walkingkooka.spreadsheet.server.locale.LocaleHateosResourceSet;
import walkingkooka.spreadsheet.server.parser.SpreadsheetParserSelectorEdit;
import walkingkooka.spreadsheet.store.repo.SpreadsheetStoreRepositories;
import walkingkooka.spreadsheet.store.repo.SpreadsheetStoreRepository;
import walkingkooka.spreadsheet.validation.SpreadsheetValidationReference;
import walkingkooka.spreadsheet.validation.form.SpreadsheetForms;
import walkingkooka.spreadsheet.viewport.SpreadsheetViewportWindows;
import walkingkooka.storage.StorageContextTesting;
import walkingkooka.storage.StorageContexts;
import walkingkooka.storage.StorageEnvironmentContext;
import walkingkooka.storage.Storages;
import walkingkooka.text.CaseSensitivity;
import walkingkooka.text.printer.TreePrintableTesting;
import walkingkooka.tree.expression.ExpressionFunctionName;
import walkingkooka.tree.expression.function.ExpressionFunction;
import walkingkooka.tree.expression.function.ExpressionFunctionParameter;
import walkingkooka.tree.expression.function.FakeExpressionFunction;
import walkingkooka.tree.expression.function.UnknownExpressionFunctionException;
import walkingkooka.tree.expression.function.provider.ExpressionFunctionInfo;
import walkingkooka.tree.expression.function.provider.ExpressionFunctionInfoSet;
import walkingkooka.tree.expression.function.provider.ExpressionFunctionProvider;
import walkingkooka.tree.expression.function.provider.FakeExpressionFunctionProvider;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.JsonPropertyName;
import walkingkooka.validation.form.Form;
import walkingkooka.validation.form.FormName;
import walkingkooka.validation.form.provider.FormHandlerInfo;
import walkingkooka.validation.form.provider.FormHandlerInfoSet;
import walkingkooka.validation.provider.ValidatorInfo;
import walkingkooka.validation.provider.ValidatorInfoSet;

import java.io.IOException;
import java.io.InputStream;
import java.math.RoundingMode;
import java.nio.charset.Charset;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertThrows;

public final class SpreadsheetHttpServerTest implements PublicClassTesting<SpreadsheetHttpServer>,
    ConverterLikeTesting,
    HasHateosContentType,
    HateosHandlerContextTesting,
    TypeNameTesting<SpreadsheetHttpServer>,
    SpreadsheetEnvironmentContextTesting,
    StorageContextTesting,
    JarFileTesting,
    TreePrintableTesting,
    ToStringTesting {

    // spreadsheetId....................................................................................................

    private final static HttpRequest REQUEST = HttpRequests.fake();
    private final static HttpResponse RESPONSE = HttpResponses.fake();
    private final static HttpHandlerContext HTTP_HANDLER_CONTEXT = new FakeHttpHandlerContext();

    @Test
    public void testSpreadsheetIdWithNullRequestFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetHttpServer.spreadsheetId(
                null,
                RESPONSE,
                HTTP_HANDLER_CONTEXT
            )
        );
    }

    @Test
    public void testSpreadsheetIdWithNullResponseFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetHttpServer.spreadsheetId(
                REQUEST,
                null,
                HTTP_HANDLER_CONTEXT
            )
        );
    }

    @Test
    public void testSpreadsheetIdWithNullContextFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetHttpServer.spreadsheetId(
                REQUEST,
                RESPONSE,
                null
            )
        );
    }

    @Test
    public void testSpreadsheetIdUrlMissingSpreadsheetIdFails() {
        final HttpResponse response = HttpResponses.recording();

        this.spreadsheetIdAndCheck(
            "/api/wrong",
            response,
            Optional.empty()
        );

        this.checkEquals(
            HttpResponses.parse(
                "HTTP/1.0 400 Missing SpreadsheetId\r\n" +
                    "\r\n"
            ),
            response
        );
    }

    @Test
    public void testSpreadsheetIdUrlMissingSpreadsheetIdFails2() {
        final HttpResponse response = HttpResponses.recording();

        this.spreadsheetIdAndCheck(
            "/api/spreadsheet",
            response,
            Optional.empty()
        );

        this.checkEquals(
            HttpResponses.parse(
                "HTTP/1.0 400 Missing SpreadsheetId\r\n" +
                    "\r\n"
            ),
            response
        );
    }

    @Test
    public void testSpreadsheetIdUrlWithInvalidSpreadsheetIdFails2() {
        final HttpResponse response = HttpResponses.recording();

        this.spreadsheetIdAndCheck(
            "/api/spreadsheet/!Invalid",
            response,
            Optional.empty()
        );

        this.checkEquals(
            HttpResponses.parse(
                "HTTP/1.0 400 Missing SpreadsheetId\r\n" +
                    "\r\n"
            ),
            response
        );
    }

    @Test
    public void testSpreadsheetIdUrl() {
        this.spreadsheetIdAndCheck(
            "/api/spreadsheet/1",
            HttpResponses.fake(),
            Optional.of(SPREADSHEET_ID)
        );
    }

    @Test
    public void testSpreadsheetIdUrl2() {
        this.spreadsheetIdAndCheck(
            "/api/spreadsheet/1/xyz",
            HttpResponses.fake(),
            Optional.of(SPREADSHEET_ID)
        );
    }

    private void spreadsheetIdAndCheck(final String url,
                                       final HttpResponse response,
                                       final Optional<SpreadsheetId> expected) {
        this.spreadsheetIdAndCheck(
            new FakeHttpRequest() {

                @Override
                public HttpProtocolVersion protocolVersion() {
                    return HttpProtocolVersion.VERSION_1_0;
                }

                @Override
                public RelativeUrl url() {
                    return Url.parseRelative(url);
                }
            },
            response,
            expected
        );
    }

    private void spreadsheetIdAndCheck(final HttpRequest request,
                                       final HttpResponse response,
                                       final Optional<SpreadsheetId> expected) {
        this.checkEquals(
            expected,
            SpreadsheetHttpServer.spreadsheetId(
                request,
                response,
                new FakeHttpHandlerContext()
            ),
            "spreadsheetId"
        );
    }

    private final static MediaType CONTENT_TYPE = MediaType.APPLICATION_JSON;

    private final static MediaType CONTENT_TYPE_UTF8 = CONTENT_TYPE.setCharset(CHARSET_NAME);

    private final static UrlPath FILE = UrlPath.parse("/file.txt");
    private final static MediaType FILE_CONTENT_TYPE = MediaType.parse("text/custom-file;charset=" + CHARSET_NAME.value());
    private final static LocalDateTime FILE_LAST_MODIFIED = LocalDateTime.of(2000, 12, 31, 12, 28, 29);
    private final static Binary FILE_BINARY = Binary.with(bytes("abc123", FILE_CONTENT_TYPE));
    private final static HttpStatus FILE_NOT_FOUND = HttpStatusCode.NOT_FOUND.setMessage("File not found custom message");

    private final static String DELTA = SpreadsheetDelta.class.getSimpleName();

    private final static Optional<String> NO_TRANSACTION_ID = Optional.empty();
    private final static Map<HttpHeaderName<?>, List<?>> NO_HEADERS_TRANSACTION_ID = HttpRequest.NO_HEADERS;

    // must be 1 because Store will give 1 to the first created SpreadsheetMetadata
    private static final SpreadsheetId SPREADSHEET_ID = SpreadsheetId.with(1L);

    private static final ExpressionFunctionProvider<SpreadsheetExpressionEvaluationContext> EXPRESSION_FUNCTION_PROVIDER = new FakeExpressionFunctionProvider<>() {

        @Override
        public ExpressionFunction<?, SpreadsheetExpressionEvaluationContext> expressionFunction(final ExpressionFunctionName name,
                                                                                                final List<?> values,
                                                                                                final ProviderContext context) {
            switch (name.value().toLowerCase()) {
                case "expressionfunction1":
                    return Cast.to(
                        new TestFunction(
                            SpreadsheetExpressionFunctions.name("ExpressionFunction1")
                        )
                    );
                default:
                    throw new UnknownExpressionFunctionException(name);
            }
        }

        @Override
        public ExpressionFunctionInfoSet expressionFunctionInfos() {
            return SpreadsheetExpressionFunctions.infoSet(
                Sets.of(
                    SpreadsheetExpressionFunctions.info(
                        Url.parseAbsolute("https://example.com/expression-function-1"),
                        SpreadsheetExpressionFunctions.name("ExpressionFunction1")
                    ),
                    SpreadsheetExpressionFunctions.info(
                        Url.parseAbsolute("https://example.com/expression-function-2"),
                        SpreadsheetExpressionFunctions.name("ExpressionFunction2")
                    )
                )
            );
        }

        @Override
        public CaseSensitivity expressionFunctionNameCaseSensitivity() {
            return SpreadsheetExpressionFunctions.NAME_CASE_SENSITIVITY;
        }
    };

    final static class TestFunction extends FakeExpressionFunction<Object, SpreadsheetExpressionEvaluationContext> {

        TestFunction(final ExpressionFunctionName name) {
            this.name = name;
        }

        @Override
        public Object apply(final List<Object> parameters,
                            final SpreadsheetExpressionEvaluationContext context) {
            return context.expressionNumberKind().create(123);
        }

        @Override
        public Optional<ExpressionFunctionName> name() {
            return Optional.of(this.name);
        }

        private final ExpressionFunctionName name;

        @Override
        public ExpressionFunction<Object, SpreadsheetExpressionEvaluationContext> setName(final Optional<ExpressionFunctionName> name) {
            return new TestFunction(name.get());
        }

        @Override
        public List<ExpressionFunctionParameter<?>> parameters(final int count) {
            return Lists.empty();
        }
    }

    // with.............................................................................................................

    private final static Function<HttpRequest, Optional<EmailAddress>> HTTP_REQUEST_DEFAULT_USER = (r) -> Optional.of(HasSpreadsheetMetadataTesting.USER);

    private final static MediaTypeDetector MEDIA_TYPE_DETECTOR = (filename, binary) ->
        filename.endsWith(".java") ?
            MediaType.parse("text/java") :
            MediaType.BINARY;

    private final static HttpHandler<SpreadsheetServerContext> PUBLIC_HTTP_HANDLER = HttpHandlers.fake();

    private final static Function<HttpHandler<SpreadsheetServerContext>, HttpServer> SERVER = (h) -> {
        throw new UnsupportedOperationException();
    };

    private final static BiFunction<Optional<EmailAddress>, Optional<Locale>, SpreadsheetServerContext> SPREADSHEET_SERVER_CONTEXT_FACTORY = (final Optional<EmailAddress> user,
                                                                                                                            final Optional<Locale> locale) ->
        SpreadsheetServerContexts.fake();

    @Test
    public void testWithNullPublicHttpHandlerFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetHttpServer.with(
                null,
                SERVER,
                SPREADSHEET_SERVER_CONTEXT_FACTORY,
                HTTP_REQUEST_DEFAULT_USER
            )
        );
    }

    @Test
    public void testWithNullServerFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetHttpServer.with(
                PUBLIC_HTTP_HANDLER,
                null,
                SPREADSHEET_SERVER_CONTEXT_FACTORY,
                HTTP_REQUEST_DEFAULT_USER
            )
        );
    }

    @Test
    public void testWithNullSpreadsheetServerContextFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetHttpServer.with(
                PUBLIC_HTTP_HANDLER,
                SERVER,
                null,
                HTTP_REQUEST_DEFAULT_USER
            )
        );
    }

    @Test
    public void testWithNullHttpRequestUserExtractorFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetHttpServer.with(
                PUBLIC_HTTP_HANDLER,
                SERVER,
                null,
                HTTP_REQUEST_DEFAULT_USER
            )
        );
    }

    // start............................................................................................................

    @Test
    public void testStartServer() {
        this.startServer();
    }

    // spreadsheet......................................................................................................

    @Test
    public void testMetadataGetInvalidSpreadsheetIdGivesBadRequest() {
        final TestHttpServer server = this.startServer();

        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/XYZ",
            NO_HEADERS_TRANSACTION_ID,
            "",
            HttpStatusCode.BAD_REQUEST.setMessage("Invalid id \"XYZ\""),
            "java.lang.IllegalArgumentException: Invalid id \"XYZ\""
        );
    }

    @Test
    public void testMetadataGetUnknownNotFound() {
        final TestHttpServer server = this.startServer();

        final String message = SpreadsheetId.with(0x99)
            .missingSpreadsheetException()
            .getMessage();

        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/99",
            NO_HEADERS_TRANSACTION_ID,
            "",
            HttpStatusCode.NO_CONTENT.status()
                .setMessage(message),
            message
        );
    }

    @Test
    public void testMetadataPostCreate() {
        final TestHttpServer server = this.startServer();

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.CREATED.status(),
                this.createMetadata()
                    .set(SpreadsheetMetadataPropertyName.SPREADSHEET_ID, SPREADSHEET_ID)
            )
        );
        this.checkNotEquals(
            null,
            this.metadataStore.load(SPREADSHEET_ID),
            () -> "spreadsheet metadata not created and saved: " + this.metadataStore
        );
    }

    @Test
    public void testMetadataPostCreateWithDifferentUser() {
        final TestHttpServer server = this.startServer(
            (r) -> OPTIONAL_DIFFERENT_USER
        );

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.CREATED.status(),
                this.createMetadata()
                    .set(SpreadsheetMetadataPropertyName.SPREADSHEET_ID, SPREADSHEET_ID)
                    .set(
                        SpreadsheetMetadataPropertyName.AUDIT_INFO,
                        AuditInfo.create(
                            DIFFERENT_USER,
                            NOW
                        )
                    )
            )
        );

        final SpreadsheetMetadata created = this.metadataStore.loadOrFail(SPREADSHEET_ID);

        this.checkEquals(
            AuditInfo.create(
                DIFFERENT_USER,
                NOW
            ),
            created.getOrFail(SpreadsheetMetadataPropertyName.AUDIT_INFO),
            created::toString
        );

        this.checkNotEquals(
            null,
            created,
            () -> "spreadsheet metadata not created and saved: " + this.metadataStore
        );
    }

    @Test
    public void testMetadataPostCreateDifferentUsers() {
        this.currentUser = DIFFERENT_USER;

        final TestHttpServer server = this.startServer(
            (r) -> Optional.ofNullable(this.currentUser)
        );

        {
            server.handleAndCheck(
                HttpMethod.POST,
                "/api/spreadsheet/",
                NO_HEADERS_TRANSACTION_ID,
                "",
                this.response(
                    HttpStatusCode.CREATED.status(),
                    this.createMetadata()
                        .set(SpreadsheetMetadataPropertyName.SPREADSHEET_ID, SPREADSHEET_ID)
                        .set(
                            SpreadsheetMetadataPropertyName.AUDIT_INFO,
                            AuditInfo.create(
                                DIFFERENT_USER,
                                NOW
                            )
                        )
                )
            );

            final SpreadsheetMetadata created = this.metadataStore.loadOrFail(SPREADSHEET_ID);

            this.checkEquals(
                AuditInfo.create(
                    DIFFERENT_USER,
                    NOW
                ),
                created.getOrFail(SpreadsheetMetadataPropertyName.AUDIT_INFO),
                created::toString
            );

            this.checkNotEquals(
                null,
                created,
                () -> "spreadsheet metadata not created and saved: " + this.metadataStore
            );
        }

        final EmailAddress user2 = EmailAddress.parse("different-two@example.com");
        this.currentUser = user2;

        {
            final SpreadsheetId differentId = SpreadsheetId.with(2);

            server.handleAndCheck(
                HttpMethod.POST,
                "/api/spreadsheet/",
                NO_HEADERS_TRANSACTION_ID,
                "",
                this.response(
                    HttpStatusCode.CREATED.status(),
                    this.createMetadata()
                        .set(SpreadsheetMetadataPropertyName.SPREADSHEET_ID, differentId)
                        .set(
                            SpreadsheetMetadataPropertyName.AUDIT_INFO,
                            AuditInfo.create(
                                user2,
                                NOW
                            )
                        )
                )
            );

            final SpreadsheetMetadata created = this.metadataStore.loadOrFail(differentId);

            this.checkEquals(
                AuditInfo.create(
                    user2,
                    NOW
                ),
                created.getOrFail(SpreadsheetMetadataPropertyName.AUDIT_INFO),
                created::toString
            );

            this.checkNotEquals(
                null,
                created,
                () -> "spreadsheet metadata not created and saved: " + this.metadataStore
            );
        }
    }

    private EmailAddress currentUser;

    @Test
    public void testMetadataPostCreateWithTransactionIdHeader() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        this.checkNotEquals(
            null,
            this.metadataStore.load(SPREADSHEET_ID),
            () -> "spreadsheet metadata not created and saved: " + this.metadataStore
        );
    }

    @Test
    public void testMetadataPostCreateThenGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        this.checkNotEquals(
            null,
            this.metadataStore.load(SPREADSHEET_ID),
            () -> "spreadsheet metadata not created and saved: " + this.metadataStore
        );

        // fetch metadata back again.
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                    "{\n" +
                        "  \"spreadsheetId\": \"1\",\n" +
                        "  \"auditInfo\": {\n" +
                        "    \"createdBy\": \"user123@example.com\",\n" +
                        "    \"createdTimestamp\": \"1999-12-31T12:58:59\",\n" +
                        "    \"modifiedBy\": \"user123@example.com\",\n" +
                        "    \"modifiedTimestamp\": \"1999-12-31T12:58:59\"\n" +
                        "  },\n" +
                        "  \"autoHideScrollbars\": false,\n" +
                        "  \"cellCharacterWidth\": 1,\n" +
                        "  \"color1\": \"black\",\n" +
                        "  \"color2\": \"white\",\n" +
                        "  \"colorBlack\": 1,\n" +
                        "  \"colorWhite\": 2,\n" +
                        "  \"comparators\": \"background-color, border-bottom-color, border-color, border-left-color, border-right-color, border-top-color, color, currency, custom-list, custom-list-case-insensitive, date, date-time, day-of-month, day-of-week, error, formatter, hour-of-am-pm, hour-of-day, locale, minute-of-hour, month-of-year, nano-of-second, number, outline-color, parser, seconds-of-minute, text, text-case-insensitive, text-decoration-color, text-with-numbers, text-with-numbers-case-insensitive, time, validator, value-type, year\",\n" +
                        "  \"converters\": \"binary, binary-to-text, boolean, boolean-to-text, collection, collection-to, collection-to-list, color, color-to-number, csv, currency, currency-code-to-currency, currency-value-to, currency-value-to-number, date-time, date-time-symbols, decimal-number-symbols, environment, environment-to-binary, environment-to-text, error-throwing, error-to-error, error-to-number, expression, form-and-validation, format-pattern-to-string, json, json-node-to, locale, locale-to-text, logging, net, never, null-to-number, number, number-to-color, number-to-currency-value, number-to-number, number-to-text, object-to-text, optional-to, pipe-string-list, plugins, properties, properties-to-date-time-symbols, properties-to-decimal-number-symbols, properties-to-spreadsheet-metadata, properties-to-text-style, semi-colon-string-list, simple, spreadsheet-cell-set, spreadsheet-id-to-spreadsheet-metadata, spreadsheet-metadata, spreadsheet-metadata-to-text, spreadsheet-selection, spreadsheet-selection-to-spreadsheet-selection, spreadsheet-selection-to-text, storage, storage-binary-to-storage-value-binary, storage-binary-to-storage-value-csv, storage-binary-to-storage-value-environment, storage-binary-to-storage-value-expression, storage-binary-to-storage-value-json, storage-binary-to-storage-value-pipe-string-list, storage-binary-to-storage-value-properties, storage-binary-to-storage-value-semi-colon-string-list, storage-binary-to-storage-value-tsv, storage-binary-to-storage-value-txt, storage-value-info-list-to-text, storage-value-to-multi-line-text-csv, storage-value-to-multi-line-text-environment, storage-value-to-multi-line-text-expression, storage-value-to-multi-line-text-json, storage-value-to-multi-line-text-pipe-string-list, storage-value-to-multi-line-text-properties, storage-value-to-multi-line-text-semi-colon-string-list, storage-value-to-multi-line-text-tsv, storage-value-to-multi-line-text-txt, storage-value-to-storage-binary-binary, storage-value-to-storage-binary-csv, storage-value-to-storage-binary-environment, storage-value-to-storage-binary-expression, storage-value-to-storage-binary-json, storage-value-to-storage-binary-multi-line-text, storage-value-to-storage-binary-pipe-string-list, storage-value-to-storage-binary-properties, storage-value-to-storage-binary-semi-colon-string-list, storage-value-to-storage-binary-tsv, storage-value-to-storage-binary-txt, style, system, template, text, text-node, text-to-binary, text-to-boolean-list, text-to-border, text-to-charset, text-to-color, text-to-converter-selector, text-to-csv-string-list, text-to-currency, text-to-currency-code, text-to-currency-exchange-rater-selector, text-to-currency-value, text-to-date-list, text-to-date-time-list, text-to-email-address, text-to-environment, text-to-environment-value-name, text-to-error, text-to-expression, text-to-expression-function-selector, text-to-flag, text-to-form-name, text-to-has-host-address, text-to-host-address, text-to-indentation, text-to-json-node, text-to-json-pointer, text-to-json-selector, text-to-line-ending, text-to-locale, text-to-locale-language-tag, text-to-logging-level, text-to-margin, text-to-media-type, text-to-number-list, text-to-object, text-to-padding, text-to-path, text-to-pipe-string-list, text-to-properties, text-to-semi-colon-string-list, text-to-spreadsheet-comparator-selector, text-to-spreadsheet-formatter-selector, text-to-spreadsheet-id, text-to-spreadsheet-metadata, text-to-spreadsheet-metadata-color, text-to-spreadsheet-metadata-property-name, text-to-spreadsheet-name, text-to-spreadsheet-parser-selector, text-to-spreadsheet-selection, text-to-spreadsheet-text, text-to-storage-path, text-to-string-list, text-to-template-value-name, text-to-text, text-to-text-node, text-to-text-style, text-to-text-style-property-name, text-to-time-list, text-to-tsv-string-list, text-to-url, text-to-url-fragment, text-to-url-query-string, text-to-validation-error, text-to-validator-selector, text-to-value-type, text-to-web-color-name, text-to-zone-offset, to-binary, to-boolean, to-color, to-color-properties, to-csv-string-list, to-currency, to-currency-code, to-currency-value, to-date-time-symbols, to-decimal-number-symbols, to-environment, to-expression, to-formatter-selector, to-has-host-address, to-host-address, to-json-node, to-locale, to-locale-language-tag, to-multi-line-text, to-number, to-parser-selector, to-pipe-string-list, to-properties, to-semi-colon-string-list, to-spreadsheet-id, to-spreadsheet-selection, to-style, to-styleable, to-text, to-text-node, to-tsv-string-list, to-validation-checkbox, to-validation-choice, to-validation-choice-list, to-validation-error-list, to-validator-selector, to-value, to-value-type, tsv, url, url-to-hyperlink, url-to-image, value\",\n" +
                        "  \"currency\": \"AUD\",\n" +
                        "  \"dateFormatter\": \"date \\\"Date\\\" yyyy/mm/dd\",\n" +
                        "  \"dateOffset\": \"-25569\",\n" +
                        "  \"dateParser\": \"date yyyy/mm/dd\",\n" +
                        "  \"dateTimeFormatter\": \"date-time \\\"DateTime\\\" yyyy/mm/dd hh:mm\",\n" +
                        "  \"dateTimeParser\": \"date-time yyyy/mm/dd hh:mm\",\n" +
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
                        "  },\n" +
                        "  \"decimalNumberDigitCount\": 9,\n" +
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
                        "  },\n" +
                        "  \"defaultFormHandler\": \"basic\",\n" +
                        "  \"defaultYear\": 2000,\n" +
                        "  \"errorFormatter\": \"badge-error text @\",\n" +
                        "  \"exporters\": \"collection, empty, json\",\n" +
                        "  \"expressionNumberKind\": \"BIG_DECIMAL\",\n" +
                        "  \"formatters\": \"accounting, automatic, badge-error, collection, currency, date, date-time, default-text, expression, full-date, full-date-time, full-time, general, hyperlinking, long-date, long-date-time, long-time, medium-date, medium-date-time, medium-time, number, percent, scientific, short-date, short-date-time, short-time, text, time\",\n" +
                        "  \"formattingConverter\": \"collection(null-to-number, simple, boolean, number, date-time, environment, locale, value, color, expression, currency, logging, plugins, properties, spreadsheet-metadata, storage, style, text-node, template, net, binary, text, json, optional-to, collection-to, error-throwing)\",\n" +
                        "  \"formattingCurrencyExchangeRater\": \"storage-properties(\\\"/samples/CurrencyExchangeRates.properties\\\")\",\n" +
                        "  \"formattingFunctions\": \"@\",\n" +
                        "  \"formHandlers\": \"\",\n" +
                        "  \"formulaConverter\": \"collection(null-to-number, simple, boolean, number, date-time, environment, locale, value, color, expression, currency, logging, plugins, properties, spreadsheet-metadata, storage, style, text-node, template, net, binary, text, json, optional-to, collection-to, error-throwing)\",\n" +
                        "  \"formulaCurrencyExchangeRater\": \"storage-properties(\\\"/samples/CurrencyExchangeRates.properties\\\")\",\n" +
                        "  \"formulaFunctions\": \"@ExpressionFunction1, ExpressionFunction2\",\n" +
                        "  \"functions\": \"@ExpressionFunction1, ExpressionFunction2\",\n" +
                        "  \"importers\": \"collection, empty, json\",\n" +
                        "  \"locale\": \"en-AU\",\n" +
                        "  \"numberFormatter\": \"number \\\"Number\\\" 000.000\",\n" +
                        "  \"numberParser\": \"number 000.000\",\n" +
                        "  \"parsers\": \"date, date-time, full-date, full-date-time, full-time, general, long-date, long-date-time, long-time, medium-date, medium-date-time, medium-time, number, short-date, short-date-time, short-time, time, whole-number\",\n" +
                        "  \"plugins\": \"\",\n" +
                        "  \"precision\": 7,\n" +
                        "  \"queryConverter\": \"collection(null-to-number, simple, boolean, number, date-time, environment, locale, value, color, expression, properties, spreadsheet-metadata, style, text-node, template, net, binary, text, optional-to, collection-to, error-throwing)\",\n" +
                        "  \"queryFunctions\": \"@\",\n" +
                        "  \"roundingMode\": \"HALF_UP\",\n" +
                        "  \"scriptingConverter\": \"collection(null-to-number, simple, boolean, number, date-time, environment, locale, value, color, expression, currency, logging, plugins, properties, spreadsheet-metadata, storage, style, text-node, template, net, binary, text, json, optional-to, collection-to, error-throwing)\",\n" +
                        "  \"scriptingCurrencyExchangeRater\": \"storage-properties(\\\"/samples/CurrencyExchangeRates.properties\\\")\",\n" +
                        "  \"scriptingFunctions\": \"@\",\n" +
                        "  \"showFormulaEditor\": true,\n" +
                        "  \"showFormulas\": false,\n" +
                        "  \"showGridLines\": true,\n" +
                        "  \"showHeadings\": true,\n" +
                        "  \"sortComparators\": \"background-color, border-bottom-color, border-color, border-left-color, border-right-color, border-top-color, color, currency, custom-list, custom-list-case-insensitive, date, datetime, day-of-month, day-of-year, formatter, hour-of-ampm, hour-of-day, locale, minute-of-hour, month-of-year, nano-of-second, number, outline-color, parser, seconds-of-minute, text, text-case-insensitive, time, validator, value-type, year\",\n" +
                        "  \"sortConverter\": \"collection(null-to-number, simple, boolean, number, date-time, locale, value, text, optional-to, collection-to)\",\n" +
                        "  \"style\": \"height: 50px; width: 100px\",\n" +
                        "  \"textFormatter\": \"text \\\"Text\\\" @\",\n" +
                        "  \"timeFormatter\": \"time \\\"Time\\\" hh:mm\",\n" +
                        "  \"timeParser\": \"time hh:mm\",\n" +
                        "  \"twoDigitYear\": 50,\n" +
                        "  \"validationConverter\": \"collection(null-to-number, simple, boolean, number, date-time, environment, value, expression, form-and-validation, locale, logging, plugins, properties, template, text, json, optional-to, collection-to, error-throwing)\",\n" +
                        "  \"validationCurrencyExchangeRater\": \"storage-properties(\\\"/samples/CurrencyExchangeRates.properties\\\")\",\n" +
                        "  \"validationFunctions\": \"@\",\n" +
                        "  \"validationValidators\": \"absolute-url, checkbox, choice-list, collection, email-address, expression, non-null, text-length, text-mask\",\n" +
                        "  \"validators\": \"absolute-url, checkbox, choice-list, collection, email-address, expression, non-null, text-length, text-mask\",\n" +
                        "  \"valueSeparator\": \",\"\n" +
                        "}",
                SpreadsheetMetadata.class.getSimpleName()
            )
        );
    }

    @Test
    public void testMetadataCreateAndPatch() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        final SpreadsheetMetadata loaded = this.metadataStore.loadOrFail(SPREADSHEET_ID);
        this.checkNotEquals(
            null,
            loaded,
            () -> "spreadsheet metadata not created and saved: " + this.metadataStore
        );

        // patch metadata
        final RoundingMode roundingMode = RoundingMode.FLOOR;

        server.handleAndCheck(
            HttpMethod.PATCH,
            "/api/spreadsheet/1",
            NO_HEADERS_TRANSACTION_ID,
            JsonNode.object()
                .set(
                    JsonPropertyName.with(
                        SpreadsheetMetadataPropertyName.ROUNDING_MODE.value()
                    ),
                    roundingMode.name()
                ).multiLineText(TEXT_CONTEXT)
                .text(),
            removeLastModified(
                this.response(
                    HttpStatusCode.OK.status(),
                    loaded.set(
                        SpreadsheetMetadataPropertyName.ROUNDING_MODE,
                        roundingMode
                    )
                )
            )
        );
    }

    @Test
    public void testMetadataPatchFails() {
        final TestHttpServer server = this.startServer();

        // patch metadata will fail with 204
        server.handleAndCheck(
            HttpMethod.PATCH,
            "/api/spreadsheet/1",
            NO_HEADERS_TRANSACTION_ID,
            JsonNode.object()
                .set(
                    JsonPropertyName.with(
                        SpreadsheetMetadataPropertyName.ROUNDING_MODE.value()
                    ),
                    RoundingMode.FLOOR.name()
                )
                .toString(),
            HttpStatusCode.NO_CONTENT.setMessage("Spreadsheet \"1\" not found"),
            "walkingkooka.spreadsheet.meta.MissingSpreadsheetException: Spreadsheet \"1\" not found"
        );
    }

    // cell.............................................................................................................

    @Test
    public void testCellPostSaveApostropheString() {
        this.createSpreadsheetSaveCellAndCheck(
            "'Hello123'",
            "{\n" +
                "  \"cells\": {\n" +
                "    \"A1\": {\n" +
                "      \"formula\": {\n" +
                "        \"text\": \"'Hello123'\",\n" +
                "        \"token\": {\n" +
                "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                "          \"value\": {\n" +
                "            \"value\": [\n" +
                "              {\n" +
                "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": \"'\",\n" +
                "                  \"text\": \"'\"\n" +
                "                }\n" +
                "              },\n" +
                "              {\n" +
                "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": \"Hello123'\",\n" +
                "                  \"text\": \"Hello123'\"\n" +
                "                }\n" +
                "              }\n" +
                "            ],\n" +
                "            \"text\": \"'Hello123'\"\n" +
                "          }\n" +
                "        },\n" +
                "        \"expression\": {\n" +
                "          \"type\": \"value-expression\",\n" +
                "          \"value\": \"Hello123'\"\n" +
                "        },\n" +
                "        \"value\": \"Hello123'\"\n" +
                "      },\n" +
                "      \"output\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"value\": \"Text Hello123'\"\n" +
                "      }\n" +
                "    }\n" +
                "  },\n" +
                "  \"columnWidths\": {\n" +
                "    \"A\": 100\n" +
                "  },\n" +
                "  \"rowHeights\": {\n" +
                "    \"1\": 50\n" +
                "  },\n" +
                "  \"columnCount\": 1,\n" +
                "  \"rowCount\": 1\n" +
                "}"
        );
    }

    @Test
    public void testCellPostSaveDateValue() {
        this.createSpreadsheetSaveCellAndCheck(
            "2000/12/31",
            "{\n" +
                "  \"cells\": {\n" +
                "    \"A1\": {\n" +
                "      \"formula\": {\n" +
                "        \"text\": \"2000/12/31\",\n" +
                "        \"token\": {\n" +
                "          \"type\": \"date-spreadsheet-formula-parser-token\",\n" +
                "          \"value\": {\n" +
                "            \"value\": [\n" +
                "              {\n" +
                "                \"type\": \"year-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": 2000,\n" +
                "                  \"text\": \"2000\"\n" +
                "                }\n" +
                "              },\n" +
                "              {\n" +
                "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": \"/\",\n" +
                "                  \"text\": \"/\"\n" +
                "                }\n" +
                "              },\n" +
                "              {\n" +
                "                \"type\": \"month-number-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": 12,\n" +
                "                  \"text\": \"12\"\n" +
                "                }\n" +
                "              },\n" +
                "              {\n" +
                "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": \"/\",\n" +
                "                  \"text\": \"/\"\n" +
                "                }\n" +
                "              },\n" +
                "              {\n" +
                "                \"type\": \"day-number-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": 31,\n" +
                "                  \"text\": \"31\"\n" +
                "                }\n" +
                "              }\n" +
                "            ],\n" +
                "            \"text\": \"2000/12/31\"\n" +
                "          }\n" +
                "        },\n" +
                "        \"expression\": {\n" +
                "          \"type\": \"value-expression\",\n" +
                "          \"value\": {\n" +
                "            \"type\": \"local-date\",\n" +
                "            \"value\": \"2000-12-31\"\n" +
                "          }\n" +
                "        },\n" +
                "        \"value\": {\n" +
                "          \"type\": \"local-date\",\n" +
                "          \"value\": \"2000-12-31\"\n" +
                "        }\n" +
                "      },\n" +
                "      \"output\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"value\": \"Date 2000/12/31\"\n" +
                "      }\n" +
                "    }\n" +
                "  },\n" +
                "  \"columnWidths\": {\n" +
                "    \"A\": 100\n" +
                "  },\n" +
                "  \"rowHeights\": {\n" +
                "    \"1\": 50\n" +
                "  },\n" +
                "  \"columnCount\": 1,\n" +
                "  \"rowCount\": 1\n" +
                "}"
        );
    }

    @Test
    public void testCellPostSaveDateTimeValue() {
        this.createSpreadsheetSaveCellAndCheck(
            "2000/12/31 12:34",
            "{\n" +
                "  \"cells\": {\n" +
                "    \"A1\": {\n" +
                "      \"formula\": {\n" +
                "        \"text\": \"2000/12/31 12:34\",\n" +
                "        \"token\": {\n" +
                "          \"type\": \"date-time-spreadsheet-formula-parser-token\",\n" +
                "          \"value\": {\n" +
                "            \"value\": [\n" +
                "              {\n" +
                "                \"type\": \"year-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": 2000,\n" +
                "                  \"text\": \"2000\"\n" +
                "                }\n" +
                "              },\n" +
                "              {\n" +
                "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": \"/\",\n" +
                "                  \"text\": \"/\"\n" +
                "                }\n" +
                "              },\n" +
                "              {\n" +
                "                \"type\": \"month-number-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": 12,\n" +
                "                  \"text\": \"12\"\n" +
                "                }\n" +
                "              },\n" +
                "              {\n" +
                "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": \"/\",\n" +
                "                  \"text\": \"/\"\n" +
                "                }\n" +
                "              },\n" +
                "              {\n" +
                "                \"type\": \"day-number-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": 31,\n" +
                "                  \"text\": \"31\"\n" +
                "                }\n" +
                "              },\n" +
                "              {\n" +
                "                \"type\": \"whitespace-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": \" \",\n" +
                "                  \"text\": \" \"\n" +
                "                }\n" +
                "              },\n" +
                "              {\n" +
                "                \"type\": \"hour-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": 12,\n" +
                "                  \"text\": \"12\"\n" +
                "                }\n" +
                "              },\n" +
                "              {\n" +
                "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": \":\",\n" +
                "                  \"text\": \":\"\n" +
                "                }\n" +
                "              },\n" +
                "              {\n" +
                "                \"type\": \"minute-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": 34,\n" +
                "                  \"text\": \"34\"\n" +
                "                }\n" +
                "              }\n" +
                "            ],\n" +
                "            \"text\": \"2000/12/31 12:34\"\n" +
                "          }\n" +
                "        },\n" +
                "        \"expression\": {\n" +
                "          \"type\": \"value-expression\",\n" +
                "          \"value\": {\n" +
                "            \"type\": \"local-date-time\",\n" +
                "            \"value\": \"2000-12-31T12:34\"\n" +
                "          }\n" +
                "        },\n" +
                "        \"value\": {\n" +
                "          \"type\": \"local-date-time\",\n" +
                "          \"value\": \"2000-12-31T12:34\"\n" +
                "        }\n" +
                "      },\n" +
                "      \"output\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"value\": \"DateTime 2000/12/31 12:34\"\n" +
                "      }\n" +
                "    }\n" +
                "  },\n" +
                "  \"columnWidths\": {\n" +
                "    \"A\": 100\n" +
                "  },\n" +
                "  \"rowHeights\": {\n" +
                "    \"1\": 50\n" +
                "  },\n" +
                "  \"columnCount\": 1,\n" +
                "  \"rowCount\": 1\n" +
                "}"
        );
    }

    @Test
    public void testCellPostSaveNumberValue() {
        this.createSpreadsheetSaveCellAndCheck(
            "123.456",
            "{\n" +
                "  \"cells\": {\n" +
                "    \"A1\": {\n" +
                "      \"formula\": {\n" +
                "        \"text\": \"123.456\",\n" +
                "        \"token\": {\n" +
                "          \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                "          \"value\": {\n" +
                "            \"value\": [\n" +
                "              {\n" +
                "                \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": \"123\",\n" +
                "                  \"text\": \"123\"\n" +
                "                }\n" +
                "              },\n" +
                "              {\n" +
                "                \"type\": \"decimal-separator-symbol-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": \".\",\n" +
                "                  \"text\": \".\"\n" +
                "                }\n" +
                "              },\n" +
                "              {\n" +
                "                \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": \"456\",\n" +
                "                  \"text\": \"456\"\n" +
                "                }\n" +
                "              }\n" +
                "            ],\n" +
                "            \"text\": \"123.456\"\n" +
                "          }\n" +
                "        },\n" +
                "        \"expression\": {\n" +
                "          \"type\": \"value-expression\",\n" +
                "          \"value\": {\n" +
                "            \"type\": \"expression-number\",\n" +
                "            \"value\": \"123.456\"\n" +
                "          }\n" +
                "        },\n" +
                "        \"value\": {\n" +
                "          \"type\": \"expression-number\",\n" +
                "          \"value\": \"123.456\"\n" +
                "        }\n" +
                "      },\n" +
                "      \"output\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"value\": \"Number 123.456\"\n" +
                "      }\n" +
                "    }\n" +
                "  },\n" +
                "  \"columnWidths\": {\n" +
                "    \"A\": 100\n" +
                "  },\n" +
                "  \"rowHeights\": {\n" +
                "    \"1\": 50\n" +
                "  },\n" +
                "  \"columnCount\": 1,\n" +
                "  \"rowCount\": 1\n" +
                "}"
        );
    }

    @Test
    public void testCellPostSaveTimeValue() {
        this.createSpreadsheetSaveCellAndCheck(
            "12:34",
            "{\n" +
                "  \"cells\": {\n" +
                "    \"A1\": {\n" +
                "      \"formula\": {\n" +
                "        \"text\": \"12:34\",\n" +
                "        \"token\": {\n" +
                "          \"type\": \"time-spreadsheet-formula-parser-token\",\n" +
                "          \"value\": {\n" +
                "            \"value\": [\n" +
                "              {\n" +
                "                \"type\": \"hour-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": 12,\n" +
                "                  \"text\": \"12\"\n" +
                "                }\n" +
                "              },\n" +
                "              {\n" +
                "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": \":\",\n" +
                "                  \"text\": \":\"\n" +
                "                }\n" +
                "              },\n" +
                "              {\n" +
                "                \"type\": \"minute-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": 34,\n" +
                "                  \"text\": \"34\"\n" +
                "                }\n" +
                "              }\n" +
                "            ],\n" +
                "            \"text\": \"12:34\"\n" +
                "          }\n" +
                "        },\n" +
                "        \"expression\": {\n" +
                "          \"type\": \"value-expression\",\n" +
                "          \"value\": {\n" +
                "            \"type\": \"local-time\",\n" +
                "            \"value\": \"12:34\"\n" +
                "          }\n" +
                "        },\n" +
                "        \"value\": {\n" +
                "          \"type\": \"local-time\",\n" +
                "          \"value\": \"12:34\"\n" +
                "        }\n" +
                "      },\n" +
                "      \"output\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"value\": \"Time 12:34\"\n" +
                "      }\n" +
                "    }\n" +
                "  },\n" +
                "  \"columnWidths\": {\n" +
                "    \"A\": 100\n" +
                "  },\n" +
                "  \"rowHeights\": {\n" +
                "    \"1\": 50\n" +
                "  },\n" +
                "  \"columnCount\": 1,\n" +
                "  \"rowCount\": 1\n" +
                "}"
        );
    }

    @Test
    public void testCellPostSaveExpressionString() {
        this.createSpreadsheetSaveCellAndCheck(
            "=\"Hello 123\"",
            "{\n" +
                "  \"cells\": {\n" +
                "    \"A1\": {\n" +
                "      \"formula\": {\n" +
                "        \"text\": \"=\\\"Hello 123\\\"\",\n" +
                "        \"token\": {\n" +
                "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                "          \"value\": {\n" +
                "            \"value\": [\n" +
                "              {\n" +
                "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": \"=\",\n" +
                "                  \"text\": \"=\"\n" +
                "                }\n" +
                "              },\n" +
                "              {\n" +
                "                \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": [\n" +
                "                    {\n" +
                "                      \"type\": \"double-quote-symbol-spreadsheet-formula-parser-token\",\n" +
                "                      \"value\": {\n" +
                "                        \"value\": \"\\\"\",\n" +
                "                        \"text\": \"\\\"\"\n" +
                "                      }\n" +
                "                    },\n" +
                "                    {\n" +
                "                      \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                "                      \"value\": {\n" +
                "                        \"value\": \"Hello 123\",\n" +
                "                        \"text\": \"Hello 123\"\n" +
                "                      }\n" +
                "                    },\n" +
                "                    {\n" +
                "                      \"type\": \"double-quote-symbol-spreadsheet-formula-parser-token\",\n" +
                "                      \"value\": {\n" +
                "                        \"value\": \"\\\"\",\n" +
                "                        \"text\": \"\\\"\"\n" +
                "                      }\n" +
                "                    }\n" +
                "                  ],\n" +
                "                  \"text\": \"\\\"Hello 123\\\"\"\n" +
                "                }\n" +
                "              }\n" +
                "            ],\n" +
                "            \"text\": \"=\\\"Hello 123\\\"\"\n" +
                "          }\n" +
                "        },\n" +
                "        \"expression\": {\n" +
                "          \"type\": \"value-expression\",\n" +
                "          \"value\": \"Hello 123\"\n" +
                "        },\n" +
                "        \"value\": \"Hello 123\"\n" +
                "      },\n" +
                "      \"output\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"value\": \"Text Hello 123\"\n" +
                "      }\n" +
                "    }\n" +
                "  },\n" +
                "  \"columnWidths\": {\n" +
                "    \"A\": 100\n" +
                "  },\n" +
                "  \"rowHeights\": {\n" +
                "    \"1\": 50\n" +
                "  },\n" +
                "  \"columnCount\": 1,\n" +
                "  \"rowCount\": 1\n" +
                "}"
        );
    }

    @Test
    public void testCellPostSaveExpressionNumber() {
        this.createSpreadsheetSaveCellAndCheck(
            "=1+2",
            "{\n" +
                "  \"cells\": {\n" +
                "    \"A1\": {\n" +
                "      \"formula\": {\n" +
                "        \"text\": \"=1+2\",\n" +
                "        \"token\": {\n" +
                "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                "          \"value\": {\n" +
                "            \"value\": [\n" +
                "              {\n" +
                "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": \"=\",\n" +
                "                  \"text\": \"=\"\n" +
                "                }\n" +
                "              },\n" +
                "              {\n" +
                "                \"type\": \"addition-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": [\n" +
                "                    {\n" +
                "                      \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                "                      \"value\": {\n" +
                "                        \"value\": [\n" +
                "                          {\n" +
                "                            \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                "                            \"value\": {\n" +
                "                              \"value\": \"1\",\n" +
                "                              \"text\": \"1\"\n" +
                "                            }\n" +
                "                          }\n" +
                "                        ],\n" +
                "                        \"text\": \"1\"\n" +
                "                      }\n" +
                "                    },\n" +
                "                    {\n" +
                "                      \"type\": \"plus-symbol-spreadsheet-formula-parser-token\",\n" +
                "                      \"value\": {\n" +
                "                        \"value\": \"+\",\n" +
                "                        \"text\": \"+\"\n" +
                "                      }\n" +
                "                    },\n" +
                "                    {\n" +
                "                      \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                "                      \"value\": {\n" +
                "                        \"value\": [\n" +
                "                          {\n" +
                "                            \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                "                            \"value\": {\n" +
                "                              \"value\": \"2\",\n" +
                "                              \"text\": \"2\"\n" +
                "                            }\n" +
                "                          }\n" +
                "                        ],\n" +
                "                        \"text\": \"2\"\n" +
                "                      }\n" +
                "                    }\n" +
                "                  ],\n" +
                "                  \"text\": \"1+2\"\n" +
                "                }\n" +
                "              }\n" +
                "            ],\n" +
                "            \"text\": \"=1+2\"\n" +
                "          }\n" +
                "        },\n" +
                "        \"expression\": {\n" +
                "          \"type\": \"add-expression\",\n" +
                "          \"value\": [\n" +
                "            {\n" +
                "              \"type\": \"value-expression\",\n" +
                "              \"value\": {\n" +
                "                \"type\": \"expression-number\",\n" +
                "                \"value\": \"1\"\n" +
                "              }\n" +
                "            },\n" +
                "            {\n" +
                "              \"type\": \"value-expression\",\n" +
                "              \"value\": {\n" +
                "                \"type\": \"expression-number\",\n" +
                "                \"value\": \"2\"\n" +
                "              }\n" +
                "            }\n" +
                "          ]\n" +
                "        },\n" +
                "        \"value\": {\n" +
                "          \"type\": \"expression-number\",\n" +
                "          \"value\": \"3\"\n" +
                "        }\n" +
                "      },\n" +
                "      \"output\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"value\": \"Number 003.000\"\n" +
                "      }\n" +
                "    }\n" +
                "  },\n" +
                "  \"columnWidths\": {\n" +
                "    \"A\": 100\n" +
                "  },\n" +
                "  \"rowHeights\": {\n" +
                "    \"1\": 50\n" +
                "  },\n" +
                "  \"columnCount\": 1,\n" +
                "  \"rowCount\": 1\n" +
                "}"
        );
    }

    @Test
    public void testCellSaveSelectionUrlQueryParameterGet() {
        this.createSpreadsheetSaveCellAndCheck(
            "=\"Hello 123\"",
            "?home=A1&width=1000&height=800&selectionType=cell&selection=A2&window=",
            "{\n" +
                "  \"cells\": {\n" +
                "    \"A1\": {\n" +
                "      \"formula\": {\n" +
                "        \"text\": \"=\\\"Hello 123\\\"\",\n" +
                "        \"token\": {\n" +
                "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                "          \"value\": {\n" +
                "            \"value\": [\n" +
                "              {\n" +
                "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": \"=\",\n" +
                "                  \"text\": \"=\"\n" +
                "                }\n" +
                "              },\n" +
                "              {\n" +
                "                \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": [\n" +
                "                    {\n" +
                "                      \"type\": \"double-quote-symbol-spreadsheet-formula-parser-token\",\n" +
                "                      \"value\": {\n" +
                "                        \"value\": \"\\\"\",\n" +
                "                        \"text\": \"\\\"\"\n" +
                "                      }\n" +
                "                    },\n" +
                "                    {\n" +
                "                      \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                "                      \"value\": {\n" +
                "                        \"value\": \"Hello 123\",\n" +
                "                        \"text\": \"Hello 123\"\n" +
                "                      }\n" +
                "                    },\n" +
                "                    {\n" +
                "                      \"type\": \"double-quote-symbol-spreadsheet-formula-parser-token\",\n" +
                "                      \"value\": {\n" +
                "                        \"value\": \"\\\"\",\n" +
                "                        \"text\": \"\\\"\"\n" +
                "                      }\n" +
                "                    }\n" +
                "                  ],\n" +
                "                  \"text\": \"\\\"Hello 123\\\"\"\n" +
                "                }\n" +
                "              }\n" +
                "            ],\n" +
                "            \"text\": \"=\\\"Hello 123\\\"\"\n" +
                "          }\n" +
                "        },\n" +
                "        \"expression\": {\n" +
                "          \"type\": \"value-expression\",\n" +
                "          \"value\": \"Hello 123\"\n" +
                "        },\n" +
                "        \"value\": \"Hello 123\"\n" +
                "      },\n" +
                "      \"output\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"value\": \"Text Hello 123\"\n" +
                "      }\n" +
                "    }\n" +
                "  },\n" +
                "  \"columnWidths\": {\n" +
                "    \"A\": 100\n" +
                "  },\n" +
                "  \"rowHeights\": {\n" +
                "    \"1\": 50\n" +
                "  },\n" +
                "  \"columnCount\": 1,\n" +
                "  \"rowCount\": 1\n" +
                "}"
        );
    }

    // sort.............................................................................................................

    @Test
    public void testCellSortGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/A1",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY
                    .setCells(
                        Sets.of(
                            SpreadsheetSelection.A1
                                .setFormula(
                                    formula("'Zebra'")
                                )
                        )
                    )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"'Zebra'\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"'\",\n" +
                    "                  \"text\": \"'\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"Zebra'\",\n" +
                    "                  \"text\": \"Zebra'\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"'Zebra'\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": \"Zebra'\"\n" +
                    "        },\n" +
                    "        \"value\": \"Zebra'\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text Zebra'\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );

        // create another cell on the second row.
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/A2",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY
                    .setCells(
                        Sets.of(
                            SpreadsheetSelection.parseCell("A2")
                                .setFormula(
                                    formula("'Avacado'")
                                )
                        )
                    )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A2\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"'Avacado'\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"'\",\n" +
                    "                  \"text\": \"'\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"Avacado'\",\n" +
                    "                  \"text\": \"Avacado'\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"'Avacado'\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": \"Avacado'\"\n" +
                    "        },\n" +
                    "        \"value\": \"Avacado'\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text Avacado'\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 2\n" +
                    "}",
                DELTA
            )
        );

        // sort the two cells created, they should be swapped by the sort
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/cell/A1:B2/sort?comparators=A=text",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"'Avacado'\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"'\",\n" +
                    "                  \"text\": \"'\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"Avacado'\",\n" +
                    "                  \"text\": \"Avacado'\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"'Avacado'\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": \"Avacado'\"\n" +
                    "        },\n" +
                    "        \"value\": \"Avacado'\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text Avacado'\"\n" +
                    "      }\n" +
                    "    },\n" +
                    "    \"A2\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"'Zebra'\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"'\",\n" +
                    "                  \"text\": \"'\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"Zebra'\",\n" +
                    "                  \"text\": \"Zebra'\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"'Zebra'\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": \"Zebra'\"\n" +
                    "        },\n" +
                    "        \"value\": \"Zebra'\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text Zebra'\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50,\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 2\n" +
                    "}",
                DELTA
            )
        );
    }

    private TestHttpServer createSpreadsheetSaveCellAndCheck(final String formula,
                                                             final String responseJson) {
        return this.createSpreadsheetSaveCellAndCheck(formula, "", responseJson);
    }

    private TestHttpServer createSpreadsheetSaveCellAndCheck(final String formula,
                                                             final String queryParameters,
                                                             final String responseJson) {
        if (!queryParameters.isEmpty()) {
            UrlQueryString.parse(queryParameters);
        }
        final TestHttpServer server = this.startServer();

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.CREATED.status(),
                this.createMetadata()
                    .set(
                        SpreadsheetMetadataPropertyName.SPREADSHEET_ID,
                        SPREADSHEET_ID
                    )
            )
        );

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/A1" + queryParameters,
            NO_HEADERS_TRANSACTION_ID,
            toJson(SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        SpreadsheetSelection.A1
                            .setFormula(
                                formula(formula)
                            )
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                responseJson,
                DELTA
            )
        );

        return server;
    }

    @Test
    public void testCellPostSaveThenSaveAnotherCellReferencingFirst() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/A1",
            NO_HEADERS_TRANSACTION_ID,
            toJson(SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        SpreadsheetSelection.A1
                            .setFormula(
                                formula("=1+2")
                            )
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=1+2\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"addition-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": [\n" +
                    "                          {\n" +
                    "                            \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"1\",\n" +
                    "                              \"text\": \"1\"\n" +
                    "                            }\n" +
                    "                          }\n" +
                    "                        ],\n" +
                    "                        \"text\": \"1\"\n" +
                    "                      }\n" +
                    "                    },\n" +
                    "                    {\n" +
                    "                      \"type\": \"plus-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"+\",\n" +
                    "                        \"text\": \"+\"\n" +
                    "                      }\n" +
                    "                    },\n" +
                    "                    {\n" +
                    "                      \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": [\n" +
                    "                          {\n" +
                    "                            \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"2\",\n" +
                    "                              \"text\": \"2\"\n" +
                    "                            }\n" +
                    "                          }\n" +
                    "                        ],\n" +
                    "                        \"text\": \"2\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"1+2\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=1+2\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"add-expression\",\n" +
                    "          \"value\": [\n" +
                    "            {\n" +
                    "              \"type\": \"value-expression\",\n" +
                    "              \"value\": {\n" +
                    "                \"type\": \"expression-number\",\n" +
                    "                \"value\": \"1\"\n" +
                    "              }\n" +
                    "            },\n" +
                    "            {\n" +
                    "              \"type\": \"value-expression\",\n" +
                    "              \"value\": {\n" +
                    "                \"type\": \"expression-number\",\n" +
                    "                \"value\": \"2\"\n" +
                    "              }\n" +
                    "            }\n" +
                    "          ]\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"3\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 003.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/B2",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY
                    .setCells(
                        Sets.of(
                            SpreadsheetSelection.parseCell("B2")
                                .setFormula(
                                    formula("=4+A1")
                                )
                        )
                    )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"B2\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=4+A1\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"addition-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": [\n" +
                    "                          {\n" +
                    "                            \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"4\",\n" +
                    "                              \"text\": \"4\"\n" +
                    "                            }\n" +
                    "                          }\n" +
                    "                        ],\n" +
                    "                        \"text\": \"4\"\n" +
                    "                      }\n" +
                    "                    },\n" +
                    "                    {\n" +
                    "                      \"type\": \"plus-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"+\",\n" +
                    "                        \"text\": \"+\"\n" +
                    "                      }\n" +
                    "                    },\n" +
                    "                    {\n" +
                    "                      \"type\": \"cell-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": [\n" +
                    "                          {\n" +
                    "                            \"type\": \"column-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"A\",\n" +
                    "                              \"text\": \"A\"\n" +
                    "                            }\n" +
                    "                          },\n" +
                    "                          {\n" +
                    "                            \"type\": \"row-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"1\",\n" +
                    "                              \"text\": \"1\"\n" +
                    "                            }\n" +
                    "                          }\n" +
                    "                        ],\n" +
                    "                        \"text\": \"A1\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"4+A1\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=4+A1\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"add-expression\",\n" +
                    "          \"value\": [\n" +
                    "            {\n" +
                    "              \"type\": \"value-expression\",\n" +
                    "              \"value\": {\n" +
                    "                \"type\": \"expression-number\",\n" +
                    "                \"value\": \"4\"\n" +
                    "              }\n" +
                    "            },\n" +
                    "            {\n" +
                    "              \"type\": \"reference-expression\",\n" +
                    "              \"value\": {\n" +
                    "                \"type\": \"spreadsheet-cell-reference\",\n" +
                    "                \"value\": \"A1\"\n" +
                    "              }\n" +
                    "            }\n" +
                    "          ]\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"7\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 007.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 2,\n" +
                    "  \"rowCount\": 2\n" +
                    "}",
                DELTA
            )
        );
    }

    @Test
    public void testCellPostSaveTwice() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/A1",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY
                    .setCells(
                        Sets.of(
                            SpreadsheetSelection.A1
                                .setFormula(
                                    formula("=1+2")
                                )
                        )
                    )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=1+2\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"addition-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": [\n" +
                    "                          {\n" +
                    "                            \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"1\",\n" +
                    "                              \"text\": \"1\"\n" +
                    "                            }\n" +
                    "                          }\n" +
                    "                        ],\n" +
                    "                        \"text\": \"1\"\n" +
                    "                      }\n" +
                    "                    },\n" +
                    "                    {\n" +
                    "                      \"type\": \"plus-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"+\",\n" +
                    "                        \"text\": \"+\"\n" +
                    "                      }\n" +
                    "                    },\n" +
                    "                    {\n" +
                    "                      \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": [\n" +
                    "                          {\n" +
                    "                            \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"2\",\n" +
                    "                              \"text\": \"2\"\n" +
                    "                            }\n" +
                    "                          }\n" +
                    "                        ],\n" +
                    "                        \"text\": \"2\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"1+2\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=1+2\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"add-expression\",\n" +
                    "          \"value\": [\n" +
                    "            {\n" +
                    "              \"type\": \"value-expression\",\n" +
                    "              \"value\": {\n" +
                    "                \"type\": \"expression-number\",\n" +
                    "                \"value\": \"1\"\n" +
                    "              }\n" +
                    "            },\n" +
                    "            {\n" +
                    "              \"type\": \"value-expression\",\n" +
                    "              \"value\": {\n" +
                    "                \"type\": \"expression-number\",\n" +
                    "                \"value\": \"2\"\n" +
                    "              }\n" +
                    "            }\n" +
                    "          ]\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"3\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 003.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(HttpStatusCode.CREATED.status(),
                this.createMetadata()
                    .set(SpreadsheetMetadataPropertyName.SPREADSHEET_ID, SpreadsheetId.with(2L))
            )
        );

        this.checkEquals(2, this.metadataStore.count());

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/2/cell/A1",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY
                    .setCells(
                        Sets.of(
                            SpreadsheetSelection.A1
                                .setFormula(
                                    formula("=3+4")
                                )
                        )
                    )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=3+4\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"addition-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": [\n" +
                    "                          {\n" +
                    "                            \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"3\",\n" +
                    "                              \"text\": \"3\"\n" +
                    "                            }\n" +
                    "                          }\n" +
                    "                        ],\n" +
                    "                        \"text\": \"3\"\n" +
                    "                      }\n" +
                    "                    },\n" +
                    "                    {\n" +
                    "                      \"type\": \"plus-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"+\",\n" +
                    "                        \"text\": \"+\"\n" +
                    "                      }\n" +
                    "                    },\n" +
                    "                    {\n" +
                    "                      \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": [\n" +
                    "                          {\n" +
                    "                            \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"4\",\n" +
                    "                              \"text\": \"4\"\n" +
                    "                            }\n" +
                    "                          }\n" +
                    "                        ],\n" +
                    "                        \"text\": \"4\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"3+4\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=3+4\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"add-expression\",\n" +
                    "          \"value\": [\n" +
                    "            {\n" +
                    "              \"type\": \"value-expression\",\n" +
                    "              \"value\": {\n" +
                    "                \"type\": \"expression-number\",\n" +
                    "                \"value\": \"3\"\n" +
                    "              }\n" +
                    "            },\n" +
                    "            {\n" +
                    "              \"type\": \"value-expression\",\n" +
                    "              \"value\": {\n" +
                    "                \"type\": \"expression-number\",\n" +
                    "                \"value\": \"4\"\n" +
                    "              }\n" +
                    "            }\n" +
                    "          ]\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"7\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 007.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );

        // create another cell in the first spreadsheet
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/B2",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY
                    .setCells(
                        Sets.of(
                            SpreadsheetSelection.parseCell("B2")
                                .setFormula(
                                    formula("=4+A1")
                                )
                        )
                    )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"B2\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=4+A1\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"addition-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": [\n" +
                    "                          {\n" +
                    "                            \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"4\",\n" +
                    "                              \"text\": \"4\"\n" +
                    "                            }\n" +
                    "                          }\n" +
                    "                        ],\n" +
                    "                        \"text\": \"4\"\n" +
                    "                      }\n" +
                    "                    },\n" +
                    "                    {\n" +
                    "                      \"type\": \"plus-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"+\",\n" +
                    "                        \"text\": \"+\"\n" +
                    "                      }\n" +
                    "                    },\n" +
                    "                    {\n" +
                    "                      \"type\": \"cell-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": [\n" +
                    "                          {\n" +
                    "                            \"type\": \"column-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"A\",\n" +
                    "                              \"text\": \"A\"\n" +
                    "                            }\n" +
                    "                          },\n" +
                    "                          {\n" +
                    "                            \"type\": \"row-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"1\",\n" +
                    "                              \"text\": \"1\"\n" +
                    "                            }\n" +
                    "                          }\n" +
                    "                        ],\n" +
                    "                        \"text\": \"A1\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"4+A1\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=4+A1\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"add-expression\",\n" +
                    "          \"value\": [\n" +
                    "            {\n" +
                    "              \"type\": \"value-expression\",\n" +
                    "              \"value\": {\n" +
                    "                \"type\": \"expression-number\",\n" +
                    "                \"value\": \"4\"\n" +
                    "              }\n" +
                    "            },\n" +
                    "            {\n" +
                    "              \"type\": \"reference-expression\",\n" +
                    "              \"value\": {\n" +
                    "                \"type\": \"spreadsheet-cell-reference\",\n" +
                    "                \"value\": \"A1\"\n" +
                    "              }\n" +
                    "            }\n" +
                    "          ]\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"7\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 007.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 2,\n" +
                    "  \"rowCount\": 2\n" +
                    "}",
                DELTA
            )
        );
    }

    // not a perfect validation that function names are case-insensitive
    @Test
    public void testCellPostSaveFormulaWithMixedCaseFunction() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/A1",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY
                    .setCells(
                        Sets.of(
                            SpreadsheetSelection.A1
                                .setFormula(
                                    formula("=expressionfunction1()")
                                )
                        )
                    )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=expressionfunction1()\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"named-function-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"function-name-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"expressionfunction1\",\n" +
                    "                        \"text\": \"expressionfunction1\"\n" +
                    "                      }\n" +
                    "                    },\n" +
                    "                    {\n" +
                    "                      \"type\": \"function-parameters-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": [\n" +
                    "                          {\n" +
                    "                            \"type\": \"parenthesis-open-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"(\",\n" +
                    "                              \"text\": \"(\"\n" +
                    "                            }\n" +
                    "                          },\n" +
                    "                          {\n" +
                    "                            \"type\": \"parenthesis-close-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \")\",\n" +
                    "                              \"text\": \")\"\n" +
                    "                            }\n" +
                    "                          }\n" +
                    "                        ],\n" +
                    "                        \"text\": \"()\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"expressionfunction1()\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=expressionfunction1()\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"call-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"callable\": {\n" +
                    "              \"type\": \"named-function-expression\",\n" +
                    "              \"value\": \"expressionfunction1\"\n" +
                    "            }\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"123\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 123.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );
    }

    @Test
    public void testCellPatchInvalidCellReferenceFails() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.PATCH,
            "/api/spreadsheet/1/cell/!!",
            NO_HEADERS_TRANSACTION_ID,
            "{\n" +
                "  \"formulaXXX\": {\n" +
                "    \"text\": \"=2\"\n" +
                "  }\n" +
                "}",
            HttpStatusCode.BAD_REQUEST
                .setMessage("Invalid \"Label\" character '!' at 0"),
            "Invalid \"Label\" character '!' at 0"
        );
    }

    @Test
    public void testCellPatchFormula() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/A1",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY
                    .setCells(
                        Sets.of(
                            SpreadsheetSelection.A1
                                .setFormula(
                                    formula("=1+2")
                                )
                        )
                    )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=1+2\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"addition-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": [\n" +
                    "                          {\n" +
                    "                            \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"1\",\n" +
                    "                              \"text\": \"1\"\n" +
                    "                            }\n" +
                    "                          }\n" +
                    "                        ],\n" +
                    "                        \"text\": \"1\"\n" +
                    "                      }\n" +
                    "                    },\n" +
                    "                    {\n" +
                    "                      \"type\": \"plus-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"+\",\n" +
                    "                        \"text\": \"+\"\n" +
                    "                      }\n" +
                    "                    },\n" +
                    "                    {\n" +
                    "                      \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": [\n" +
                    "                          {\n" +
                    "                            \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"2\",\n" +
                    "                              \"text\": \"2\"\n" +
                    "                            }\n" +
                    "                          }\n" +
                    "                        ],\n" +
                    "                        \"text\": \"2\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"1+2\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=1+2\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"add-expression\",\n" +
                    "          \"value\": [\n" +
                    "            {\n" +
                    "              \"type\": \"value-expression\",\n" +
                    "              \"value\": {\n" +
                    "                \"type\": \"expression-number\",\n" +
                    "                \"value\": \"1\"\n" +
                    "              }\n" +
                    "            },\n" +
                    "            {\n" +
                    "              \"type\": \"value-expression\",\n" +
                    "              \"value\": {\n" +
                    "                \"type\": \"expression-number\",\n" +
                    "                \"value\": \"2\"\n" +
                    "              }\n" +
                    "            }\n" +
                    "          ]\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"3\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 003.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );

        server.handleAndCheck(
            HttpMethod.PATCH,
            "/api/spreadsheet/1/cell/A1",
            NO_HEADERS_TRANSACTION_ID,
            "{\n" +
                "  \"cells\": {\n" +
                "     \"a1\": {\n" +
                "      \"formula\": {\n" +
                "            \"text\": \"=2\"\n" +
                "          }\n" +
                "      }\n" +
                "    }\n" +
                "}",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=2\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"2\",\n" +
                    "                        \"text\": \"2\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"2\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=2\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"2\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"2\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 002.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );
    }

    @Test
    public void testCellPatchUnknownLabelFails() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.PATCH,
            "/api/spreadsheet/1/cell/UnknownLabel123",
            NO_HEADERS_TRANSACTION_ID,
            "{\n" +
                "  \"cells\": {\n" +
                "     \"ZZZ\": {\n" +
                "        \"formulaXXX\": {\n" +
                "           \"text\": \"'PatchedText123\"\n" +
                "        }\n" +
                "     }\n" +
                "  }\n" +
                "}",
            HttpStatusCode.BAD_REQUEST
                .setMessage("Label \"UnknownLabel123\" not found"),
            "Label \"UnknownLabel123\" not found"
        );
    }

    @Test
    public void testCellPatchUsingLabel() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        final SpreadsheetLabelName label = SpreadsheetSelection.labelName("ZZZ");
        final SpreadsheetCellReference cellReference = SpreadsheetSelection.parseCell("B2");
        final SpreadsheetLabelMapping mapping = label.setLabelMappingReference(cellReference);

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/label/" + label,
            NO_HEADERS_TRANSACTION_ID,
            this.toJson(
                SpreadsheetDelta.EMPTY.setLabels(
                    Sets.of(mapping)
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                this.toJson(
                    SpreadsheetDelta.EMPTY.setLabels(
                        Sets.of(mapping)
                    ).setColumnCount(
                        OptionalInt.of(0)
                    ).setRowCount(
                        OptionalInt.of(0)
                    )
                ),
                SpreadsheetDelta.class.getSimpleName()
            )
        );

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/" + cellReference,
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY
                    .setCells(
                        Sets.of(
                            cellReference
                                .setFormula(
                                    formula("'Hello")
                                )
                        )
                    )
            ).replace(cellReference.toString(), label.toString()),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"B2\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"'Hello\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"'\",\n" +
                    "                  \"text\": \"'\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"Hello\",\n" +
                    "                  \"text\": \"Hello\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"'Hello\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": \"Hello\"\n" +
                    "        },\n" +
                    "        \"value\": \"Hello\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text Hello\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"labels\": [\n" +
                    "    {\n" +
                    "      \"label\": \"ZZZ\",\n" +
                    "      \"reference\": \"B2\"\n" +
                    "    }\n" +
                    "  ],\n" +
                    "  \"references\": {\n" +
                    "    \"B2\": [\n" +
                    "      {\n" +
                    "        \"type\": \"spreadsheet-label-name\",\n" +
                    "        \"value\": \"ZZZ\"\n" +
                    "      }\n" +
                    "    ]\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 2,\n" +
                    "  \"rowCount\": 2\n" +
                    "}",
                DELTA
            )
        );

        // url and payload use label and not reference
        server.handleAndCheck(
            HttpMethod.PATCH,
            "/api/spreadsheet/1/cell/" + label,
            NO_HEADERS_TRANSACTION_ID,
            "{\n" +
                "  \"cells\": {\n" +
                "     \"ZZZ\": {\n" +
                "        \"formula\": {\n" +
                "           \"text\": \"'PatchedText123\"\n" +
                "        }\n" +
                "     }\n" +
                "  }\n" +
                "}",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"B2\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"'PatchedText123\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"'\",\n" +
                    "                  \"text\": \"'\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"PatchedText123\",\n" +
                    "                  \"text\": \"PatchedText123\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"'PatchedText123\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": \"PatchedText123\"\n" +
                    "        },\n" +
                    "        \"value\": \"PatchedText123\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text PatchedText123\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"labels\": [\n" +
                    "    {\n" +
                    "      \"label\": \"ZZZ\",\n" +
                    "      \"reference\": \"B2\"\n" +
                    "    }\n" +
                    "  ],\n" +
                    "  \"references\": {\n" +
                    "    \"B2\": [\n" +
                    "      {\n" +
                    "        \"type\": \"spreadsheet-label-name\",\n" +
                    "        \"value\": \"ZZZ\"\n" +
                    "      }\n" +
                    "    ]\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 2,\n" +
                    "  \"rowCount\": 2\n" +
                    "}",
                DELTA
            )
        );
    }

    @Test
    public void testCellDateTimeSymbolsPatch() {
        final TestHttpServer server = this.createSpreadsheetAndSaveCell();

        server.handleAndCheck(
            HttpMethod.PATCH,
            "/api/spreadsheet/1/cell/A1",
            NO_HEADERS_TRANSACTION_ID,
            "{\n" +
                "  \"cells\": {\n" +
                "    \"A1\": {\n" +
                "      \"dateTimeSymbols\": {\n" +
                "        \"ampms\": [\n" +
                "          \"am\",\n" +
                "          \"pm\"\n" +
                "        ],\n" +
                "        \"monthNames\": [\n" +
                "          \"January\",\n" +
                "          \"February\",\n" +
                "          \"March\",\n" +
                "          \"April\",\n" +
                "          \"May\",\n" +
                "          \"June\",\n" +
                "          \"July\",\n" +
                "          \"August\",\n" +
                "          \"September\",\n" +
                "          \"October\",\n" +
                "          \"November\",\n" +
                "          \"December\"\n" +
                "        ],\n" +
                "        \"monthNameAbbreviations\": [\n" +
                "          \"Jan.\",\n" +
                "          \"Feb.\",\n" +
                "          \"Mar.\",\n" +
                "          \"Apr.\",\n" +
                "          \"May\",\n" +
                "          \"Jun.\",\n" +
                "          \"Jul.\",\n" +
                "          \"Aug.\",\n" +
                "          \"Sep.\",\n" +
                "          \"Oct.\",\n" +
                "          \"Nov.\",\n" +
                "          \"Dec.\"\n" +
                "        ],\n" +
                "        \"weekDayNames\": [\n" +
                "          \"Sunday\",\n" +
                "          \"Monday\",\n" +
                "          \"Tuesday\",\n" +
                "          \"Wednesday\",\n" +
                "          \"Thursday\",\n" +
                "          \"Friday\",\n" +
                "          \"Saturday\"\n" +
                "        ],\n" +
                "        \"weekDayNameAbbreviations\": [\n" +
                "          \"Sun.\",\n" +
                "          \"Mon.\",\n" +
                "          \"Tue.\",\n" +
                "          \"Wed.\",\n" +
                "          \"Thu.\",\n" +
                "          \"Fri.\",\n" +
                "          \"Sat.\"\n" +
                "        ]\n" +
                "      }\n" +
                "    }\n" +
                "  }\n" +
                "}",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=999\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"999\",\n" +
                    "                        \"text\": \"999\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"999\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=999\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"999\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"999\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"dateTimeSymbols\": {\n" +
                    "        \"ampms\": [\n" +
                    "          \"am\",\n" +
                    "          \"pm\"\n" +
                    "        ],\n" +
                    "        \"monthNames\": [\n" +
                    "          \"January\",\n" +
                    "          \"February\",\n" +
                    "          \"March\",\n" +
                    "          \"April\",\n" +
                    "          \"May\",\n" +
                    "          \"June\",\n" +
                    "          \"July\",\n" +
                    "          \"August\",\n" +
                    "          \"September\",\n" +
                    "          \"October\",\n" +
                    "          \"November\",\n" +
                    "          \"December\"\n" +
                    "        ],\n" +
                    "        \"monthNameAbbreviations\": [\n" +
                    "          \"Jan.\",\n" +
                    "          \"Feb.\",\n" +
                    "          \"Mar.\",\n" +
                    "          \"Apr.\",\n" +
                    "          \"May\",\n" +
                    "          \"Jun.\",\n" +
                    "          \"Jul.\",\n" +
                    "          \"Aug.\",\n" +
                    "          \"Sep.\",\n" +
                    "          \"Oct.\",\n" +
                    "          \"Nov.\",\n" +
                    "          \"Dec.\"\n" +
                    "        ],\n" +
                    "        \"weekDayNames\": [\n" +
                    "          \"Sunday\",\n" +
                    "          \"Monday\",\n" +
                    "          \"Tuesday\",\n" +
                    "          \"Wednesday\",\n" +
                    "          \"Thursday\",\n" +
                    "          \"Friday\",\n" +
                    "          \"Saturday\"\n" +
                    "        ],\n" +
                    "        \"weekDayNameAbbreviations\": [\n" +
                    "          \"Sun.\",\n" +
                    "          \"Mon.\",\n" +
                    "          \"Tue.\",\n" +
                    "          \"Wed.\",\n" +
                    "          \"Thu.\",\n" +
                    "          \"Fri.\",\n" +
                    "          \"Sat.\"\n" +
                    "        ]\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 999.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );
    }

    @Test
    public void testCellDecimalNumberSymbolsPatch() {
        final TestHttpServer server = this.createSpreadsheetAndSaveCell();

        server.handleAndCheck(
            HttpMethod.PATCH,
            "/api/spreadsheet/1/cell/A1",
            NO_HEADERS_TRANSACTION_ID,
            "{\n" +
                "  \"cells\": {\n" +
                "    \"A1\": {\n" +
                "      \"decimalNumberSymbols\": {\n" +
                "        \"negativeSign\": \"-\",\n" +
                "        \"positiveSign\": \"+\",\n" +
                "        \"zeroDigit\": \"0\",\n" +
                "        \"currencySymbol\": \"$\",\n" +
                "        \"decimalSeparator\": \".\",\n" +
                "        \"exponentSymbol\": \"e\",\n" +
                "        \"groupSeparator\": \",\",\n" +
                "        \"infinitySymbol\": \"∞\",\n" +
                "        \"monetaryDecimalSeparator\": \".\",\n" +
                "        \"nanSymbol\": \"NaN\",\n" +
                "        \"percentSymbol\": \"%\",\n" +
                "        \"permillSymbol\": \"‰\"\n" +
                "      }\n" +
                "    }\n" +
                "  }\n" +
                "}",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=999\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"999\",\n" +
                    "                        \"text\": \"999\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"999\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=999\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"999\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"999\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"decimalNumberSymbols\": {\n" +
                    "        \"negativeSign\": \"-\",\n" +
                    "        \"positiveSign\": \"+\",\n" +
                    "        \"zeroDigit\": \"0\",\n" +
                    "        \"currencySymbol\": \"$\",\n" +
                    "        \"decimalSeparator\": \".\",\n" +
                    "        \"exponentSymbol\": \"e\",\n" +
                    "        \"groupSeparator\": \",\",\n" +
                    "        \"infinitySymbol\": \"∞\",\n" +
                    "        \"monetaryDecimalSeparator\": \".\",\n" +
                    "        \"nanSymbol\": \"NaN\",\n" +
                    "        \"percentSymbol\": \"%\",\n" +
                    "        \"permillSymbol\": \"‰\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 999.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );
    }

    @Test
    public void testCellPatchFormatter() {
        final TestHttpServer server = this.createSpreadsheetAndSaveCell();

        server.handleAndCheck(
            HttpMethod.PATCH,
            "/api/spreadsheet/1/cell/A1",
            NO_HEADERS_TRANSACTION_ID,
            "{\n" +
                "  \"cells\": {\n" +
                "     \"a1\": {\n" +
                "      \"formatter\": \"text @\"\n" +
                "      }\n" +
                "    }\n" +
                "}",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=999\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"999\",\n" +
                    "                        \"text\": \"999\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"999\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=999\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"999\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"999\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"formatter\": \"text @\",\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"999\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );
    }

    @Test
    public void testCellPatchLocale() {
        final TestHttpServer server = this.createSpreadsheetAndSaveCell();

        server.handleAndCheck(
            HttpMethod.PATCH,
            "/api/spreadsheet/1/cell/A1",
            NO_HEADERS_TRANSACTION_ID,
            "{\n" +
                "  \"cells\": {\n" +
                "     \"a1\": {\n" +
                "      \"locale\": \"en-AU\"\n" +
                "      }\n" +
                "    }\n" +
                "}",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=999\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"999\",\n" +
                    "                        \"text\": \"999\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"999\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=999\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"999\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"999\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"locale\": \"en-AU\",\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 999.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );
    }

    @Test
    public void testCellPatchParser() {
        final TestHttpServer server = this.createSpreadsheetAndSaveCell();

        server.handleAndCheck(
            HttpMethod.PATCH,
            "/api/spreadsheet/1/cell/A1",
            NO_HEADERS_TRANSACTION_ID,
            "{\n" +
                "  \"cells\": {\n" +
                "     \"a1\": {\n" +
                "      \"parser\": \"number ###\"\n" +
                "      }\n" +
                "    }\n" +
                "}",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=999\",\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"spreadsheet-error\",\n" +
                    "          \"value\": {\n" +
                    "            \"kind\": \"ERROR\",\n" +
                    "            \"message\": \"Invalid character '=' at 0 expected \\\"###\\\"\"\n" +
                    "          }\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"badge\",\n" +
                    "        \"value\": {\n" +
                    "          \"badgeText\": \"Invalid character '=' at 0 expected \\\"###\\\"\",\n" +
                    "          \"children\": [\n" +
                    "            {\n" +
                    "              \"type\": \"text\",\n" +
                    "              \"value\": \"#ERROR\"\n" +
                    "            }\n" +
                    "          ]\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"parser\": \"number ###\"\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );
    }

    @Test
    public void testCellPatchStyle() {
        final TestHttpServer server = this.createSpreadsheetAndSaveCell();

        server.handleAndCheck(
            HttpMethod.PATCH,
            "/api/spreadsheet/1/cell/A1",
            NO_HEADERS_TRANSACTION_ID,
            "{\n" +
                "  \"cells\": {\n" +
                "     \"a1\": {\n" +
                "      \"style\": {\n" +
                "            \"color\": \"#123456\"\n" +
                "          }\n" +
                "      }\n" +
                "    }\n" +
                "}",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=999\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"999\",\n" +
                    "                        \"text\": \"999\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"999\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=999\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"999\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"999\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text-style-node\",\n" +
                    "        \"value\": {\n" +
                    "          \"styles\": {\n" +
                    "            \"color\": \"#123456\"\n" +
                    "          },\n" +
                    "          \"children\": [\n" +
                    "            {\n" +
                    "              \"type\": \"text\",\n" +
                    "              \"value\": \"Number 999.000\"\n" +
                    "            }\n" +
                    "          ]\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"style\": \"color: #123456\"\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );
    }

    @Test
    public void testCellPatchStyleWildcard() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.PATCH,
            "/api/spreadsheet/1/cell/A1",
            NO_HEADERS_TRANSACTION_ID,
            "{\n" +
                "  \"cells\": {\n" +
                "     \"a1\": {\n" +
                "      \"style\": \"color: #123456\"\n" +
                "      }\n" +
                "    }\n" +
                "}",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": \"\",\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text-style-node\",\n" +
                    "        \"value\": {\n" +
                    "          \"styles\": {\n" +
                    "            \"color\": \"#123456\"\n" +
                    "          },\n" +
                    "          \"children\": [\n" +
                    "            {\n" +
                    "              \"type\": \"text\",\n" +
                    "              \"value\": \"Text \"\n" +
                    "            }\n" +
                    "          ]\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"style\": \"color: #123456\"\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );

        // response cell.style must not contain "color".
        server.handleAndCheck(
            HttpMethod.PATCH,
            "/api/spreadsheet/1/cell/A1",
            NO_HEADERS_TRANSACTION_ID,
            "{\n" +
                "  \"style\": {\n" +
                "    \"*\": \"text-align: LEFT\"\n" +
                "  }\n" +
                "}",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": \"\",\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text-style-node\",\n" +
                    "        \"value\": {\n" +
                    "          \"styles\": {\n" +
                    "            \"textAlign\": \"LEFT\"\n" +
                    "          },\n" +
                    "          \"children\": [\n" +
                    "            {\n" +
                    "              \"type\": \"text\",\n" +
                    "              \"value\": \"Text \"\n" +
                    "            }\n" +
                    "          ]\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"style\": \"text-align: LEFT\"\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );
    }

    @Test
    public void testCellPatchValidator() {
        final TestHttpServer server = this.createSpreadsheetAndSaveCell();

        server.handleAndCheck(
            HttpMethod.PATCH,
            "/api/spreadsheet/1/cell/A1",
            NO_HEADERS_TRANSACTION_ID,
            "{\n" +
                "  \"cells\": {\n" +
                "     \"a1\": {\n" +
                "      \"validator\": \"hello-validator\"\n" +
                "      }\n" +
                "    }\n" +
                "}",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=999\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"999\",\n" +
                    "                        \"text\": \"999\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"999\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=999\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"999\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"999\"\n" +
                    "        },\n" +
                    "        \"error\": {\n" +
                    "          \"kind\": \"VALIDATION\",\n" +
                    "          \"message\": \"Unknown validator hello-validator\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"badge\",\n" +
                    "        \"value\": {\n" +
                    "          \"badgeText\": \"Unknown validator hello-validator\",\n" +
                    "          \"children\": [\n" +
                    "            {\n" +
                    "              \"type\": \"text\",\n" +
                    "              \"value\": \"#VALUE!\"\n" +
                    "            }\n" +
                    "          ]\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"validator\": \"hello-validator\"\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );
    }

    private TestHttpServer createSpreadsheetAndSaveCell() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // create cell with formula = 999
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/A1",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY
                    .setCells(
                        Sets.of(
                            SpreadsheetSelection.A1
                                .setFormula(
                                    formula("=999")
                                )
                        )
                    )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=999\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"999\",\n" +
                    "                        \"text\": \"999\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"999\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=999\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"999\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"999\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 999.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );

        return server;
    }

    @Test
    public void testCellPatchSelectionQueryParameter() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/A1",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY
                    .setCells(
                        Sets.of(
                            SpreadsheetSelection.A1
                                .setFormula(
                                    formula("=1+2")
                                )
                        )
                    )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=1+2\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"addition-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": [\n" +
                    "                          {\n" +
                    "                            \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"1\",\n" +
                    "                              \"text\": \"1\"\n" +
                    "                            }\n" +
                    "                          }\n" +
                    "                        ],\n" +
                    "                        \"text\": \"1\"\n" +
                    "                      }\n" +
                    "                    },\n" +
                    "                    {\n" +
                    "                      \"type\": \"plus-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"+\",\n" +
                    "                        \"text\": \"+\"\n" +
                    "                      }\n" +
                    "                    },\n" +
                    "                    {\n" +
                    "                      \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": [\n" +
                    "                          {\n" +
                    "                            \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"2\",\n" +
                    "                              \"text\": \"2\"\n" +
                    "                            }\n" +
                    "                          }\n" +
                    "                        ],\n" +
                    "                        \"text\": \"2\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"1+2\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=1+2\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"add-expression\",\n" +
                    "          \"value\": [\n" +
                    "            {\n" +
                    "              \"type\": \"value-expression\",\n" +
                    "              \"value\": {\n" +
                    "                \"type\": \"expression-number\",\n" +
                    "                \"value\": \"1\"\n" +
                    "              }\n" +
                    "            },\n" +
                    "            {\n" +
                    "              \"type\": \"value-expression\",\n" +
                    "              \"value\": {\n" +
                    "                \"type\": \"expression-number\",\n" +
                    "                \"value\": \"2\"\n" +
                    "              }\n" +
                    "            }\n" +
                    "          ]\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"3\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 003.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );

        server.handleAndCheck(
            HttpMethod.PATCH,
            "/api/spreadsheet/1/cell/A1?home=A1&width=1000&height=600&selectionType=cell&selection=B2&includeFrozenColumnsRows=false",
            NO_HEADERS_TRANSACTION_ID,
            "{\n" +
                "  \"cells\": {\n" +
                "     \"a1\": {\n" +
                "      \"formula\": {\n" +
                "            \"text\": \"'PATCHED\"\n" +
                "          }\n" +
                "      }\n" +
                "    }\n" +
                "}",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"viewport\": {\n" +
                    "    \"rectangle\": \"A1:1000:600\",\n" +
                    "    \"anchoredSelection\": {\n" +
                    "      \"selection\": {\n" +
                    "        \"type\": \"spreadsheet-cell-reference\",\n" +
                    "        \"value\": \"B2\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"'PATCHED\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"'\",\n" +
                    "                  \"text\": \"'\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"PATCHED\",\n" +
                    "                  \"text\": \"PATCHED\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"'PATCHED\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": \"PATCHED\"\n" +
                    "        },\n" +
                    "        \"value\": \"PATCHED\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text PATCHED\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1,\n" +
                    "  \"window\": \"A1:J12\"\n" +
                    "}",
                DELTA
            )
        );
    }

    @Test
    public void testCellLoadViewportGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/A1",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY
                    .setCells(
                        Sets.of(
                            SpreadsheetSelection.A1
                                .setFormula(
                                    formula("=1+2")
                                )
                        )
                    )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=1+2\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"addition-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": [\n" +
                    "                          {\n" +
                    "                            \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"1\",\n" +
                    "                              \"text\": \"1\"\n" +
                    "                            }\n" +
                    "                          }\n" +
                    "                        ],\n" +
                    "                        \"text\": \"1\"\n" +
                    "                      }\n" +
                    "                    },\n" +
                    "                    {\n" +
                    "                      \"type\": \"plus-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"+\",\n" +
                    "                        \"text\": \"+\"\n" +
                    "                      }\n" +
                    "                    },\n" +
                    "                    {\n" +
                    "                      \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": [\n" +
                    "                          {\n" +
                    "                            \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"2\",\n" +
                    "                              \"text\": \"2\"\n" +
                    "                            }\n" +
                    "                          }\n" +
                    "                        ],\n" +
                    "                        \"text\": \"2\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"1+2\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=1+2\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"add-expression\",\n" +
                    "          \"value\": [\n" +
                    "            {\n" +
                    "              \"type\": \"value-expression\",\n" +
                    "              \"value\": {\n" +
                    "                \"type\": \"expression-number\",\n" +
                    "                \"value\": \"1\"\n" +
                    "              }\n" +
                    "            },\n" +
                    "            {\n" +
                    "              \"type\": \"value-expression\",\n" +
                    "              \"value\": {\n" +
                    "                \"type\": \"expression-number\",\n" +
                    "                \"value\": \"2\"\n" +
                    "              }\n" +
                    "            }\n" +
                    "          ]\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"3\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 003.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA)
        );

        // create another cell in the first spreadsheet
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/B2",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY
                    .setCells(
                        Sets.of(
                            SpreadsheetSelection.parseCell("B2")
                                .setFormula(
                                    formula("=4+A1")
                                )
                        )
                    )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"B2\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=4+A1\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"addition-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": [\n" +
                    "                          {\n" +
                    "                            \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"4\",\n" +
                    "                              \"text\": \"4\"\n" +
                    "                            }\n" +
                    "                          }\n" +
                    "                        ],\n" +
                    "                        \"text\": \"4\"\n" +
                    "                      }\n" +
                    "                    },\n" +
                    "                    {\n" +
                    "                      \"type\": \"plus-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"+\",\n" +
                    "                        \"text\": \"+\"\n" +
                    "                      }\n" +
                    "                    },\n" +
                    "                    {\n" +
                    "                      \"type\": \"cell-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": [\n" +
                    "                          {\n" +
                    "                            \"type\": \"column-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"A\",\n" +
                    "                              \"text\": \"A\"\n" +
                    "                            }\n" +
                    "                          },\n" +
                    "                          {\n" +
                    "                            \"type\": \"row-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"1\",\n" +
                    "                              \"text\": \"1\"\n" +
                    "                            }\n" +
                    "                          }\n" +
                    "                        ],\n" +
                    "                        \"text\": \"A1\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"4+A1\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=4+A1\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"add-expression\",\n" +
                    "          \"value\": [\n" +
                    "            {\n" +
                    "              \"type\": \"value-expression\",\n" +
                    "              \"value\": {\n" +
                    "                \"type\": \"expression-number\",\n" +
                    "                \"value\": \"4\"\n" +
                    "              }\n" +
                    "            },\n" +
                    "            {\n" +
                    "              \"type\": \"reference-expression\",\n" +
                    "              \"value\": {\n" +
                    "                \"type\": \"spreadsheet-cell-reference\",\n" +
                    "                \"value\": \"A1\"\n" +
                    "              }\n" +
                    "            }\n" +
                    "          ]\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"7\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 007.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 2,\n" +
                    "  \"rowCount\": 2\n" +
                    "}",
                DELTA)
        );

        // load the cells that fill the viewport
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/cell/*/force-recompute?home=A1&width=200&height=60&includeFrozenColumnsRows=false",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"viewport\": {\n" +
                    "    \"rectangle\": \"A1:200:100\"\n" +
                    "  },\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=1+2\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"addition-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": [\n" +
                    "                          {\n" +
                    "                            \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"1\",\n" +
                    "                              \"text\": \"1\"\n" +
                    "                            }\n" +
                    "                          }\n" +
                    "                        ],\n" +
                    "                        \"text\": \"1\"\n" +
                    "                      }\n" +
                    "                    },\n" +
                    "                    {\n" +
                    "                      \"type\": \"plus-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"+\",\n" +
                    "                        \"text\": \"+\"\n" +
                    "                      }\n" +
                    "                    },\n" +
                    "                    {\n" +
                    "                      \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": [\n" +
                    "                          {\n" +
                    "                            \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"2\",\n" +
                    "                              \"text\": \"2\"\n" +
                    "                            }\n" +
                    "                          }\n" +
                    "                        ],\n" +
                    "                        \"text\": \"2\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"1+2\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=1+2\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"add-expression\",\n" +
                    "          \"value\": [\n" +
                    "            {\n" +
                    "              \"type\": \"value-expression\",\n" +
                    "              \"value\": {\n" +
                    "                \"type\": \"expression-number\",\n" +
                    "                \"value\": \"1\"\n" +
                    "              }\n" +
                    "            },\n" +
                    "            {\n" +
                    "              \"type\": \"value-expression\",\n" +
                    "              \"value\": {\n" +
                    "                \"type\": \"expression-number\",\n" +
                    "                \"value\": \"2\"\n" +
                    "              }\n" +
                    "            }\n" +
                    "          ]\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"3\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 003.000\"\n" +
                    "      }\n" +
                    "    },\n" +
                    "    \"B2\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=4+A1\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"addition-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": [\n" +
                    "                          {\n" +
                    "                            \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"4\",\n" +
                    "                              \"text\": \"4\"\n" +
                    "                            }\n" +
                    "                          }\n" +
                    "                        ],\n" +
                    "                        \"text\": \"4\"\n" +
                    "                      }\n" +
                    "                    },\n" +
                    "                    {\n" +
                    "                      \"type\": \"plus-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"+\",\n" +
                    "                        \"text\": \"+\"\n" +
                    "                      }\n" +
                    "                    },\n" +
                    "                    {\n" +
                    "                      \"type\": \"cell-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": [\n" +
                    "                          {\n" +
                    "                            \"type\": \"column-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"A\",\n" +
                    "                              \"text\": \"A\"\n" +
                    "                            }\n" +
                    "                          },\n" +
                    "                          {\n" +
                    "                            \"type\": \"row-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"1\",\n" +
                    "                              \"text\": \"1\"\n" +
                    "                            }\n" +
                    "                          }\n" +
                    "                        ],\n" +
                    "                        \"text\": \"A1\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"4+A1\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=4+A1\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"add-expression\",\n" +
                    "          \"value\": [\n" +
                    "            {\n" +
                    "              \"type\": \"value-expression\",\n" +
                    "              \"value\": {\n" +
                    "                \"type\": \"expression-number\",\n" +
                    "                \"value\": \"4\"\n" +
                    "              }\n" +
                    "            },\n" +
                    "            {\n" +
                    "              \"type\": \"reference-expression\",\n" +
                    "              \"value\": {\n" +
                    "                \"type\": \"spreadsheet-cell-reference\",\n" +
                    "                \"value\": \"A1\"\n" +
                    "              }\n" +
                    "            }\n" +
                    "          ]\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"7\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 007.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"references\": {\n" +
                    "    \"A1\": [\n" +
                    "      {\n" +
                    "        \"type\": \"spreadsheet-cell-reference\",\n" +
                    "        \"value\": \"B2\"\n" +
                    "      }\n" +
                    "    ]\n" +
                    "  },\n" +
                    "  \"deletedCells\": \"B1,A2\",\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100,\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50,\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 2,\n" +
                    "  \"rowCount\": 2,\n" +
                    "  \"window\": \"A1:B2\"\n" +
                    "}",
                DELTA
            )
        );
    }

    @Test
    public void testCellLoadViewportGetWithSelectionQueryParameters() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/A1",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY
                    .setCells(
                        Sets.of(
                            SpreadsheetSelection.A1
                                .setFormula(
                                    formula("'Hello'")
                                )
                        )
                    )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"'Hello'\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"'\",\n" +
                    "                  \"text\": \"'\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"Hello'\",\n" +
                    "                  \"text\": \"Hello'\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"'Hello'\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": \"Hello'\"\n" +
                    "        },\n" +
                    "        \"value\": \"Hello'\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text Hello'\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );

        // load the cells that fill the viewport
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/cell/*/force-recompute?home=A1&width=200&height=60&selectionType=cell&selection=A1&includeFrozenColumnsRows=false",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"viewport\": {\n" +
                    "    \"rectangle\": \"A1:200:100\",\n" +
                    "    \"anchoredSelection\": {\n" +
                    "      \"selection\": {\n" +
                    "        \"type\": \"spreadsheet-cell-reference\",\n" +
                    "        \"value\": \"A1\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"'Hello'\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"'\",\n" +
                    "                  \"text\": \"'\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"Hello'\",\n" +
                    "                  \"text\": \"Hello'\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"'Hello'\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": \"Hello'\"\n" +
                    "        },\n" +
                    "        \"value\": \"Hello'\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text Hello'\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"deletedCells\": \"B1,A2,B2\",\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100,\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50,\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1,\n" +
                    "  \"window\": \"A1:B2\"\n" +
                    "}",
                DELTA
            )
        );
    }

    @Test
    public void testCellLoadViewportGetWithSelectionQueryParametersWithAnchor() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/A1",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY
                    .setCells(
                        Sets.of(
                            SpreadsheetSelection.A1
                                .setFormula(
                                    formula("'Hello'")
                                )
                        )
                    )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"'Hello'\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"'\",\n" +
                    "                  \"text\": \"'\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"Hello'\",\n" +
                    "                  \"text\": \"Hello'\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"'Hello'\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": \"Hello'\"\n" +
                    "        },\n" +
                    "        \"value\": \"Hello'\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text Hello'\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );

        // load the cells that fill the viewport
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/cell/*/force-recompute?home=A1&width=200&height=60&selectionType=cell-range&selection=A1:B2&selectionAnchor=bottom-left&includeFrozenColumnsRows=false",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"viewport\": {\n" +
                    "    \"rectangle\": \"A1:200:100\",\n" +
                    "    \"anchoredSelection\": {\n" +
                    "      \"selection\": {\n" +
                    "        \"type\": \"spreadsheet-cell-range-reference\",\n" +
                    "        \"value\": \"A1:B2\"\n" +
                    "      },\n" +
                    "      \"anchor\": \"BOTTOM_LEFT\"\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"'Hello'\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"'\",\n" +
                    "                  \"text\": \"'\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"Hello'\",\n" +
                    "                  \"text\": \"Hello'\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"'Hello'\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": \"Hello'\"\n" +
                    "        },\n" +
                    "        \"value\": \"Hello'\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text Hello'\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"deletedCells\": \"B1,A2,B2\",\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100,\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50,\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1,\n" +
                    "  \"window\": \"A1:B2\"\n" +
                    "}",
                DELTA
            )
        );
    }

    @Test
    public void testCellLoadViewportGetWithSelectionQueryParametersAnchorDefaulted() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/A1",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY
                    .setCells(
                        Sets.of(
                            SpreadsheetSelection.A1
                                .setFormula(
                                    formula("'Hello'")
                                )
                        )
                    )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"'Hello'\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"'\",\n" +
                    "                  \"text\": \"'\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"Hello'\",\n" +
                    "                  \"text\": \"Hello'\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"'Hello'\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": \"Hello'\"\n" +
                    "        },\n" +
                    "        \"value\": \"Hello'\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text Hello'\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );

        // load the cells that fill the viewport
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/cell/*/force-recompute?home=A1&width=200&height=60&selectionType=cell-range&selection=A1:B2&includeFrozenColumnsRows=false",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"viewport\": {\n" +
                    "    \"rectangle\": \"A1:200:100\",\n" +
                    "    \"anchoredSelection\": {\n" +
                    "      \"selection\": {\n" +
                    "        \"type\": \"spreadsheet-cell-range-reference\",\n" +
                    "        \"value\": \"A1:B2\"\n" +
                    "      },\n" +
                    "      \"anchor\": \"BOTTOM_RIGHT\"\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"'Hello'\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"'\",\n" +
                    "                  \"text\": \"'\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"Hello'\",\n" +
                    "                  \"text\": \"Hello'\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"'Hello'\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": \"Hello'\"\n" +
                    "        },\n" +
                    "        \"value\": \"Hello'\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text Hello'\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"deletedCells\": \"B1,A2,B2\",\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100,\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50,\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1,\n" +
                    "  \"window\": \"A1:B2\"\n" +
                    "}",
                DELTA
            )
        );
    }

    @Test
    public void testCellLoadViewportGetWithSelectionAndNavigationQueryParameters() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/A1",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY
                    .setCells(
                        Sets.of(
                            SpreadsheetSelection.A1
                                .setFormula(
                                    formula("'Hello'")
                                )
                        )
                    )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"'Hello'\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"'\",\n" +
                    "                  \"text\": \"'\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"Hello'\",\n" +
                    "                  \"text\": \"Hello'\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"'Hello'\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": \"Hello'\"\n" +
                    "        },\n" +
                    "        \"value\": \"Hello'\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text Hello'\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );

        // load the cells that fill the viewport
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/cell/*/force-recompute?home=A1&width=200&height=60&selectionType=cell&selection=A1&navigation=move%26extend+right+column&includeFrozenColumnsRows=false",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"viewport\": {\n" +
                    "    \"rectangle\": \"A1:200:100\",\n" +
                    "    \"anchoredSelection\": {\n" +
                    "      \"selection\": {\n" +
                    "        \"type\": \"spreadsheet-cell-range-reference\",\n" +
                    "        \"value\": \"A1:B1\"\n" +
                    "      },\n" +
                    "      \"anchor\": \"TOP_LEFT\"\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"'Hello'\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"'\",\n" +
                    "                  \"text\": \"'\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"Hello'\",\n" +
                    "                  \"text\": \"Hello'\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"'Hello'\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": \"Hello'\"\n" +
                    "        },\n" +
                    "        \"value\": \"Hello'\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text Hello'\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"deletedCells\": \"B1,A2,B2\",\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100,\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50,\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1,\n" +
                    "  \"window\": \"A1:B2\"\n" +
                    "}",
                DELTA
            )
        );

        // verify metadata was updated and saved.
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"spreadsheetId\": \"1\",\n" +
                    "  \"auditInfo\": {\n" +
                    "    \"createdBy\": \"user123@example.com\",\n" +
                    "    \"createdTimestamp\": \"1999-12-31T12:58:59\",\n" +
                    "    \"modifiedBy\": \"user123@example.com\",\n" +
                    "    \"modifiedTimestamp\": \"1999-12-31T12:58:59\"\n" +
                    "  },\n" +
                    "  \"autoHideScrollbars\": false,\n" +
                    "  \"cellCharacterWidth\": 1,\n" +
                    "  \"color1\": \"black\",\n" +
                    "  \"color2\": \"white\",\n" +
                    "  \"colorBlack\": 1,\n" +
                    "  \"colorWhite\": 2,\n" +
                    "  \"comparators\": \"background-color, border-bottom-color, border-color, border-left-color, border-right-color, border-top-color, color, currency, custom-list, custom-list-case-insensitive, date, date-time, day-of-month, day-of-week, error, formatter, hour-of-am-pm, hour-of-day, locale, minute-of-hour, month-of-year, nano-of-second, number, outline-color, parser, seconds-of-minute, text, text-case-insensitive, text-decoration-color, text-with-numbers, text-with-numbers-case-insensitive, time, validator, value-type, year\",\n" +
                    "  \"converters\": \"binary, binary-to-text, boolean, boolean-to-text, collection, collection-to, collection-to-list, color, color-to-number, csv, currency, currency-code-to-currency, currency-value-to, currency-value-to-number, date-time, date-time-symbols, decimal-number-symbols, environment, environment-to-binary, environment-to-text, error-throwing, error-to-error, error-to-number, expression, form-and-validation, format-pattern-to-string, json, json-node-to, locale, locale-to-text, logging, net, never, null-to-number, number, number-to-color, number-to-currency-value, number-to-number, number-to-text, object-to-text, optional-to, pipe-string-list, plugins, properties, properties-to-date-time-symbols, properties-to-decimal-number-symbols, properties-to-spreadsheet-metadata, properties-to-text-style, semi-colon-string-list, simple, spreadsheet-cell-set, spreadsheet-id-to-spreadsheet-metadata, spreadsheet-metadata, spreadsheet-metadata-to-text, spreadsheet-selection, spreadsheet-selection-to-spreadsheet-selection, spreadsheet-selection-to-text, storage, storage-binary-to-storage-value-binary, storage-binary-to-storage-value-csv, storage-binary-to-storage-value-environment, storage-binary-to-storage-value-expression, storage-binary-to-storage-value-json, storage-binary-to-storage-value-pipe-string-list, storage-binary-to-storage-value-properties, storage-binary-to-storage-value-semi-colon-string-list, storage-binary-to-storage-value-tsv, storage-binary-to-storage-value-txt, storage-value-info-list-to-text, storage-value-to-multi-line-text-csv, storage-value-to-multi-line-text-environment, storage-value-to-multi-line-text-expression, storage-value-to-multi-line-text-json, storage-value-to-multi-line-text-pipe-string-list, storage-value-to-multi-line-text-properties, storage-value-to-multi-line-text-semi-colon-string-list, storage-value-to-multi-line-text-tsv, storage-value-to-multi-line-text-txt, storage-value-to-storage-binary-binary, storage-value-to-storage-binary-csv, storage-value-to-storage-binary-environment, storage-value-to-storage-binary-expression, storage-value-to-storage-binary-json, storage-value-to-storage-binary-multi-line-text, storage-value-to-storage-binary-pipe-string-list, storage-value-to-storage-binary-properties, storage-value-to-storage-binary-semi-colon-string-list, storage-value-to-storage-binary-tsv, storage-value-to-storage-binary-txt, style, system, template, text, text-node, text-to-binary, text-to-boolean-list, text-to-border, text-to-charset, text-to-color, text-to-converter-selector, text-to-csv-string-list, text-to-currency, text-to-currency-code, text-to-currency-exchange-rater-selector, text-to-currency-value, text-to-date-list, text-to-date-time-list, text-to-email-address, text-to-environment, text-to-environment-value-name, text-to-error, text-to-expression, text-to-expression-function-selector, text-to-flag, text-to-form-name, text-to-has-host-address, text-to-host-address, text-to-indentation, text-to-json-node, text-to-json-pointer, text-to-json-selector, text-to-line-ending, text-to-locale, text-to-locale-language-tag, text-to-logging-level, text-to-margin, text-to-media-type, text-to-number-list, text-to-object, text-to-padding, text-to-path, text-to-pipe-string-list, text-to-properties, text-to-semi-colon-string-list, text-to-spreadsheet-comparator-selector, text-to-spreadsheet-formatter-selector, text-to-spreadsheet-id, text-to-spreadsheet-metadata, text-to-spreadsheet-metadata-color, text-to-spreadsheet-metadata-property-name, text-to-spreadsheet-name, text-to-spreadsheet-parser-selector, text-to-spreadsheet-selection, text-to-spreadsheet-text, text-to-storage-path, text-to-string-list, text-to-template-value-name, text-to-text, text-to-text-node, text-to-text-style, text-to-text-style-property-name, text-to-time-list, text-to-tsv-string-list, text-to-url, text-to-url-fragment, text-to-url-query-string, text-to-validation-error, text-to-validator-selector, text-to-value-type, text-to-web-color-name, text-to-zone-offset, to-binary, to-boolean, to-color, to-color-properties, to-csv-string-list, to-currency, to-currency-code, to-currency-value, to-date-time-symbols, to-decimal-number-symbols, to-environment, to-expression, to-formatter-selector, to-has-host-address, to-host-address, to-json-node, to-locale, to-locale-language-tag, to-multi-line-text, to-number, to-parser-selector, to-pipe-string-list, to-properties, to-semi-colon-string-list, to-spreadsheet-id, to-spreadsheet-selection, to-style, to-styleable, to-text, to-text-node, to-tsv-string-list, to-validation-checkbox, to-validation-choice, to-validation-choice-list, to-validation-error-list, to-validator-selector, to-value, to-value-type, tsv, url, url-to-hyperlink, url-to-image, value\",\n" +
                    "  \"currency\": \"AUD\",\n" +
                    "  \"dateFormatter\": \"date \\\"Date\\\" yyyy/mm/dd\",\n" +
                    "  \"dateOffset\": \"-25569\",\n" +
                    "  \"dateParser\": \"date yyyy/mm/dd\",\n" +
                    "  \"dateTimeFormatter\": \"date-time \\\"DateTime\\\" yyyy/mm/dd hh:mm\",\n" +
                    "  \"dateTimeParser\": \"date-time yyyy/mm/dd hh:mm\",\n" +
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
                    "  },\n" +
                    "  \"decimalNumberDigitCount\": 9,\n" +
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
                    "  },\n" +
                    "  \"defaultFormHandler\": \"basic\",\n" +
                    "  \"defaultYear\": 2000,\n" +
                    "  \"errorFormatter\": \"badge-error text @\",\n" +
                    "  \"exporters\": \"collection, empty, json\",\n" +
                    "  \"expressionNumberKind\": \"BIG_DECIMAL\",\n" +
                    "  \"formatters\": \"accounting, automatic, badge-error, collection, currency, date, date-time, default-text, expression, full-date, full-date-time, full-time, general, hyperlinking, long-date, long-date-time, long-time, medium-date, medium-date-time, medium-time, number, percent, scientific, short-date, short-date-time, short-time, text, time\",\n" +
                    "  \"formattingConverter\": \"collection(null-to-number, simple, boolean, number, date-time, environment, locale, value, color, expression, currency, logging, plugins, properties, spreadsheet-metadata, storage, style, text-node, template, net, binary, text, json, optional-to, collection-to, error-throwing)\",\n" +
                    "  \"formattingCurrencyExchangeRater\": \"storage-properties(\\\"/samples/CurrencyExchangeRates.properties\\\")\",\n" +
                    "  \"formattingFunctions\": \"@\",\n" +
                    "  \"formHandlers\": \"\",\n" +
                    "  \"formulaConverter\": \"collection(null-to-number, simple, boolean, number, date-time, environment, locale, value, color, expression, currency, logging, plugins, properties, spreadsheet-metadata, storage, style, text-node, template, net, binary, text, json, optional-to, collection-to, error-throwing)\",\n" +
                    "  \"formulaCurrencyExchangeRater\": \"storage-properties(\\\"/samples/CurrencyExchangeRates.properties\\\")\",\n" +
                    "  \"formulaFunctions\": \"@ExpressionFunction1, ExpressionFunction2\",\n" +
                    "  \"functions\": \"@ExpressionFunction1, ExpressionFunction2\",\n" +
                    "  \"importers\": \"collection, empty, json\",\n" +
                    "  \"locale\": \"en-AU\",\n" +
                    "  \"numberFormatter\": \"number \\\"Number\\\" 000.000\",\n" +
                    "  \"numberParser\": \"number 000.000\",\n" +
                    "  \"parsers\": \"date, date-time, full-date, full-date-time, full-time, general, long-date, long-date-time, long-time, medium-date, medium-date-time, medium-time, number, short-date, short-date-time, short-time, time, whole-number\",\n" +
                    "  \"plugins\": \"\",\n" +
                    "  \"precision\": 7,\n" +
                    "  \"queryConverter\": \"collection(null-to-number, simple, boolean, number, date-time, environment, locale, value, color, expression, properties, spreadsheet-metadata, style, text-node, template, net, binary, text, optional-to, collection-to, error-throwing)\",\n" +
                    "  \"queryFunctions\": \"@\",\n" +
                    "  \"roundingMode\": \"HALF_UP\",\n" +
                    "  \"scriptingConverter\": \"collection(null-to-number, simple, boolean, number, date-time, environment, locale, value, color, expression, currency, logging, plugins, properties, spreadsheet-metadata, storage, style, text-node, template, net, binary, text, json, optional-to, collection-to, error-throwing)\",\n" +
                    "  \"scriptingCurrencyExchangeRater\": \"storage-properties(\\\"/samples/CurrencyExchangeRates.properties\\\")\",\n" +
                    "  \"scriptingFunctions\": \"@\",\n" +
                    "  \"showFormulaEditor\": true,\n" +
                    "  \"showFormulas\": false,\n" +
                    "  \"showGridLines\": true,\n" +
                    "  \"showHeadings\": true,\n" +
                    "  \"sortComparators\": \"background-color, border-bottom-color, border-color, border-left-color, border-right-color, border-top-color, color, currency, custom-list, custom-list-case-insensitive, date, datetime, day-of-month, day-of-year, formatter, hour-of-ampm, hour-of-day, locale, minute-of-hour, month-of-year, nano-of-second, number, outline-color, parser, seconds-of-minute, text, text-case-insensitive, time, validator, value-type, year\",\n" +
                    "  \"sortConverter\": \"collection(null-to-number, simple, boolean, number, date-time, locale, value, text, optional-to, collection-to)\",\n" +
                    "  \"style\": \"height: 50px; width: 100px\",\n" +
                    "  \"textFormatter\": \"text \\\"Text\\\" @\",\n" +
                    "  \"timeFormatter\": \"time \\\"Time\\\" hh:mm\",\n" +
                    "  \"timeParser\": \"time hh:mm\",\n" +
                    "  \"twoDigitYear\": 50,\n" +
                    "  \"validationConverter\": \"collection(null-to-number, simple, boolean, number, date-time, environment, value, expression, form-and-validation, locale, logging, plugins, properties, template, text, json, optional-to, collection-to, error-throwing)\",\n" +
                    "  \"validationCurrencyExchangeRater\": \"storage-properties(\\\"/samples/CurrencyExchangeRates.properties\\\")\",\n" +
                    "  \"validationFunctions\": \"@\",\n" +
                    "  \"validationValidators\": \"absolute-url, checkbox, choice-list, collection, email-address, expression, non-null, text-length, text-mask\",\n" +
                    "  \"validators\": \"absolute-url, checkbox, choice-list, collection, email-address, expression, non-null, text-length, text-mask\",\n" +
                    "  \"valueSeparator\": \",\",\n" +
                    "  \"viewportHome\": \"A1\",\n" +
                    "  \"viewportSelection\": {\n" +
                    "    \"selection\": {\n" +
                    "      \"type\": \"spreadsheet-cell-range-reference\",\n" +
                    "      \"value\": \"A1:B1\"\n" +
                    "    },\n" +
                    "    \"anchor\": \"TOP_LEFT\"\n" +
                    "  }\n" +
                    "}",
                SpreadsheetMetadata.class.getSimpleName()
            )
        );
    }

    @Test
    public void testCellLoadViewportGetWithSelectionLabelAndNavigationQueryParameters() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;
        final SpreadsheetLabelName label123 = SpreadsheetSelection.labelName("Label123");
        final SpreadsheetLabelMapping mapping = label123.setLabelMappingReference(a1);

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/label/",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setLabels(
                    Sets.of(mapping)
                )
            ),
            this.response(
                HttpStatusCode.CREATED.status(),
                this.toJson(
                    SpreadsheetDelta.EMPTY.setLabels(
                        Sets.of(mapping)
                    ).setColumnCount(
                        OptionalInt.of(0)
                    ).setRowCount(
                        OptionalInt.of(0)
                    )
                ),
                SpreadsheetDelta.class.getSimpleName()
            )
        );

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/A1",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY
                    .setCells(
                        Sets.of(
                            a1.setFormula(
                                formula("'Hello'")
                            )
                        )
                    )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"'Hello'\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"'\",\n" +
                    "                  \"text\": \"'\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"Hello'\",\n" +
                    "                  \"text\": \"Hello'\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"'Hello'\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": \"Hello'\"\n" +
                    "        },\n" +
                    "        \"value\": \"Hello'\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text Hello'\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"labels\": [\n" +
                    "    {\n" +
                    "      \"label\": \"Label123\",\n" +
                    "      \"reference\": \"A1\"\n" +
                    "    }\n" +
                    "  ],\n" +
                    "  \"references\": {\n" +
                    "    \"A1\": [\n" +
                    "      {\n" +
                    "        \"type\": \"spreadsheet-label-name\",\n" +
                    "        \"value\": \"Label123\"\n" +
                    "      }\n" +
                    "    ]\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );

        // load the cells that fill the viewport
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/cell/*/force-recompute?home=A1&width=200&height=60&selectionType=label&selection=Label123&navigation=move%26extend+right+column&includeFrozenColumnsRows=false",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"viewport\": {\n" +
                    "    \"rectangle\": \"A1:200:100\",\n" +
                    "    \"anchoredSelection\": {\n" +
                    "      \"selection\": {\n" +
                    "        \"type\": \"spreadsheet-cell-range-reference\",\n" +
                    "        \"value\": \"A1:B1\"\n" +
                    "      },\n" +
                    "      \"anchor\": \"TOP_LEFT\"\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"'Hello'\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"'\",\n" +
                    "                  \"text\": \"'\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"Hello'\",\n" +
                    "                  \"text\": \"Hello'\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"'Hello'\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": \"Hello'\"\n" +
                    "        },\n" +
                    "        \"value\": \"Hello'\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text Hello'\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"labels\": [\n" +
                    "    {\n" +
                    "      \"label\": \"Label123\",\n" +
                    "      \"reference\": \"A1\"\n" +
                    "    }\n" +
                    "  ],\n" +
                    "  \"references\": {\n" +
                    "    \"A1\": [\n" +
                    "      {\n" +
                    "        \"type\": \"spreadsheet-label-name\",\n" +
                    "        \"value\": \"Label123\"\n" +
                    "      }\n" +
                    "    ]\n" +
                    "  },\n" +
                    "  \"deletedCells\": \"B1,A2,B2\",\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100,\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50,\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1,\n" +
                    "  \"window\": \"A1:B2\"\n" +
                    "}",
                DELTA
            )
        );
    }

    @Test
    public void testCellLoadGetWithFunctionMissingFromFormulaExpressions() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/A1",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY
                    .setCells(
                        Sets.of(
                            a1.setFormula(
                                formula("=ExpressionFunction1()")
                            )
                        )
                    )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=ExpressionFunction1()\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"named-function-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"function-name-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"ExpressionFunction1\",\n" +
                    "                        \"text\": \"ExpressionFunction1\"\n" +
                    "                      }\n" +
                    "                    },\n" +
                    "                    {\n" +
                    "                      \"type\": \"function-parameters-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": [\n" +
                    "                          {\n" +
                    "                            \"type\": \"parenthesis-open-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"(\",\n" +
                    "                              \"text\": \"(\"\n" +
                    "                            }\n" +
                    "                          },\n" +
                    "                          {\n" +
                    "                            \"type\": \"parenthesis-close-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \")\",\n" +
                    "                              \"text\": \")\"\n" +
                    "                            }\n" +
                    "                          }\n" +
                    "                        ],\n" +
                    "                        \"text\": \"()\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"ExpressionFunction1()\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=ExpressionFunction1()\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"call-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"callable\": {\n" +
                    "              \"type\": \"named-function-expression\",\n" +
                    "              \"value\": \"ExpressionFunction1\"\n" +
                    "            }\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"123\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 123.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );

        // PATCH remove "ExpressionFunction1" from "formula-functions"
        server.handleAndCheck(
            HttpMethod.PATCH,
            "/api/spreadsheet/1",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetMetadataPropertyName.FORMULA_FUNCTIONS.patch(
                    SpreadsheetExpressionFunctions.parseAliasSet("ExpressionFunction2")
                )
            ),
            removeLastModified(
                this.response(
                    HttpStatusCode.OK.status(),
                    "{\n" +
                        "  \"spreadsheetId\": \"1\",\n" +
                        "  \"auditInfo\": {\n" +
                        "    \"createdBy\": \"user123@example.com\",\n" +
                        "    \"createdTimestamp\": \"1999-12-31T12:58:59\",\n" +
                        "    \"modifiedBy\": \"user123@example.com\",\n" +
                        "    \"modifiedTimestamp\": \"1999-12-31T12:58:59\"\n" +
                        "  },\n" +
                        "  \"autoHideScrollbars\": false,\n" +
                        "  \"cellCharacterWidth\": 1,\n" +
                        "  \"color1\": \"black\",\n" +
                        "  \"color2\": \"white\",\n" +
                        "  \"colorBlack\": 1,\n" +
                        "  \"colorWhite\": 2,\n" +
                        "  \"comparators\": \"background-color, border-bottom-color, border-color, border-left-color, border-right-color, border-top-color, color, currency, custom-list, custom-list-case-insensitive, date, date-time, day-of-month, day-of-week, error, formatter, hour-of-am-pm, hour-of-day, locale, minute-of-hour, month-of-year, nano-of-second, number, outline-color, parser, seconds-of-minute, text, text-case-insensitive, text-decoration-color, text-with-numbers, text-with-numbers-case-insensitive, time, validator, value-type, year\",\n" +
                        "  \"converters\": \"binary, binary-to-text, boolean, boolean-to-text, collection, collection-to, collection-to-list, color, color-to-number, csv, currency, currency-code-to-currency, currency-value-to, currency-value-to-number, date-time, date-time-symbols, decimal-number-symbols, environment, environment-to-binary, environment-to-text, error-throwing, error-to-error, error-to-number, expression, form-and-validation, format-pattern-to-string, json, json-node-to, locale, locale-to-text, logging, net, never, null-to-number, number, number-to-color, number-to-currency-value, number-to-number, number-to-text, object-to-text, optional-to, pipe-string-list, plugins, properties, properties-to-date-time-symbols, properties-to-decimal-number-symbols, properties-to-spreadsheet-metadata, properties-to-text-style, semi-colon-string-list, simple, spreadsheet-cell-set, spreadsheet-id-to-spreadsheet-metadata, spreadsheet-metadata, spreadsheet-metadata-to-text, spreadsheet-selection, spreadsheet-selection-to-spreadsheet-selection, spreadsheet-selection-to-text, storage, storage-binary-to-storage-value-binary, storage-binary-to-storage-value-csv, storage-binary-to-storage-value-environment, storage-binary-to-storage-value-expression, storage-binary-to-storage-value-json, storage-binary-to-storage-value-pipe-string-list, storage-binary-to-storage-value-properties, storage-binary-to-storage-value-semi-colon-string-list, storage-binary-to-storage-value-tsv, storage-binary-to-storage-value-txt, storage-value-info-list-to-text, storage-value-to-multi-line-text-csv, storage-value-to-multi-line-text-environment, storage-value-to-multi-line-text-expression, storage-value-to-multi-line-text-json, storage-value-to-multi-line-text-pipe-string-list, storage-value-to-multi-line-text-properties, storage-value-to-multi-line-text-semi-colon-string-list, storage-value-to-multi-line-text-tsv, storage-value-to-multi-line-text-txt, storage-value-to-storage-binary-binary, storage-value-to-storage-binary-csv, storage-value-to-storage-binary-environment, storage-value-to-storage-binary-expression, storage-value-to-storage-binary-json, storage-value-to-storage-binary-multi-line-text, storage-value-to-storage-binary-pipe-string-list, storage-value-to-storage-binary-properties, storage-value-to-storage-binary-semi-colon-string-list, storage-value-to-storage-binary-tsv, storage-value-to-storage-binary-txt, style, system, template, text, text-node, text-to-binary, text-to-boolean-list, text-to-border, text-to-charset, text-to-color, text-to-converter-selector, text-to-csv-string-list, text-to-currency, text-to-currency-code, text-to-currency-exchange-rater-selector, text-to-currency-value, text-to-date-list, text-to-date-time-list, text-to-email-address, text-to-environment, text-to-environment-value-name, text-to-error, text-to-expression, text-to-expression-function-selector, text-to-flag, text-to-form-name, text-to-has-host-address, text-to-host-address, text-to-indentation, text-to-json-node, text-to-json-pointer, text-to-json-selector, text-to-line-ending, text-to-locale, text-to-locale-language-tag, text-to-logging-level, text-to-margin, text-to-media-type, text-to-number-list, text-to-object, text-to-padding, text-to-path, text-to-pipe-string-list, text-to-properties, text-to-semi-colon-string-list, text-to-spreadsheet-comparator-selector, text-to-spreadsheet-formatter-selector, text-to-spreadsheet-id, text-to-spreadsheet-metadata, text-to-spreadsheet-metadata-color, text-to-spreadsheet-metadata-property-name, text-to-spreadsheet-name, text-to-spreadsheet-parser-selector, text-to-spreadsheet-selection, text-to-spreadsheet-text, text-to-storage-path, text-to-string-list, text-to-template-value-name, text-to-text, text-to-text-node, text-to-text-style, text-to-text-style-property-name, text-to-time-list, text-to-tsv-string-list, text-to-url, text-to-url-fragment, text-to-url-query-string, text-to-validation-error, text-to-validator-selector, text-to-value-type, text-to-web-color-name, text-to-zone-offset, to-binary, to-boolean, to-color, to-color-properties, to-csv-string-list, to-currency, to-currency-code, to-currency-value, to-date-time-symbols, to-decimal-number-symbols, to-environment, to-expression, to-formatter-selector, to-has-host-address, to-host-address, to-json-node, to-locale, to-locale-language-tag, to-multi-line-text, to-number, to-parser-selector, to-pipe-string-list, to-properties, to-semi-colon-string-list, to-spreadsheet-id, to-spreadsheet-selection, to-style, to-styleable, to-text, to-text-node, to-tsv-string-list, to-validation-checkbox, to-validation-choice, to-validation-choice-list, to-validation-error-list, to-validator-selector, to-value, to-value-type, tsv, url, url-to-hyperlink, url-to-image, value\",\n" +
                        "  \"currency\": \"AUD\",\n" +
                        "  \"dateFormatter\": \"date \\\"Date\\\" yyyy/mm/dd\",\n" +
                        "  \"dateOffset\": \"-25569\",\n" +
                        "  \"dateParser\": \"date yyyy/mm/dd\",\n" +
                        "  \"dateTimeFormatter\": \"date-time \\\"DateTime\\\" yyyy/mm/dd hh:mm\",\n" +
                        "  \"dateTimeParser\": \"date-time yyyy/mm/dd hh:mm\",\n" +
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
                        "  },\n" +
                        "  \"decimalNumberDigitCount\": 9,\n" +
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
                        "  },\n" +
                        "  \"defaultFormHandler\": \"basic\",\n" +
                        "  \"defaultYear\": 2000,\n" +
                        "  \"errorFormatter\": \"badge-error text @\",\n" +
                        "  \"exporters\": \"collection, empty, json\",\n" +
                        "  \"expressionNumberKind\": \"BIG_DECIMAL\",\n" +
                        "  \"formatters\": \"accounting, automatic, badge-error, collection, currency, date, date-time, default-text, expression, full-date, full-date-time, full-time, general, hyperlinking, long-date, long-date-time, long-time, medium-date, medium-date-time, medium-time, number, percent, scientific, short-date, short-date-time, short-time, text, time\",\n" +
                        "  \"formattingConverter\": \"collection(null-to-number, simple, boolean, number, date-time, environment, locale, value, color, expression, currency, logging, plugins, properties, spreadsheet-metadata, storage, style, text-node, template, net, binary, text, json, optional-to, collection-to, error-throwing)\",\n" +
                        "  \"formattingCurrencyExchangeRater\": \"storage-properties(\\\"/samples/CurrencyExchangeRates.properties\\\")\",\n" +
                        "  \"formattingFunctions\": \"@\",\n" +
                        "  \"formHandlers\": \"\",\n" +
                        "  \"formulaConverter\": \"collection(null-to-number, simple, boolean, number, date-time, environment, locale, value, color, expression, currency, logging, plugins, properties, spreadsheet-metadata, storage, style, text-node, template, net, binary, text, json, optional-to, collection-to, error-throwing)\",\n" +
                        "  \"formulaCurrencyExchangeRater\": \"storage-properties(\\\"/samples/CurrencyExchangeRates.properties\\\")\",\n" +
                        "  \"formulaFunctions\": \"@ExpressionFunction2\",\n" +
                        "  \"functions\": \"@ExpressionFunction1, ExpressionFunction2\",\n" +
                        "  \"importers\": \"collection, empty, json\",\n" +
                        "  \"locale\": \"en-AU\",\n" +
                        "  \"numberFormatter\": \"number \\\"Number\\\" 000.000\",\n" +
                        "  \"numberParser\": \"number 000.000\",\n" +
                        "  \"parsers\": \"date, date-time, full-date, full-date-time, full-time, general, long-date, long-date-time, long-time, medium-date, medium-date-time, medium-time, number, short-date, short-date-time, short-time, time, whole-number\",\n" +
                        "  \"plugins\": \"\",\n" +
                        "  \"precision\": 7,\n" +
                        "  \"queryConverter\": \"collection(null-to-number, simple, boolean, number, date-time, environment, locale, value, color, expression, properties, spreadsheet-metadata, style, text-node, template, net, binary, text, optional-to, collection-to, error-throwing)\",\n" +
                        "  \"queryFunctions\": \"@\",\n" +
                        "  \"roundingMode\": \"HALF_UP\",\n" +
                        "  \"scriptingConverter\": \"collection(null-to-number, simple, boolean, number, date-time, environment, locale, value, color, expression, currency, logging, plugins, properties, spreadsheet-metadata, storage, style, text-node, template, net, binary, text, json, optional-to, collection-to, error-throwing)\",\n" +
                        "  \"scriptingCurrencyExchangeRater\": \"storage-properties(\\\"/samples/CurrencyExchangeRates.properties\\\")\",\n" +
                        "  \"scriptingFunctions\": \"@\",\n" +
                        "  \"showFormulaEditor\": true,\n" +
                        "  \"showFormulas\": false,\n" +
                        "  \"showGridLines\": true,\n" +
                        "  \"showHeadings\": true,\n" +
                        "  \"sortComparators\": \"background-color, border-bottom-color, border-color, border-left-color, border-right-color, border-top-color, color, currency, custom-list, custom-list-case-insensitive, date, datetime, day-of-month, day-of-year, formatter, hour-of-ampm, hour-of-day, locale, minute-of-hour, month-of-year, nano-of-second, number, outline-color, parser, seconds-of-minute, text, text-case-insensitive, time, validator, value-type, year\",\n" +
                        "  \"sortConverter\": \"collection(null-to-number, simple, boolean, number, date-time, locale, value, text, optional-to, collection-to)\",\n" +
                        "  \"style\": \"height: 50px; width: 100px\",\n" +
                        "  \"textFormatter\": \"text \\\"Text\\\" @\",\n" +
                        "  \"timeFormatter\": \"time \\\"Time\\\" hh:mm\",\n" +
                        "  \"timeParser\": \"time hh:mm\",\n" +
                        "  \"twoDigitYear\": 50,\n" +
                        "  \"validationConverter\": \"collection(null-to-number, simple, boolean, number, date-time, environment, value, expression, form-and-validation, locale, logging, plugins, properties, template, text, json, optional-to, collection-to, error-throwing)\",\n" +
                        "  \"validationCurrencyExchangeRater\": \"storage-properties(\\\"/samples/CurrencyExchangeRates.properties\\\")\",\n" +
                        "  \"validationFunctions\": \"@\",\n" +
                        "  \"validationValidators\": \"absolute-url, checkbox, choice-list, collection, email-address, expression, non-null, text-length, text-mask\",\n" +
                        "  \"validators\": \"absolute-url, checkbox, choice-list, collection, email-address, expression, non-null, text-length, text-mask\",\n" +
                        "  \"valueSeparator\": \",\"\n" +
                        "}",
                    SpreadsheetMetadata.class.getSimpleName()
                )
            )
        );

        // GET cell with function missing from "formula-functions" should give ERROR
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/cell/A1/force-recompute",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=ExpressionFunction1()\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"named-function-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"function-name-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"ExpressionFunction1\",\n" +
                    "                        \"text\": \"ExpressionFunction1\"\n" +
                    "                      }\n" +
                    "                    },\n" +
                    "                    {\n" +
                    "                      \"type\": \"function-parameters-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": [\n" +
                    "                          {\n" +
                    "                            \"type\": \"parenthesis-open-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"(\",\n" +
                    "                              \"text\": \"(\"\n" +
                    "                            }\n" +
                    "                          },\n" +
                    "                          {\n" +
                    "                            \"type\": \"parenthesis-close-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \")\",\n" +
                    "                              \"text\": \")\"\n" +
                    "                            }\n" +
                    "                          }\n" +
                    "                        ],\n" +
                    "                        \"text\": \"()\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"ExpressionFunction1()\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=ExpressionFunction1()\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"call-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"callable\": {\n" +
                    "              \"type\": \"named-function-expression\",\n" +
                    "              \"value\": \"ExpressionFunction1\"\n" +
                    "            }\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"spreadsheet-error\",\n" +
                    "          \"value\": {\n" +
                    "            \"kind\": \"NAME\",\n" +
                    "            \"message\": \"Function not found: \\\"ExpressionFunction1\\\"\",\n" +
                    "            \"value\": {\n" +
                    "              \"type\": \"expression-function-name\",\n" +
                    "              \"value\": \"@ExpressionFunction1\"\n" +
                    "            }\n" +
                    "          }\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"badge\",\n" +
                    "        \"value\": {\n" +
                    "          \"badgeText\": \"Function not found: \\\"ExpressionFunction1\\\"\",\n" +
                    "          \"children\": [\n" +
                    "            {\n" +
                    "              \"type\": \"text\",\n" +
                    "              \"value\": \"#NAME?\"\n" +
                    "            }\n" +
                    "          ]\n" +
                    "        }\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );

        // PATCH addd "ExpressionFunction1" back into "formula-functions"
        server.handleAndCheck(
            HttpMethod.PATCH,
            "/api/spreadsheet/1",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetMetadataPropertyName.FORMULA_FUNCTIONS.patch(
                    SpreadsheetExpressionFunctions.parseAliasSet("ExpressionFunction1")
                )
            ),
            removeLastModified(
                this.response(
                    HttpStatusCode.OK.status(),
                    "{\n" +
                        "  \"spreadsheetId\": \"1\",\n" +
                        "  \"auditInfo\": {\n" +
                        "    \"createdBy\": \"user123@example.com\",\n" +
                        "    \"createdTimestamp\": \"1999-12-31T12:58:59\",\n" +
                        "    \"modifiedBy\": \"user123@example.com\",\n" +
                        "    \"modifiedTimestamp\": \"1999-12-31T12:58:59\"\n" +
                        "  },\n" +
                        "  \"autoHideScrollbars\": false,\n" +
                        "  \"cellCharacterWidth\": 1,\n" +
                        "  \"color1\": \"black\",\n" +
                        "  \"color2\": \"white\",\n" +
                        "  \"colorBlack\": 1,\n" +
                        "  \"colorWhite\": 2,\n" +
                        "  \"comparators\": \"background-color, border-bottom-color, border-color, border-left-color, border-right-color, border-top-color, color, currency, custom-list, custom-list-case-insensitive, date, date-time, day-of-month, day-of-week, error, formatter, hour-of-am-pm, hour-of-day, locale, minute-of-hour, month-of-year, nano-of-second, number, outline-color, parser, seconds-of-minute, text, text-case-insensitive, text-decoration-color, text-with-numbers, text-with-numbers-case-insensitive, time, validator, value-type, year\",\n" +
                        "  \"converters\": \"binary, binary-to-text, boolean, boolean-to-text, collection, collection-to, collection-to-list, color, color-to-number, csv, currency, currency-code-to-currency, currency-value-to, currency-value-to-number, date-time, date-time-symbols, decimal-number-symbols, environment, environment-to-binary, environment-to-text, error-throwing, error-to-error, error-to-number, expression, form-and-validation, format-pattern-to-string, json, json-node-to, locale, locale-to-text, logging, net, never, null-to-number, number, number-to-color, number-to-currency-value, number-to-number, number-to-text, object-to-text, optional-to, pipe-string-list, plugins, properties, properties-to-date-time-symbols, properties-to-decimal-number-symbols, properties-to-spreadsheet-metadata, properties-to-text-style, semi-colon-string-list, simple, spreadsheet-cell-set, spreadsheet-id-to-spreadsheet-metadata, spreadsheet-metadata, spreadsheet-metadata-to-text, spreadsheet-selection, spreadsheet-selection-to-spreadsheet-selection, spreadsheet-selection-to-text, storage, storage-binary-to-storage-value-binary, storage-binary-to-storage-value-csv, storage-binary-to-storage-value-environment, storage-binary-to-storage-value-expression, storage-binary-to-storage-value-json, storage-binary-to-storage-value-pipe-string-list, storage-binary-to-storage-value-properties, storage-binary-to-storage-value-semi-colon-string-list, storage-binary-to-storage-value-tsv, storage-binary-to-storage-value-txt, storage-value-info-list-to-text, storage-value-to-multi-line-text-csv, storage-value-to-multi-line-text-environment, storage-value-to-multi-line-text-expression, storage-value-to-multi-line-text-json, storage-value-to-multi-line-text-pipe-string-list, storage-value-to-multi-line-text-properties, storage-value-to-multi-line-text-semi-colon-string-list, storage-value-to-multi-line-text-tsv, storage-value-to-multi-line-text-txt, storage-value-to-storage-binary-binary, storage-value-to-storage-binary-csv, storage-value-to-storage-binary-environment, storage-value-to-storage-binary-expression, storage-value-to-storage-binary-json, storage-value-to-storage-binary-multi-line-text, storage-value-to-storage-binary-pipe-string-list, storage-value-to-storage-binary-properties, storage-value-to-storage-binary-semi-colon-string-list, storage-value-to-storage-binary-tsv, storage-value-to-storage-binary-txt, style, system, template, text, text-node, text-to-binary, text-to-boolean-list, text-to-border, text-to-charset, text-to-color, text-to-converter-selector, text-to-csv-string-list, text-to-currency, text-to-currency-code, text-to-currency-exchange-rater-selector, text-to-currency-value, text-to-date-list, text-to-date-time-list, text-to-email-address, text-to-environment, text-to-environment-value-name, text-to-error, text-to-expression, text-to-expression-function-selector, text-to-flag, text-to-form-name, text-to-has-host-address, text-to-host-address, text-to-indentation, text-to-json-node, text-to-json-pointer, text-to-json-selector, text-to-line-ending, text-to-locale, text-to-locale-language-tag, text-to-logging-level, text-to-margin, text-to-media-type, text-to-number-list, text-to-object, text-to-padding, text-to-path, text-to-pipe-string-list, text-to-properties, text-to-semi-colon-string-list, text-to-spreadsheet-comparator-selector, text-to-spreadsheet-formatter-selector, text-to-spreadsheet-id, text-to-spreadsheet-metadata, text-to-spreadsheet-metadata-color, text-to-spreadsheet-metadata-property-name, text-to-spreadsheet-name, text-to-spreadsheet-parser-selector, text-to-spreadsheet-selection, text-to-spreadsheet-text, text-to-storage-path, text-to-string-list, text-to-template-value-name, text-to-text, text-to-text-node, text-to-text-style, text-to-text-style-property-name, text-to-time-list, text-to-tsv-string-list, text-to-url, text-to-url-fragment, text-to-url-query-string, text-to-validation-error, text-to-validator-selector, text-to-value-type, text-to-web-color-name, text-to-zone-offset, to-binary, to-boolean, to-color, to-color-properties, to-csv-string-list, to-currency, to-currency-code, to-currency-value, to-date-time-symbols, to-decimal-number-symbols, to-environment, to-expression, to-formatter-selector, to-has-host-address, to-host-address, to-json-node, to-locale, to-locale-language-tag, to-multi-line-text, to-number, to-parser-selector, to-pipe-string-list, to-properties, to-semi-colon-string-list, to-spreadsheet-id, to-spreadsheet-selection, to-style, to-styleable, to-text, to-text-node, to-tsv-string-list, to-validation-checkbox, to-validation-choice, to-validation-choice-list, to-validation-error-list, to-validator-selector, to-value, to-value-type, tsv, url, url-to-hyperlink, url-to-image, value\",\n" +
                        "  \"currency\": \"AUD\",\n" +
                        "  \"dateFormatter\": \"date \\\"Date\\\" yyyy/mm/dd\",\n" +
                        "  \"dateOffset\": \"-25569\",\n" +
                        "  \"dateParser\": \"date yyyy/mm/dd\",\n" +
                        "  \"dateTimeFormatter\": \"date-time \\\"DateTime\\\" yyyy/mm/dd hh:mm\",\n" +
                        "  \"dateTimeParser\": \"date-time yyyy/mm/dd hh:mm\",\n" +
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
                        "  },\n" +
                        "  \"decimalNumberDigitCount\": 9,\n" +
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
                        "  },\n" +
                        "  \"defaultFormHandler\": \"basic\",\n" +
                        "  \"defaultYear\": 2000,\n" +
                        "  \"errorFormatter\": \"badge-error text @\",\n" +
                        "  \"exporters\": \"collection, empty, json\",\n" +
                        "  \"expressionNumberKind\": \"BIG_DECIMAL\",\n" +
                        "  \"formatters\": \"accounting, automatic, badge-error, collection, currency, date, date-time, default-text, expression, full-date, full-date-time, full-time, general, hyperlinking, long-date, long-date-time, long-time, medium-date, medium-date-time, medium-time, number, percent, scientific, short-date, short-date-time, short-time, text, time\",\n" +
                        "  \"formattingConverter\": \"collection(null-to-number, simple, boolean, number, date-time, environment, locale, value, color, expression, currency, logging, plugins, properties, spreadsheet-metadata, storage, style, text-node, template, net, binary, text, json, optional-to, collection-to, error-throwing)\",\n" +
                        "  \"formattingCurrencyExchangeRater\": \"storage-properties(\\\"/samples/CurrencyExchangeRates.properties\\\")\",\n" +
                        "  \"formattingFunctions\": \"@\",\n" +
                        "  \"formHandlers\": \"\",\n" +
                        "  \"formulaConverter\": \"collection(null-to-number, simple, boolean, number, date-time, environment, locale, value, color, expression, currency, logging, plugins, properties, spreadsheet-metadata, storage, style, text-node, template, net, binary, text, json, optional-to, collection-to, error-throwing)\",\n" +
                        "  \"formulaCurrencyExchangeRater\": \"storage-properties(\\\"/samples/CurrencyExchangeRates.properties\\\")\",\n" +
                        "  \"formulaFunctions\": \"@ExpressionFunction1\",\n" +
                        "  \"functions\": \"@ExpressionFunction1, ExpressionFunction2\",\n" +
                        "  \"importers\": \"collection, empty, json\",\n" +
                        "  \"locale\": \"en-AU\",\n" +
                        "  \"numberFormatter\": \"number \\\"Number\\\" 000.000\",\n" +
                        "  \"numberParser\": \"number 000.000\",\n" +
                        "  \"parsers\": \"date, date-time, full-date, full-date-time, full-time, general, long-date, long-date-time, long-time, medium-date, medium-date-time, medium-time, number, short-date, short-date-time, short-time, time, whole-number\",\n" +
                        "  \"plugins\": \"\",\n" +
                        "  \"precision\": 7,\n" +
                        "  \"queryConverter\": \"collection(null-to-number, simple, boolean, number, date-time, environment, locale, value, color, expression, properties, spreadsheet-metadata, style, text-node, template, net, binary, text, optional-to, collection-to, error-throwing)\",\n" +
                        "  \"queryFunctions\": \"@\",\n" +
                        "  \"roundingMode\": \"HALF_UP\",\n" +
                        "  \"scriptingConverter\": \"collection(null-to-number, simple, boolean, number, date-time, environment, locale, value, color, expression, currency, logging, plugins, properties, spreadsheet-metadata, storage, style, text-node, template, net, binary, text, json, optional-to, collection-to, error-throwing)\",\n" +
                        "  \"scriptingCurrencyExchangeRater\": \"storage-properties(\\\"/samples/CurrencyExchangeRates.properties\\\")\",\n" +
                        "  \"scriptingFunctions\": \"@\",\n" +
                        "  \"showFormulaEditor\": true,\n" +
                        "  \"showFormulas\": false,\n" +
                        "  \"showGridLines\": true,\n" +
                        "  \"showHeadings\": true,\n" +
                        "  \"sortComparators\": \"background-color, border-bottom-color, border-color, border-left-color, border-right-color, border-top-color, color, currency, custom-list, custom-list-case-insensitive, date, datetime, day-of-month, day-of-year, formatter, hour-of-ampm, hour-of-day, locale, minute-of-hour, month-of-year, nano-of-second, number, outline-color, parser, seconds-of-minute, text, text-case-insensitive, time, validator, value-type, year\",\n" +
                        "  \"sortConverter\": \"collection(null-to-number, simple, boolean, number, date-time, locale, value, text, optional-to, collection-to)\",\n" +
                        "  \"style\": \"height: 50px; width: 100px\",\n" +
                        "  \"textFormatter\": \"text \\\"Text\\\" @\",\n" +
                        "  \"timeFormatter\": \"time \\\"Time\\\" hh:mm\",\n" +
                        "  \"timeParser\": \"time hh:mm\",\n" +
                        "  \"twoDigitYear\": 50,\n" +
                        "  \"validationConverter\": \"collection(null-to-number, simple, boolean, number, date-time, environment, value, expression, form-and-validation, locale, logging, plugins, properties, template, text, json, optional-to, collection-to, error-throwing)\",\n" +
                        "  \"validationCurrencyExchangeRater\": \"storage-properties(\\\"/samples/CurrencyExchangeRates.properties\\\")\",\n" +
                        "  \"validationFunctions\": \"@\",\n" +
                        "  \"validationValidators\": \"absolute-url, checkbox, choice-list, collection, email-address, expression, non-null, text-length, text-mask\",\n" +
                        "  \"validators\": \"absolute-url, checkbox, choice-list, collection, email-address, expression, non-null, text-length, text-mask\",\n" +
                        "  \"valueSeparator\": \",\"\n" +
                        "}",
                    SpreadsheetMetadata.class.getSimpleName()
                )
            )
        );

        // GET cell with function missing from "formula-functions" should have no error
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/cell/A1/force-recompute",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=ExpressionFunction1()\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"named-function-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"function-name-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"ExpressionFunction1\",\n" +
                    "                        \"text\": \"ExpressionFunction1\"\n" +
                    "                      }\n" +
                    "                    },\n" +
                    "                    {\n" +
                    "                      \"type\": \"function-parameters-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": [\n" +
                    "                          {\n" +
                    "                            \"type\": \"parenthesis-open-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"(\",\n" +
                    "                              \"text\": \"(\"\n" +
                    "                            }\n" +
                    "                          },\n" +
                    "                          {\n" +
                    "                            \"type\": \"parenthesis-close-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \")\",\n" +
                    "                              \"text\": \")\"\n" +
                    "                            }\n" +
                    "                          }\n" +
                    "                        ],\n" +
                    "                        \"text\": \"()\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"ExpressionFunction1()\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=ExpressionFunction1()\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"call-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"callable\": {\n" +
                    "              \"type\": \"named-function-expression\",\n" +
                    "              \"value\": \"ExpressionFunction1\"\n" +
                    "            }\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"123\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 123.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );
    }

    @Test
    public void testCellLoadGetInvalidWindowQueryParameterBadRequest() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // load the cells that fill the viewport
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/cell/A1/force-recompute?window=!INVALID",
            NO_HEADERS_TRANSACTION_ID,
            "",
            HttpStatusCode.BAD_REQUEST.setMessage("Invalid window=\"!INVALID\""),
            IllegalArgumentException.class.getSimpleName()
        );
    }

    // save cell, save metadata, save cell..............................................................................

    @Test
    public void testCellPostSaveUpdateMetadataLoadCell() {
        final TestHttpServer server = this.startServer();

        final SpreadsheetMetadata initial = this.createMetadata()
            .set(SpreadsheetMetadataPropertyName.SPREADSHEET_ID, SPREADSHEET_ID);

        // create a new spreadsheet.
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.CREATED.status(),
                initial
            )
        );

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/A1",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY
                    .setCells(
                        Sets.of(
                            SpreadsheetSelection.A1
                                .setFormula(
                                    formula("1.25")
                                )
                        )
                    )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"1.25\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"1\",\n" +
                    "                  \"text\": \"1\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"decimal-separator-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \".\",\n" +
                    "                  \"text\": \".\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"25\",\n" +
                    "                  \"text\": \"25\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"1.25\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"1.25\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"1.25\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 001.250\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );

        // update metadata with a different decimal separator.
        final SpreadsheetMetadata updated = initial.set(
            SpreadsheetMetadataPropertyName.DECIMAL_NUMBER_SYMBOLS,
            DECIMAL_NUMBER_SYMBOLS.setGroupSeparator('*')
                .setDecimalSeparator(',')
                .setGroupSeparator('\u00a0')
        );

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/" + initial.id().get(),
            NO_HEADERS_TRANSACTION_ID,
            updated.jsonNodeMarshallContext().marshall(updated).toString(),
            this.response(
                HttpStatusCode.OK.status(),
                updated
            )
        );

        this.checkEquals(1, this.metadataStore.count());

        // reload the saved cell
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/cell/A1/force-recompute",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"1.25\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"1\",\n" +
                    "                  \"text\": \"1\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"decimal-separator-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \".\",\n" +
                    "                  \"text\": \".\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"25\",\n" +
                    "                  \"text\": \"25\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"1.25\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"1.25\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"1.25\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 001,250\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );
    }

    @Test
    public void testCellClearPost() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/B2",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        SpreadsheetSelection.parseCell("B2")
                            .setFormula(
                                formula("'Hello")
                            )
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"B2\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"'Hello\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"'\",\n" +
                    "                  \"text\": \"'\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"Hello\",\n" +
                    "                  \"text\": \"Hello\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"'Hello\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": \"Hello\"\n" +
                    "        },\n" +
                    "        \"value\": \"Hello\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text Hello\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 2,\n" +
                    "  \"rowCount\": 2\n" +
                    "}",
                DELTA
            )
        );

        // clear A1:B2
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/B2/clear",
            NO_HEADERS_TRANSACTION_ID,
            toJson(SpreadsheetDelta.EMPTY),
            this.response(
                HttpStatusCode.BAD_REQUEST.setMessage("Unknown link relation \"clear\"")
            )
        );
    }

    @Test
    public void testCellClearPostRange() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/B2",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        SpreadsheetSelection.parseCell("B2")
                            .setFormula(
                                formula("'Hello")
                            )
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"B2\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"'Hello\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"'\",\n" +
                    "                  \"text\": \"'\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"Hello\",\n" +
                    "                  \"text\": \"Hello\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"'Hello\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": \"Hello\"\n" +
                    "        },\n" +
                    "        \"value\": \"Hello\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text Hello\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 2,\n" +
                    "  \"rowCount\": 2\n" +
                    "}",
                DELTA
            )
        );

        // clear A1:B2
        server.handleAndCheck(HttpMethod.POST,
            "/api/spreadsheet/1/cell/A1:C3/clear",
            NO_HEADERS_TRANSACTION_ID,
            toJson(SpreadsheetDelta.EMPTY),
            this.response(
                HttpStatusCode.BAD_REQUEST.setMessage("Unknown link relation \"clear\"")
            )
        );
    }

    // fillCell........................................................................................................

    @Test
    public void testCellFillPost() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/B2",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        SpreadsheetSelection.parseCell("B2")
                            .setFormula(
                                formula("'Hello")
                            )
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"B2\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"'Hello\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"'\",\n" +
                    "                  \"text\": \"'\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"Hello\",\n" +
                    "                  \"text\": \"Hello\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"'Hello\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": \"Hello\"\n" +
                    "        },\n" +
                    "        \"value\": \"Hello\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text Hello\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 2,\n" +
                    "  \"rowCount\": 2\n" +
                    "}",
                DELTA
            )
        );

        // fill A1:B2
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/A1:B2/fill",
            NO_HEADERS_TRANSACTION_ID,
            toJson(SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        SpreadsheetSelection.A1
                            .setFormula(
                                formula("=1")
                            )
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=1\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"1\",\n" +
                    "                        \"text\": \"1\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"1\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=1\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"1\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"1\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 001.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"deletedCells\": \"B2\",\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100,\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50,\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );
    }

    @Test
    public void testCellFillPostRepeatsFromRange() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // fill A1:B2 from A1
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/A1:B2/fill?from=A1",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        SpreadsheetSelection.A1
                            .setFormula(
                                formula("=1")
                            )
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=1\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"1\",\n" +
                    "                        \"text\": \"1\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"1\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=1\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"1\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"1\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 001.000\"\n" +
                    "      }\n" +
                    "    },\n" +
                    "    \"B1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=1\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"1\",\n" +
                    "                        \"text\": \"1\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"1\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=1\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"1\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"1\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 001.000\"\n" +
                    "      }\n" +
                    "    },\n" +
                    "    \"A2\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=1\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"1\",\n" +
                    "                        \"text\": \"1\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"1\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=1\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"1\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"1\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 001.000\"\n" +
                    "      }\n" +
                    "    },\n" +
                    "    \"B2\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=1\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"1\",\n" +
                    "                        \"text\": \"1\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"1\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=1\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"1\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"1\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 001.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100,\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50,\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 2,\n" +
                    "  \"rowCount\": 2\n" +
                    "}",
                DELTA
            )
        );
    }

    @Test
    public void testCellFillPostThatClears() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/B2",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        SpreadsheetSelection.parseCell("B2")
                            .setFormula(
                                formula("'Hello")
                            )
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"B2\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"'Hello\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"'\",\n" +
                    "                  \"text\": \"'\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"Hello\",\n" +
                    "                  \"text\": \"Hello\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"'Hello\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": \"Hello\"\n" +
                    "        },\n" +
                    "        \"value\": \"Hello\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text Hello\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 2,\n" +
                    "  \"rowCount\": 2\n" +
                    "}",
                DELTA
            )
        );

        // fill A1:B2
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/A1:B2/fill",
            NO_HEADERS_TRANSACTION_ID,
            toJson(SpreadsheetDelta.EMPTY),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"deletedCells\": \"B2\",\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 0,\n" +
                    "  \"rowCount\": 0\n" +
                    "}",
                DELTA
            )
        );
    }

    @Test
    public void testCellFillPostWithSelectionQueryParameter() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/B2?home=A1&width=900&height=700&selectionType=cell&selection=C3&window=",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        SpreadsheetSelection.parseCell("B2")
                            .setFormula(
                                formula("'Hello")
                            )
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"B2\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"'Hello\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"'\",\n" +
                    "                  \"text\": \"'\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"Hello\",\n" +
                    "                  \"text\": \"Hello\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"'Hello\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": \"Hello\"\n" +
                    "        },\n" +
                    "        \"value\": \"Hello\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text Hello\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 2,\n" +
                    "  \"rowCount\": 2\n" +
                    "}",
                DELTA
            )
        );

        // fill A1:B2
        server.handleAndCheck(HttpMethod.POST,
            "/api/spreadsheet/1/cell/A1:B2/fill",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        SpreadsheetSelection.A1
                            .setFormula(
                                formula("=1")
                            )
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=1\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"1\",\n" +
                    "                        \"text\": \"1\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"1\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=1\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"1\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"1\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 001.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"deletedCells\": \"B2\",\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100,\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50,\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );
    }

    @Test
    public void testCellLabelsWithReferenceGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save label
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/label",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setLabels(
                    Sets.of(
                        SpreadsheetSelection.labelName("Label123")
                            .setLabelMappingReference(SpreadsheetSelection.A1)
                    )
                )
            ),
            this.response(
                HttpStatusCode.CREATED.status(),
                "{\n" +
                    "  \"labels\": [\n" +
                    "    {\n" +
                    "      \"label\": \"Label123\",\n" +
                    "      \"reference\": \"A1\"\n" +
                    "    }\n" +
                    "  ],\n" +
                    "  \"columnCount\": 0,\n" +
                    "  \"rowCount\": 0\n" +
                    "}",
                DELTA
            )
        );

        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/cell/A1/labels",
            NO_HEADERS_TRANSACTION_ID,
            "",
            HttpStatusCode.OK.status(),
            "{\n" +
                "  \"labels\": [\n" +
                "    {\n" +
                "      \"label\": \"Label123\",\n" +
                "      \"reference\": \"A1\"\n" +
                "    }\n" +
                "  ]\n" +
                "}"
        );
    }

    @Test
    public void testCellsWithReferencesGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/A1:A2",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        SpreadsheetSelection.A1
                            .setFormula(
                                formula("=A2")
                            ),
                        SpreadsheetSelection.parseCell("A2")
                            .setFormula(
                                formula("'Zebra'")
                            )
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=A2\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"cell-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"column-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"A\",\n" +
                    "                        \"text\": \"A\"\n" +
                    "                      }\n" +
                    "                    },\n" +
                    "                    {\n" +
                    "                      \"type\": \"row-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"2\",\n" +
                    "                        \"text\": \"2\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"A2\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=A2\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"reference-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"spreadsheet-cell-reference\",\n" +
                    "            \"value\": \"A2\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": \"Zebra'\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text Zebra'\"\n" +
                    "      }\n" +
                    "    },\n" +
                    "    \"A2\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"'Zebra'\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"'\",\n" +
                    "                  \"text\": \"'\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"Zebra'\",\n" +
                    "                  \"text\": \"Zebra'\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"'Zebra'\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": \"Zebra'\"\n" +
                    "        },\n" +
                    "        \"value\": \"Zebra'\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text Zebra'\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"references\": {\n" +
                    "    \"A2\": [\n" +
                    "      {\n" +
                    "        \"type\": \"spreadsheet-cell-reference\",\n" +
                    "        \"value\": \"A1\"\n" +
                    "      }\n" +
                    "    ]\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50,\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 2\n" +
                    "}",
                DELTA
            )
        );

        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/cell/A2/references",
            NO_HEADERS_TRANSACTION_ID,
            "",
            HttpStatusCode.OK.status(),
            "{\n" +
                "  \"cells\": {\n" +
                "    \"A1\": {\n" +
                "      \"formula\": {\n" +
                "        \"text\": \"=A2\",\n" +
                "        \"token\": {\n" +
                "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                "          \"value\": {\n" +
                "            \"value\": [\n" +
                "              {\n" +
                "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": \"=\",\n" +
                "                  \"text\": \"=\"\n" +
                "                }\n" +
                "              },\n" +
                "              {\n" +
                "                \"type\": \"cell-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": [\n" +
                "                    {\n" +
                "                      \"type\": \"column-spreadsheet-formula-parser-token\",\n" +
                "                      \"value\": {\n" +
                "                        \"value\": \"A\",\n" +
                "                        \"text\": \"A\"\n" +
                "                      }\n" +
                "                    },\n" +
                "                    {\n" +
                "                      \"type\": \"row-spreadsheet-formula-parser-token\",\n" +
                "                      \"value\": {\n" +
                "                        \"value\": \"2\",\n" +
                "                        \"text\": \"2\"\n" +
                "                      }\n" +
                "                    }\n" +
                "                  ],\n" +
                "                  \"text\": \"A2\"\n" +
                "                }\n" +
                "              }\n" +
                "            ],\n" +
                "            \"text\": \"=A2\"\n" +
                "          }\n" +
                "        },\n" +
                "        \"expression\": {\n" +
                "          \"type\": \"reference-expression\",\n" +
                "          \"value\": {\n" +
                "            \"type\": \"spreadsheet-cell-reference\",\n" +
                "            \"value\": \"A2\"\n" +
                "          }\n" +
                "        },\n" +
                "        \"value\": \"Zebra'\"\n" +
                "      },\n" +
                "      \"output\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"value\": \"Text Zebra'\"\n" +
                "      }\n" +
                "    }\n" +
                "  }\n" +
                "}"
        );
    }

    @Test
    public void testCellsQueryWithNonBooleanQueryGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/B2?home=A1&width=900&height=700&selectionType=cell&selection=C3&window=",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        SpreadsheetSelection.parseCell("B2")
                            .setFormula(
                                formula("'Hello")
                            )
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"B2\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"'Hello\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"'\",\n" +
                    "                  \"text\": \"'\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"Hello\",\n" +
                    "                  \"text\": \"Hello\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"'Hello\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": \"Hello\"\n" +
                    "        },\n" +
                    "        \"value\": \"Hello\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text Hello\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 2,\n" +
                    "  \"rowCount\": 2\n" +
                    "}",
                DELTA
            )
        );

        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/cell/B2/query?query=1",
            NO_HEADERS_TRANSACTION_ID,
            "",
            HttpStatusCode.OK.status(),
            "{\n" +
                "  \"cells\": {\n" +
                "    \"B2\": {\n" +
                "      \"formula\": {\n" +
                "        \"text\": \"'Hello\",\n" +
                "        \"token\": {\n" +
                "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                "          \"value\": {\n" +
                "            \"value\": [\n" +
                "              {\n" +
                "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": \"'\",\n" +
                "                  \"text\": \"'\"\n" +
                "                }\n" +
                "              },\n" +
                "              {\n" +
                "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": \"Hello\",\n" +
                "                  \"text\": \"Hello\"\n" +
                "                }\n" +
                "              }\n" +
                "            ],\n" +
                "            \"text\": \"'Hello\"\n" +
                "          }\n" +
                "        },\n" +
                "        \"expression\": {\n" +
                "          \"type\": \"value-expression\",\n" +
                "          \"value\": \"Hello\"\n" +
                "        },\n" +
                "        \"value\": \"Hello\"\n" +
                "      },\n" +
                "      \"output\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"value\": \"Text Hello\"\n" +
                "      }\n" +
                "    }\n" +
                "  },\n" +
                "  \"columnWidths\": {\n" +
                "    \"B\": 100\n" +
                "  },\n" +
                "  \"rowHeights\": {\n" +
                "    \"2\": 50\n" +
                "  },\n" +
                "  \"columnCount\": 2,\n" +
                "  \"rowCount\": 2\n" +
                "}"
        );
    }

    // https://github.com/mP1/walkingkooka-spreadsheet-server/issues/1370
    // find Response missing references
    @Test
    public void testCellsQueryNonBooleanQueryWithLabelsAndReferencesGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/B2?home=A1&width=900&height=700&selectionType=cell&selection=C3&window=",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        SpreadsheetSelection.parseCell("B2")
                            .setFormula(
                                formula("=1")
                            )
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"B2\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=1\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"1\",\n" +
                    "                        \"text\": \"1\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"1\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=1\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"1\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"1\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 001.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 2,\n" +
                    "  \"rowCount\": 2\n" +
                    "}",
                DELTA
            )
        );

        // save cell C3
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/C3?home=A1&width=900&height=700&selectionType=cell&selection=C3&window=",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        SpreadsheetSelection.parseCell("C3")
                            .setFormula(
                                formula("=B2+1000")
                            )
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"C3\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=B2+1000\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"addition-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"cell-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": [\n" +
                    "                          {\n" +
                    "                            \"type\": \"column-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"B\",\n" +
                    "                              \"text\": \"B\"\n" +
                    "                            }\n" +
                    "                          },\n" +
                    "                          {\n" +
                    "                            \"type\": \"row-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"2\",\n" +
                    "                              \"text\": \"2\"\n" +
                    "                            }\n" +
                    "                          }\n" +
                    "                        ],\n" +
                    "                        \"text\": \"B2\"\n" +
                    "                      }\n" +
                    "                    },\n" +
                    "                    {\n" +
                    "                      \"type\": \"plus-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"+\",\n" +
                    "                        \"text\": \"+\"\n" +
                    "                      }\n" +
                    "                    },\n" +
                    "                    {\n" +
                    "                      \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": [\n" +
                    "                          {\n" +
                    "                            \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                            \"value\": {\n" +
                    "                              \"value\": \"1000\",\n" +
                    "                              \"text\": \"1000\"\n" +
                    "                            }\n" +
                    "                          }\n" +
                    "                        ],\n" +
                    "                        \"text\": \"1000\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"B2+1000\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=B2+1000\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"add-expression\",\n" +
                    "          \"value\": [\n" +
                    "            {\n" +
                    "              \"type\": \"reference-expression\",\n" +
                    "              \"value\": {\n" +
                    "                \"type\": \"spreadsheet-cell-reference\",\n" +
                    "                \"value\": \"B2\"\n" +
                    "              }\n" +
                    "            },\n" +
                    "            {\n" +
                    "              \"type\": \"value-expression\",\n" +
                    "              \"value\": {\n" +
                    "                \"type\": \"expression-number\",\n" +
                    "                \"value\": \"1000\"\n" +
                    "              }\n" +
                    "            }\n" +
                    "          ]\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"1001\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 1001.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"C\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"3\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 3,\n" +
                    "  \"rowCount\": 3\n" +
                    "}",
                DELTA
            )
        );

        // https://github.com/mP1/walkingkooka-spreadsheet-server/issues/1371
        // refereneces should be present but are missing
        //
        // save label
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/label",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setLabels(
                    Sets.of(
                        SpreadsheetSelection.labelName("Label123")
                            .setLabelMappingReference(SpreadsheetSelection.parseCell("B2"))
                    )
                )
            ),
            this.response(
                HttpStatusCode.CREATED.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"B2\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=1\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"1\",\n" +
                    "                        \"text\": \"1\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"1\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=1\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"1\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"1\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 001.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"labels\": [\n" +
                    "    {\n" +
                    "      \"label\": \"Label123\",\n" +
                    "      \"reference\": \"B2\"\n" +
                    "    }\n" +
                    "  ],\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 3,\n" +
                    "  \"rowCount\": 3\n" +
                    "}",
                DELTA
            )
        );

        // https://github.com/mP1/walkingkooka-spreadsheet-server/issues/1370
        // Response missing references.
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/cell/B2/query?query=1",
            NO_HEADERS_TRANSACTION_ID,
            "",
            HttpStatusCode.OK.status(),
            "{\n" +
                "  \"cells\": {\n" +
                "    \"B2\": {\n" +
                "      \"formula\": {\n" +
                "        \"text\": \"=1\",\n" +
                "        \"token\": {\n" +
                "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                "          \"value\": {\n" +
                "            \"value\": [\n" +
                "              {\n" +
                "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": \"=\",\n" +
                "                  \"text\": \"=\"\n" +
                "                }\n" +
                "              },\n" +
                "              {\n" +
                "                \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                "                \"value\": {\n" +
                "                  \"value\": [\n" +
                "                    {\n" +
                "                      \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                "                      \"value\": {\n" +
                "                        \"value\": \"1\",\n" +
                "                        \"text\": \"1\"\n" +
                "                      }\n" +
                "                    }\n" +
                "                  ],\n" +
                "                  \"text\": \"1\"\n" +
                "                }\n" +
                "              }\n" +
                "            ],\n" +
                "            \"text\": \"=1\"\n" +
                "          }\n" +
                "        },\n" +
                "        \"expression\": {\n" +
                "          \"type\": \"value-expression\",\n" +
                "          \"value\": {\n" +
                "            \"type\": \"expression-number\",\n" +
                "            \"value\": \"1\"\n" +
                "          }\n" +
                "        },\n" +
                "        \"value\": {\n" +
                "          \"type\": \"expression-number\",\n" +
                "          \"value\": \"1\"\n" +
                "        }\n" +
                "      },\n" +
                "      \"output\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"value\": \"Number 001.000\"\n" +
                "      }\n" +
                "    }\n" +
                "  },\n" +
                "  \"labels\": [\n" +
                "    {\n" +
                "      \"label\": \"Label123\",\n" +
                "      \"reference\": \"B2\"\n" +
                "    }\n" +
                "  ],\n" +
                "  \"references\": {\n" +
                "    \"B2\": [\n" +
                "      {\n" +
                "        \"type\": \"spreadsheet-cell-reference\",\n" +
                "        \"value\": \"C3\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"type\": \"spreadsheet-label-name\",\n" +
                "        \"value\": \"Label123\"\n" +
                "      }\n" +
                "    ]\n" +
                "  },\n" +
                "  \"columnWidths\": {\n" +
                "    \"B\": 100\n" +
                "  },\n" +
                "  \"rowHeights\": {\n" +
                "    \"2\": 50\n" +
                "  },\n" +
                "  \"columnCount\": 3,\n" +
                "  \"rowCount\": 3\n" +
                "}"
        );
    }

    // column...........................................................................................................

    @Test
    public void testColumnClearPost() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/B2",
            NO_HEADERS_TRANSACTION_ID,
            toJson(SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        SpreadsheetSelection.parseCell("B2")
                            .setFormula(
                                formula("'Hello")
                            )
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"B2\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"'Hello\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"'\",\n" +
                    "                  \"text\": \"'\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"Hello\",\n" +
                    "                  \"text\": \"Hello\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"'Hello\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": \"Hello\"\n" +
                    "        },\n" +
                    "        \"value\": \"Hello\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text Hello\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 2,\n" +
                    "  \"rowCount\": 2\n" +
                    "}",
                DELTA
            )
        );

        // clear B
        server.handleAndCheck(HttpMethod.POST,
            "/api/spreadsheet/1/column/B/clear",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"deletedCells\": \"B2\",\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 0,\n" +
                    "  \"rowCount\": 0\n" +
                    "}",
                DELTA
            )
        );

        // GET deleted cell should return nothing.
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/cell/B2",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"deletedCells\": \"B2\",\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 0,\n" +
                    "  \"rowCount\": 0\n" +
                    "}",
                DELTA
            )
        );
    }

    @Test
    public void testColumnClearPostWithRange() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/B2",
            NO_HEADERS_TRANSACTION_ID,
            toJson(SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        SpreadsheetSelection.parseCell("B2")
                            .setFormula(
                                formula("'Hello")
                            )
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"B2\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"'Hello\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"'\",\n" +
                    "                  \"text\": \"'\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"Hello\",\n" +
                    "                  \"text\": \"Hello\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"'Hello\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": \"Hello\"\n" +
                    "        },\n" +
                    "        \"value\": \"Hello\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text Hello\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 2,\n" +
                    "  \"rowCount\": 2\n" +
                    "}",
                DELTA
            )
        );

        // clear A:C
        server.handleAndCheck(HttpMethod.POST,
            "/api/spreadsheet/1/column/A:C/clear",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"deletedCells\": \"B2\",\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 0,\n" +
                    "  \"rowCount\": 0\n" +
                    "}",
                DELTA
            )
        );

        // GET deleted cell should return nothing.
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/cell/B2",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"deletedCells\": \"B2\",\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 0,\n" +
                    "  \"rowCount\": 0\n" +
                    "}",
                DELTA
            )
        );
    }

    @Test
    public void testColumnInsertAfterPost() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save a cell at C3
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/C3",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY
                    .setCells(
                        Sets.of(
                            SpreadsheetSelection.parseCell("C3")
                                .setFormula(
                                    formula("=123")
                                )
                        )
                    )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"C3\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=123\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"123\",\n" +
                    "                        \"text\": \"123\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"123\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=123\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"123\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"123\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 123.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"C\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"3\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 3,\n" +
                    "  \"rowCount\": 3\n" +
                    "}",
                DELTA
            )
        );

        // save a cell at D4
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/D4",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY
                    .setCells(
                        Sets.of(
                            SpreadsheetSelection.parseCell("D4")
                                .setFormula(formula("=456")
                                )
                        )
                    )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"D4\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=456\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"456\",\n" +
                    "                        \"text\": \"456\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"456\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=456\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"456\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"456\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 456.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"D\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"4\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 4,\n" +
                    "  \"rowCount\": 4\n" +
                    "}",
                DELTA
            )
        );

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/column/C/insert-after?count=1",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"E4\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=456\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"456\",\n" +
                    "                        \"text\": \"456\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"456\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=456\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"456\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"456\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 456.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"deletedCells\": \"D4\",\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"D\": 100,\n" +
                    "    \"E\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"4\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 5,\n" +
                    "  \"rowCount\": 4\n" +
                    "}",
                SpreadsheetDelta.class.getSimpleName()
            )
        );
    }

    @Test
    public void testColumnInsertBeforePost() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save a cell at C3
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/C3",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY
                    .setCells(
                        Sets.of(
                            SpreadsheetSelection.parseCell("C3")
                                .setFormula(
                                    formula("=123")
                                )
                        )
                    )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"C3\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=123\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"123\",\n" +
                    "                        \"text\": \"123\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"123\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=123\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"123\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"123\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 123.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"C\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"3\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 3,\n" +
                    "  \"rowCount\": 3\n" +
                    "}",
                DELTA
            )
        );

        // save a cell at D4
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/D4",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY
                    .setCells(
                        Sets.of(
                            SpreadsheetSelection.parseCell("D4")
                                .setFormula(
                                    formula("=456")
                                )
                        )
                    )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"D4\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=456\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"456\",\n" +
                    "                        \"text\": \"456\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"456\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=456\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"456\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"456\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 456.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"D\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"4\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 4,\n" +
                    "  \"rowCount\": 4\n" +
                    "}",
                DELTA
            )
        );

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/column/D/insert-before?count=1",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"E4\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=456\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"456\",\n" +
                    "                        \"text\": \"456\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"456\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=456\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"456\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"456\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 456.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"deletedCells\": \"D4\",\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"D\": 100,\n" +
                    "    \"E\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"4\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 5,\n" +
                    "  \"rowCount\": 4\n" +
                    "}",
                SpreadsheetDelta.class.getSimpleName()
            )
        );
    }

    @Test
    public void testColumnDeleteShiftsCell() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/C3",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY
                    .setCells(
                        Sets.of(
                            SpreadsheetSelection.parseCell("C3")
                                .setFormula(
                                    formula("1.25")
                                )
                        )
                    )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"C3\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"1.25\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"1\",\n" +
                    "                  \"text\": \"1\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"decimal-separator-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \".\",\n" +
                    "                  \"text\": \".\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"25\",\n" +
                    "                  \"text\": \"25\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"1.25\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"1.25\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"1.25\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 001.250\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"C\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"3\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 3,\n" +
                    "  \"rowCount\": 3\n" +
                    "}",
                DELTA
            )
        );

        server.handleAndCheck(
            HttpMethod.DELETE,
            "/api/spreadsheet/1/column/B",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"B3\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"1.25\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"1\",\n" +
                    "                  \"text\": \"1\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"decimal-separator-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \".\",\n" +
                    "                  \"text\": \".\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"25\",\n" +
                    "                  \"text\": \"25\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"1.25\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"1.25\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"1.25\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 001.250\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"deletedCells\": \"C3\",\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"B\": 100,\n" +
                    "    \"C\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"3\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 2,\n" +
                    "  \"rowCount\": 3\n" +
                    "}",
                SpreadsheetDelta.class.getSimpleName()
            )
        );
    }

    @Test
    public void testColumnPatch() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.PATCH,
            "/api/spreadsheet/1/column/A",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY
                    .setColumns(
                        Sets.of(
                            SpreadsheetSelection.parseColumn("A")
                                .column()
                                .setHidden(true)
                        )
                    )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"columns\": {\n" +
                    "    \"A\": {\n" +
                    "      \"hidden\": true\n" +
                    "    }\n" +
                    "  }\n" +
                    "}",
                DELTA
            )
        );
    }

    @Test
    public void testColumnPatchWithWindow() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.PATCH,
            "/api/spreadsheet/1/column/A",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY
                    .setColumns(
                        Sets.of(
                            SpreadsheetSelection.parseColumn("A")
                                .column()
                                .setHidden(true)
                        )
                    ).setWindow(
                        SpreadsheetViewportWindows.parse("A1:B2")
                    )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"columns\": {\n" +
                    "    \"A\": {\n" +
                    "      \"hidden\": true\n" +
                    "    }\n" +
                    "  }\n" +
                    "}",
                DELTA
            )
        );
    }

    @Test
    public void testColumnPatchAfterCellSavePost() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell A1
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/A1",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        SpreadsheetSelection.A1
                            .setFormula(
                                formula("'Hello A1")
                            )
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"'Hello A1\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"'\",\n" +
                    "                  \"text\": \"'\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"Hello A1\",\n" +
                    "                  \"text\": \"Hello A1\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"'Hello A1\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": \"Hello A1\"\n" +
                    "        },\n" +
                    "        \"value\": \"Hello A1\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text Hello A1\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );

        server.handleAndCheck(
            HttpMethod.PATCH,
            "/api/spreadsheet/1/column/A?window=A1:B2",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setColumns(
                    Sets.of(
                        SpreadsheetSelection.parseColumn("A")
                            .column()
                            .setHidden(true)
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"columns\": {\n" +
                    "    \"A\": {\n" +
                    "      \"hidden\": true\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"window\": \"A1:B2\"\n" +
                    "}",
                DELTA
            )
        );

        server.handleAndCheck(
            HttpMethod.PATCH,
            "/api/spreadsheet/1/column/A?window=A1",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setColumns(
                    Sets.of(
                        SpreadsheetSelection.parseColumn("A")
                            .column()
                            .setHidden(false)
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"columns\": {\n" +
                    "    \"A\": {\n" +
                    "      \"hidden\": false\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"window\": \"A1\"\n" +
                    "}",
                DELTA
            )
        );
    }

    // comparators......................................................................................................

    @Test
    public void testComparatorsGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/comparator",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "[\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/background-color background-color\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/border-bottom-color border-bottom-color\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/border-color border-color\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/border-left-color border-left-color\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/border-right-color border-right-color\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/border-top-color border-top-color\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/color color\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/currency currency\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/custom-list custom-list\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/custom-list-case-insensitive custom-list-case-insensitive\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/date date\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/date-time date-time\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/day-of-month day-of-month\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/day-of-week day-of-week\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/error error\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/formatter formatter\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/hour-of-am-pm hour-of-am-pm\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/hour-of-day hour-of-day\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/locale locale\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/minute-of-hour minute-of-hour\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/month-of-year month-of-year\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/nano-of-second nano-of-second\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/number number\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/outline-color outline-color\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/parser parser\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/seconds-of-minute seconds-of-minute\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/text text\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/text-case-insensitive text-case-insensitive\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/text-decoration-color text-decoration-color\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/text-with-numbers text-with-numbers\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/text-with-numbers-case-insensitive text-with-numbers-case-insensitive\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/time time\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/validator validator\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/value-type value-type\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/year year\"\n" +
                    "]",
                SpreadsheetComparatorInfoSet.class.getSimpleName()
            )
        );
    }

    @Test
    public void testComparatorsWithNameGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/comparator/day-of-month",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "\"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/day-of-month day-of-month\"",
                SpreadsheetComparatorInfo.class.getSimpleName()
            )
        );
    }

    @Test
    public void testComparatorsWithNameUnknownGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/comparator/unknown",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.NO_CONTENT.status(),
                SpreadsheetComparatorInfo.class.getSimpleName()
            )
        );
    }

    // converters.......................................................................................................

    @Test
    public void testConvertersGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/converter",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "[\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/binary binary\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/binary-to-text binary-to-text\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/boolean boolean\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/boolean-to-text boolean-to-text\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/collection collection\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/collection-to collection-to\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/collection-to-list collection-to-list\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/color color\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/color-to-number color-to-number\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/csv csv\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/currency currency\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/currency-code-to-currency currency-code-to-currency\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/currency-value-to currency-value-to\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/currency-value-to-number currency-value-to-number\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/date-time date-time\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/date-time-symbols date-time-symbols\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/decimal-number-symbols decimal-number-symbols\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/environment environment\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/environment-to-binary environment-to-binary\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/environment-to-text environment-to-text\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/error-throwing error-throwing\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/error-to-error error-to-error\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/error-to-number error-to-number\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/expression expression\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/form-and-validation form-and-validation\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/format-pattern-to-string format-pattern-to-string\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/json json\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/json-node-to json-node-to\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/locale locale\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/locale-to-text locale-to-text\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/logging logging\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/net net\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/never never\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/null-to-number null-to-number\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/number number\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/number-to-color number-to-color\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/number-to-currency-value number-to-currency-value\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/number-to-number number-to-number\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/number-to-text number-to-text\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/object-to-text object-to-text\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/optional-to optional-to\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/pipe-string-list pipe-string-list\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/plugins plugins\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/properties properties\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/properties-to-date-time-symbols properties-to-date-time-symbols\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/properties-to-decimal-number-symbols properties-to-decimal-number-symbols\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/properties-to-spreadsheet-metadata properties-to-spreadsheet-metadata\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/properties-to-text-style properties-to-text-style\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/semi-colon-string-list semi-colon-string-list\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/simple simple\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/spreadsheet-cell-set spreadsheet-cell-set\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/spreadsheet-id-to-spreadsheet-metadata spreadsheet-id-to-spreadsheet-metadata\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/spreadsheet-metadata spreadsheet-metadata\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/spreadsheet-metadata-to-text spreadsheet-metadata-to-text\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/spreadsheet-selection spreadsheet-selection\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/spreadsheet-selection-to-spreadsheet-selection spreadsheet-selection-to-spreadsheet-selection\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/spreadsheet-selection-to-text spreadsheet-selection-to-text\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage storage\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-binary-to-storage-value-binary storage-binary-to-storage-value-binary\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-binary-to-storage-value-csv storage-binary-to-storage-value-csv\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-binary-to-storage-value-environment storage-binary-to-storage-value-environment\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-binary-to-storage-value-expression storage-binary-to-storage-value-expression\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-binary-to-storage-value-json storage-binary-to-storage-value-json\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-binary-to-storage-value-pipe-string-list storage-binary-to-storage-value-pipe-string-list\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-binary-to-storage-value-properties storage-binary-to-storage-value-properties\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-binary-to-storage-value-semi-colon-string-list storage-binary-to-storage-value-semi-colon-string-list\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-binary-to-storage-value-tsv storage-binary-to-storage-value-tsv\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-binary-to-storage-value-txt storage-binary-to-storage-value-txt\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-info-list-to-text storage-value-info-list-to-text\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-multi-line-text-csv storage-value-to-multi-line-text-csv\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-multi-line-text-environment storage-value-to-multi-line-text-environment\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-multi-line-text-expression storage-value-to-multi-line-text-expression\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-multi-line-text-json storage-value-to-multi-line-text-json\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-multi-line-text-pipe-string-list storage-value-to-multi-line-text-pipe-string-list\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-multi-line-text-properties storage-value-to-multi-line-text-properties\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-multi-line-text-semi-colon-string-list storage-value-to-multi-line-text-semi-colon-string-list\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-multi-line-text-tsv storage-value-to-multi-line-text-tsv\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-multi-line-text-txt storage-value-to-multi-line-text-txt\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-storage-binary-binary storage-value-to-storage-binary-binary\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-storage-binary-csv storage-value-to-storage-binary-csv\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-storage-binary-environment storage-value-to-storage-binary-environment\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-storage-binary-expression storage-value-to-storage-binary-expression\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-storage-binary-json storage-value-to-storage-binary-json\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-storage-binary-multi-line-text storage-value-to-storage-binary-multi-line-text\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-storage-binary-pipe-string-list storage-value-to-storage-binary-pipe-string-list\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-storage-binary-properties storage-value-to-storage-binary-properties\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-storage-binary-semi-colon-string-list storage-value-to-storage-binary-semi-colon-string-list\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-storage-binary-tsv storage-value-to-storage-binary-tsv\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-storage-binary-txt storage-value-to-storage-binary-txt\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/style style\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/system system\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/template template\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text text\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-node text-node\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-binary text-to-binary\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-boolean-list text-to-boolean-list\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-border text-to-border\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-charset text-to-charset\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-color text-to-color\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-converter-selector text-to-converter-selector\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-csv-string-list text-to-csv-string-list\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-currency text-to-currency\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-currency-code text-to-currency-code\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-currency-exchange-rater-selector text-to-currency-exchange-rater-selector\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-currency-value text-to-currency-value\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-date-list text-to-date-list\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-date-time-list text-to-date-time-list\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-email-address text-to-email-address\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-environment text-to-environment\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-environment-value-name text-to-environment-value-name\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-error text-to-error\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-expression text-to-expression\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-expression-function-selector text-to-expression-function-selector\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-flag text-to-flag\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-form-name text-to-form-name\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-has-host-address text-to-has-host-address\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-host-address text-to-host-address\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-indentation text-to-indentation\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-json-node text-to-json-node\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-json-pointer text-to-json-pointer\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-json-selector text-to-json-selector\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-line-ending text-to-line-ending\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-locale text-to-locale\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-locale-language-tag text-to-locale-language-tag\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-logging-level text-to-logging-level\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-margin text-to-margin\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-media-type text-to-media-type\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-number-list text-to-number-list\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-object text-to-object\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-padding text-to-padding\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-path text-to-path\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-pipe-string-list text-to-pipe-string-list\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-properties text-to-properties\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-semi-colon-string-list text-to-semi-colon-string-list\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-spreadsheet-comparator-selector text-to-spreadsheet-comparator-selector\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-spreadsheet-formatter-selector text-to-spreadsheet-formatter-selector\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-spreadsheet-id text-to-spreadsheet-id\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-spreadsheet-metadata text-to-spreadsheet-metadata\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-spreadsheet-metadata-color text-to-spreadsheet-metadata-color\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-spreadsheet-metadata-property-name text-to-spreadsheet-metadata-property-name\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-spreadsheet-name text-to-spreadsheet-name\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-spreadsheet-parser-selector text-to-spreadsheet-parser-selector\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-spreadsheet-selection text-to-spreadsheet-selection\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-spreadsheet-text text-to-spreadsheet-text\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-storage-path text-to-storage-path\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-string-list text-to-string-list\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-template-value-name text-to-template-value-name\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-text text-to-text\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-text-node text-to-text-node\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-text-style text-to-text-style\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-text-style-property-name text-to-text-style-property-name\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-time-list text-to-time-list\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-tsv-string-list text-to-tsv-string-list\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-url text-to-url\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-url-fragment text-to-url-fragment\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-url-query-string text-to-url-query-string\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-validation-error text-to-validation-error\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-validator-selector text-to-validator-selector\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-value-type text-to-value-type\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-web-color-name text-to-web-color-name\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-zone-offset text-to-zone-offset\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-binary to-binary\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-boolean to-boolean\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-color to-color\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-color-properties to-color-properties\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-csv-string-list to-csv-string-list\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-currency to-currency\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-currency-code to-currency-code\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-currency-value to-currency-value\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-date-time-symbols to-date-time-symbols\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-decimal-number-symbols to-decimal-number-symbols\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-environment to-environment\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-expression to-expression\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-formatter-selector to-formatter-selector\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-has-host-address to-has-host-address\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-host-address to-host-address\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-json-node to-json-node\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-locale to-locale\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-locale-language-tag to-locale-language-tag\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-multi-line-text to-multi-line-text\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-number to-number\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-parser-selector to-parser-selector\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-pipe-string-list to-pipe-string-list\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-properties to-properties\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-semi-colon-string-list to-semi-colon-string-list\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-spreadsheet-id to-spreadsheet-id\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-spreadsheet-selection to-spreadsheet-selection\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-style to-style\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-styleable to-styleable\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-text to-text\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-text-node to-text-node\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-tsv-string-list to-tsv-string-list\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-validation-checkbox to-validation-checkbox\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-validation-choice to-validation-choice\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-validation-choice-list to-validation-choice-list\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-validation-error-list to-validation-error-list\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-validator-selector to-validator-selector\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-value to-value\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-value-type to-value-type\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/tsv tsv\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/url url\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/url-to-hyperlink url-to-hyperlink\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/url-to-image url-to-image\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/Converter/value value\"\n" +
                    "]",
                ConverterInfoSet.class.getSimpleName()
            )
        );
    }

    @Test
    public void testConvertersWithNameGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/converter/text",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "\"https://github.com/mP1/walkingkooka-spreadsheet/Converter/text text\"",
                ConverterInfo.class.getSimpleName()
            )
        );
    }

    @Test
    public void testConvertersWithNameUnknownGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/converter/unknown",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.NO_CONTENT.status(),
                ConverterInfo.class.getSimpleName()
            )
        );
    }

    @Test
    public void testConverterVerifyPostWithNever() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/metadata/formattingConverter/verify",
            NO_HEADERS_TRANSACTION_ID,
            JSON_NODE_MARSHALL_CONTEXT.marshall(
                ConverterSelector.parse("never")
            ).toString(),
            this.response(
                HttpStatusCode.OK.status(),
                HttpEntity.EMPTY.setContentType(HATEOS_CONTENT_TYPE)
                    .setHeader(
                        HateosResourceMappings.X_CONTENT_TYPE_NAME,
                        Lists.of(
                            MissingConverterSet.class.getSimpleName()
                        )
                    ).setBodyText(
                       String.join(
                           "",
                            "[\n" +
                                "  {\n" +
                                "    \"name\": \"binary\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"binary\",\n" +
                                "          \"value\": \"SGVsbG8gV29ybGQgQmluYXJ5\"\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.Binary\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"BinaryTextContent123\",\n" +
                                "        \"type\": \"walkingkooka.Binary\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"binary\",\n" +
                                "          \"value\": \"QmluYXJ5VGV4dENvbnRlbnQxMjM=\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.String\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"boolean\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"int\",\n" +
                                "          \"value\": 0\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Boolean\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"expression-number\",\n" +
                                "          \"value\": \"0\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Boolean\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"FALSE\",\n" +
                                "        \"type\": \"java.lang.Boolean\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"int\",\n" +
                                "          \"value\": 1\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Boolean\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"expression-number\",\n" +
                                "          \"value\": \"1\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Boolean\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"TRUE\",\n" +
                                "        \"type\": \"java.lang.Boolean\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"TRUE\",\n" +
                                "        \"type\": \"java.lang.String\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"FALSE\",\n" +
                                "        \"type\": \"java.lang.String\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"collection-to\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"list\",\n" +
                                "          \"value\": [\n" +
                                "            false\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Boolean\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"list\",\n" +
                                "          \"value\": [\n" +
                                "            true\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Boolean\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"list\",\n" +
                                "          \"value\": [\n" +
                                "            {\n" +
                                "              \"type\": \"int\",\n" +
                                "              \"value\": 123\n" +
                                "            }\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.tree.expression.ExpressionNumber\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"list\",\n" +
                                "          \"value\": [\n" +
                                "            {\n" +
                                "              \"type\": \"int\",\n" +
                                "              \"value\": 123\n" +
                                "            }\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Byte\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"list\",\n" +
                                "          \"value\": [\n" +
                                "            {\n" +
                                "              \"type\": \"int\",\n" +
                                "              \"value\": 123\n" +
                                "            }\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Short\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"list\",\n" +
                                "          \"value\": [\n" +
                                "            {\n" +
                                "              \"type\": \"int\",\n" +
                                "              \"value\": 123\n" +
                                "            }\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Integer\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"list\",\n" +
                                "          \"value\": [\n" +
                                "            {\n" +
                                "              \"type\": \"int\",\n" +
                                "              \"value\": 123\n" +
                                "            }\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Long\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"list\",\n" +
                                "          \"value\": [\n" +
                                "            {\n" +
                                "              \"type\": \"int\",\n" +
                                "              \"value\": 123\n" +
                                "            }\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Float\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"list\",\n" +
                                "          \"value\": [\n" +
                                "            {\n" +
                                "              \"type\": \"int\",\n" +
                                "              \"value\": 123\n" +
                                "            }\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Double\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"list\",\n" +
                                "          \"value\": [\n" +
                                "            {\n" +
                                "              \"type\": \"int\",\n" +
                                "              \"value\": 123\n" +
                                "            }\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigInteger\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"list\",\n" +
                                "          \"value\": [\n" +
                                "            {\n" +
                                "              \"type\": \"int\",\n" +
                                "              \"value\": 123\n" +
                                "            }\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigDecimal\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"list\",\n" +
                                "          \"value\": [\n" +
                                "            {\n" +
                                "              \"type\": \"local-date\",\n" +
                                "              \"value\": \"1999-12-31\"\n" +
                                "            }\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"java.time.LocalDate\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"list\",\n" +
                                "          \"value\": [\n" +
                                "            {\n" +
                                "              \"type\": \"local-date-time\",\n" +
                                "              \"value\": \"1999-12-31T12:58\"\n" +
                                "            }\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"java.time.LocalDateTime\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"list\",\n" +
                                "          \"value\": [\n" +
                                "            \"Hello\"\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.String\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"list\",\n" +
                                "          \"value\": [\n" +
                                "            {\n" +
                                "              \"type\": \"local-time\",\n" +
                                "              \"value\": \"12:58\"\n" +
                                "            }\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"java.time.LocalTime\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"collection-to-list\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"list\",\n" +
                                "          \"value\": [\n" +
                                "            true,\n" +
                                "            false,\n" +
                                "            true\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.collect.list.BooleanList\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"list\",\n" +
                                "          \"value\": [\n" +
                                "            \"Apple 1\",\n" +
                                "            \"Banana 2\"\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.collect.list.CsvStringList\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"list\",\n" +
                                "          \"value\": [\n" +
                                "            {\n" +
                                "              \"type\": \"local-date\",\n" +
                                "              \"value\": \"1999-12-31\"\n" +
                                "            },\n" +
                                "            null\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.datetime.LocalDateList\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"list\",\n" +
                                "          \"value\": [\n" +
                                "            {\n" +
                                "              \"type\": \"local-date-time\",\n" +
                                "              \"value\": \"1999-12-31T12:58\"\n" +
                                "            },\n" +
                                "            null\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.datetime.LocalDateTimeList\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"list\",\n" +
                                "          \"value\": [\n" +
                                "            {\n" +
                                "              \"type\": \"local-time\",\n" +
                                "              \"value\": \"12:58\"\n" +
                                "            },\n" +
                                "            null\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.datetime.LocalTimeList\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"list\",\n" +
                                "          \"value\": [\n" +
                                "            {\n" +
                                "              \"type\": \"expression-number\",\n" +
                                "              \"value\": \"1\"\n" +
                                "            },\n" +
                                "            {\n" +
                                "              \"type\": \"expression-number\",\n" +
                                "              \"value\": \"22\"\n" +
                                "            },\n" +
                                "            {\n" +
                                "              \"type\": \"expression-number\",\n" +
                                "              \"value\": \"333.5\"\n" +
                                "            },\n" +
                                "            null\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.math.NumberList\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"list\",\n" +
                                "          \"value\": [\n" +
                                "            \"Apple 1\",\n" +
                                "            \"Banana 2\"\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.collect.list.StringList\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"color\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"rgb-color\",\n" +
                                "          \"value\": \"black\"\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.color.HslColor\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"rgb-color\",\n" +
                                "          \"value\": \"black\"\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.color.HsvColor\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"rgb-color\",\n" +
                                "          \"value\": \"black\"\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.color.RgbColor\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"rgb-color\",\n" +
                                "          \"value\": \"black\"\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.tree.expression.ExpressionNumber\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"rgb-color\",\n" +
                                "          \"value\": \"black\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Integer\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"rgb-color\",\n" +
                                "          \"value\": \"black\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Long\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"rgb-color\",\n" +
                                "          \"value\": \"black\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Float\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"rgb-color\",\n" +
                                "          \"value\": \"black\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Double\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"rgb-color\",\n" +
                                "          \"value\": \"black\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigInteger\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"rgb-color\",\n" +
                                "          \"value\": \"black\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigDecimal\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"alpha-rgb-color-component\",\n" +
                                "          \"value\": \"78\"\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.tree.expression.ExpressionNumber\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"alpha-rgb-color-component\",\n" +
                                "          \"value\": \"78\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Byte\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"alpha-rgb-color-component\",\n" +
                                "          \"value\": \"78\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Short\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"alpha-rgb-color-component\",\n" +
                                "          \"value\": \"78\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Integer\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"alpha-rgb-color-component\",\n" +
                                "          \"value\": \"78\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Long\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"alpha-rgb-color-component\",\n" +
                                "          \"value\": \"78\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Float\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"alpha-rgb-color-component\",\n" +
                                "          \"value\": \"78\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Double\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"alpha-rgb-color-component\",\n" +
                                "          \"value\": \"78\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigInteger\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"alpha-rgb-color-component\",\n" +
                                "          \"value\": \"78\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigDecimal\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"red-rgb-color-component\",\n" +
                                "          \"value\": \"12\"\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.tree.expression.ExpressionNumber\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"red-rgb-color-component\",\n" +
                                "          \"value\": \"12\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Byte\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"red-rgb-color-component\",\n" +
                                "          \"value\": \"12\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Short\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"red-rgb-color-component\",\n" +
                                "          \"value\": \"12\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Integer\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"red-rgb-color-component\",\n" +
                                "          \"value\": \"12\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Long\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"red-rgb-color-component\",\n" +
                                "          \"value\": \"12\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Float\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"red-rgb-color-component\",\n" +
                                "          \"value\": \"12\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Double\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"red-rgb-color-component\",\n" +
                                "          \"value\": \"12\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigInteger\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"red-rgb-color-component\",\n" +
                                "          \"value\": \"12\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigDecimal\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"green-rgb-color-component\",\n" +
                                "          \"value\": \"34\"\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.tree.expression.ExpressionNumber\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"green-rgb-color-component\",\n" +
                                "          \"value\": \"34\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Byte\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"green-rgb-color-component\",\n" +
                                "          \"value\": \"34\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Short\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"green-rgb-color-component\",\n" +
                                "          \"value\": \"34\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Integer\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"green-rgb-color-component\",\n" +
                                "          \"value\": \"34\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Long\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"green-rgb-color-component\",\n" +
                                "          \"value\": \"34\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Float\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"green-rgb-color-component\",\n" +
                                "          \"value\": \"34\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Double\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"green-rgb-color-component\",\n" +
                                "          \"value\": \"34\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigInteger\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"green-rgb-color-component\",\n" +
                                "          \"value\": \"34\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigDecimal\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"blue-rgb-color-component\",\n" +
                                "          \"value\": \"56\"\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.tree.expression.ExpressionNumber\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"blue-rgb-color-component\",\n" +
                                "          \"value\": \"56\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Byte\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"blue-rgb-color-component\",\n" +
                                "          \"value\": \"56\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Short\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"blue-rgb-color-component\",\n" +
                                "          \"value\": \"56\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Integer\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"blue-rgb-color-component\",\n" +
                                "          \"value\": \"56\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Long\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"blue-rgb-color-component\",\n" +
                                "          \"value\": \"56\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Float\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"blue-rgb-color-component\",\n" +
                                "          \"value\": \"56\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Double\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"blue-rgb-color-component\",\n" +
                                "          \"value\": \"56\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigInteger\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"blue-rgb-color-component\",\n" +
                                "          \"value\": \"56\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigDecimal\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"currency\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": \"AUD\",\n" +
                                "        \"type\": \"walkingkooka.currency.CurrencyCode\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"AUD\",\n" +
                                "        \"type\": \"java.util.Currency\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"int\",\n" +
                                "              \"value\": 1\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.tree.expression.ExpressionNumber\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"int\",\n" +
                                "              \"value\": 1\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Byte\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"int\",\n" +
                                "              \"value\": 1\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Short\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"int\",\n" +
                                "              \"value\": 1\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Integer\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"int\",\n" +
                                "              \"value\": 1\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Long\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"int\",\n" +
                                "              \"value\": 1\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Float\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"int\",\n" +
                                "              \"value\": 1\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Double\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"int\",\n" +
                                "              \"value\": 1\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigInteger\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"int\",\n" +
                                "              \"value\": 1\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigDecimal\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"long\",\n" +
                                "              \"value\": \"2\"\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.tree.expression.ExpressionNumber\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"long\",\n" +
                                "              \"value\": \"2\"\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Byte\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"long\",\n" +
                                "              \"value\": \"2\"\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Short\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"long\",\n" +
                                "              \"value\": \"2\"\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Integer\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"long\",\n" +
                                "              \"value\": \"2\"\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Long\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"long\",\n" +
                                "              \"value\": \"2\"\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Float\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"long\",\n" +
                                "              \"value\": \"2\"\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Double\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"long\",\n" +
                                "              \"value\": \"2\"\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigInteger\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"long\",\n" +
                                "              \"value\": \"2\"\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigDecimal\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"float\",\n" +
                                "              \"value\": 3\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.tree.expression.ExpressionNumber\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"float\",\n" +
                                "              \"value\": 3\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Byte\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"float\",\n" +
                                "              \"value\": 3\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Short\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"float\",\n" +
                                "              \"value\": 3\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Integer\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"float\",\n" +
                                "              \"value\": 3\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Long\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"float\",\n" +
                                "              \"value\": 3\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Float\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"float\",\n" +
                                "              \"value\": 3\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Double\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"float\",\n" +
                                "              \"value\": 3\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigInteger\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"float\",\n" +
                                "              \"value\": 3\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigDecimal\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"float\",\n" +
                                "              \"value\": 4\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.tree.expression.ExpressionNumber\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"float\",\n" +
                                "              \"value\": 4\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Byte\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"float\",\n" +
                                "              \"value\": 4\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Short\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"float\",\n" +
                                "              \"value\": 4\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Integer\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"float\",\n" +
                                "              \"value\": 4\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Long\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"float\",\n" +
                                "              \"value\": 4\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Float\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"float\",\n" +
                                "              \"value\": 4\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Double\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"float\",\n" +
                                "              \"value\": 4\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigInteger\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"float\",\n" +
                                "              \"value\": 4\n" +
                                "            },\n" +
                                "            \"currencyCode\": \"AUD\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigDecimal\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"AUD 1.5\",\n" +
                                "        \"type\": \"walkingkooka.currency.CurrencyValue\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"1.5 AUD\",\n" +
                                "        \"type\": \"walkingkooka.currency.CurrencyValue\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"1.5\",\n" +
                                "        \"type\": \"walkingkooka.currency.CurrencyValue\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"currency-code\",\n" +
                                "          \"value\": \"AUD\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.util.Currency\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"int\",\n" +
                                "          \"value\": 1\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.currency.CurrencyValue\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": 1.5,\n" +
                                "        \"type\": \"walkingkooka.currency.CurrencyValue\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"expression-number\",\n" +
                                "          \"value\": \"2.75\"\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.currency.CurrencyValue\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"date-time\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"local-date\",\n" +
                                "          \"value\": \"1999-12-31\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Boolean\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"local-date\",\n" +
                                "          \"value\": \"1999-12-31\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.time.LocalDateTime\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"local-date\",\n" +
                                "          \"value\": \"1999-12-31\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigDecimal\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"local-date\",\n" +
                                "          \"value\": \"1999-12-31\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigInteger\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"local-date\",\n" +
                                "          \"value\": \"1999-12-31\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Double\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"local-date\",\n" +
                                "          \"value\": \"1999-12-31\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Float\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"local-date\",\n" +
                                "          \"value\": \"1999-12-31\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Long\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"local-date\",\n" +
                                "          \"value\": \"1999-12-31\"\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.tree.expression.ExpressionNumber\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"local-date\",\n" +
                                "          \"value\": \"1999-12-31\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.String\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"local-date-time\",\n" +
                                "          \"value\": \"1999-12-31T12:58\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Boolean\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"local-date-time\",\n" +
                                "          \"value\": \"1999-12-31T00:00\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.time.LocalDate\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"local-date-time\",\n" +
                                "          \"value\": \"1999-12-31T12:58\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigDecimal\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"local-date-time\",\n" +
                                "          \"value\": \"1999-12-31T00:00\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigInteger\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"local-date-time\",\n" +
                                "          \"value\": \"1999-12-31T12:58\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Double\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"local-date-time\",\n" +
                                "          \"value\": \"1999-12-31T12:58\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Float\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"local-date-time\",\n" +
                                "          \"value\": \"1999-12-31T00:00\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Long\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"local-date-time\",\n" +
                                "          \"value\": \"1999-12-31T00:00\"\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.tree.expression.ExpressionNumber\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"local-date-time\",\n" +
                                "          \"value\": \"1999-12-31T12:58\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.String\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"123\",\n" +
                                "        \"type\": \"walkingkooka.tree.expression.ExpressionNumber\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"123\",\n" +
                                "        \"type\": \"java.lang.Byte\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"123\",\n" +
                                "        \"type\": \"java.lang.Short\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"123\",\n" +
                                "        \"type\": \"java.lang.Integer\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"123\",\n" +
                                "        \"type\": \"java.lang.Long\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"123\",\n" +
                                "        \"type\": \"java.lang.Float\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"123\",\n" +
                                "        \"type\": \"java.lang.Double\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"123\",\n" +
                                "        \"type\": \"java.math.BigInteger\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"123\",\n" +
                                "        \"type\": \"java.math.BigDecimal\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"1999/12/31\",\n" +
                                "        \"type\": \"java.time.LocalDate\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"1999/12/31 12:58\",\n" +
                                "        \"type\": \"java.time.LocalDateTime\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"12:58\",\n" +
                                "        \"type\": \"java.time.LocalTime\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"12:58:59\",\n" +
                                "        \"type\": \"java.time.LocalTime\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"local-time\",\n" +
                                "          \"value\": \"12:58\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Boolean\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"local-time\",\n" +
                                "          \"value\": \"12:58\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigDecimal\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"local-time\",\n" +
                                "          \"value\": \"00:00\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigInteger\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"local-time\",\n" +
                                "          \"value\": \"12:58\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Double\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"local-time\",\n" +
                                "          \"value\": \"12:58\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Float\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"local-time\",\n" +
                                "          \"value\": \"00:00\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Long\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"local-time\",\n" +
                                "          \"value\": \"00:00\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Short\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"local-time\",\n" +
                                "          \"value\": \"12:58\"\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.tree.expression.ExpressionNumber\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"date-time-symbols\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"locale\",\n" +
                                "          \"value\": \"en-AU\"\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.datetime.DateTimeSymbols\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"spreadsheet-cell\",\n" +
                                "          \"value\": {\n" +
                                "            \"A1\": {\n" +
                                "              \"formula\": {\n" +
                                "                \"text\": \"=1+2+3\",\n" +
                                "                \"valueType\": \"Text\"\n" +
                                "              },\n" +
                                "              \"currencyExchangeRater\": \"test-currency-exchange-rater\",\n" +
                                "              \"dateTimeSymbols\": {\n" +
                                "                \"ampms\": [\n" +
                                "                  \"am\",\n" +
                                "                  \"pm\"\n" +
                                "                ],\n" +
                                "                \"monthNames\": [\n" +
                                "                  \"January\",\n" +
                                "                  \"February\",\n" +
                                "                  \"March\",\n" +
                                "                  \"April\",\n" +
                                "                  \"May\",\n" +
                                "                  \"June\",\n" +
                                "                  \"July\",\n" +
                                "                  \"August\",\n" +
                                "                  \"September\",\n" +
                                "                  \"October\",\n" +
                                "                  \"November\",\n" +
                                "                  \"December\"\n" +
                                "                ],\n" +
                                "                \"monthNameAbbreviations\": [\n" +
                                "                  \"Jan.\",\n" +
                                "                  \"Feb.\",\n" +
                                "                  \"Mar.\",\n" +
                                "                  \"Apr.\",\n" +
                                "                  \"May\",\n" +
                                "                  \"Jun.\",\n" +
                                "                  \"Jul.\",\n" +
                                "                  \"Aug.\",\n" +
                                "                  \"Sep.\",\n" +
                                "                  \"Oct.\",\n" +
                                "                  \"Nov.\",\n" +
                                "                  \"Dec.\"\n" +
                                "                ],\n" +
                                "                \"weekDayNames\": [\n" +
                                "                  \"Sunday\",\n" +
                                "                  \"Monday\",\n" +
                                "                  \"Tuesday\",\n" +
                                "                  \"Wednesday\",\n" +
                                "                  \"Thursday\",\n" +
                                "                  \"Friday\",\n" +
                                "                  \"Saturday\"\n" +
                                "                ],\n" +
                                "                \"weekDayNameAbbreviations\": [\n" +
                                "                  \"Sun.\",\n" +
                                "                  \"Mon.\",\n" +
                                "                  \"Tue.\",\n" +
                                "                  \"Wed.\",\n" +
                                "                  \"Thu.\",\n" +
                                "                  \"Fri.\",\n" +
                                "                  \"Sat.\"\n" +
                                "                ]\n" +
                                "              },\n" +
                                "              \"decimalNumberSymbols\": {\n" +
                                "                \"negativeSign\": \"-\",\n" +
                                "                \"positiveSign\": \"+\",\n" +
                                "                \"zeroDigit\": \"0\",\n" +
                                "                \"currencySymbol\": \"$\",\n" +
                                "                \"decimalSeparator\": \".\",\n" +
                                "                \"exponentSymbol\": \"e\",\n" +
                                "                \"groupSeparator\": \",\",\n" +
                                "                \"infinitySymbol\": \"∞\",\n" +
                                "                \"monetaryDecimalSeparator\": \".\",\n" +
                                "                \"nanSymbol\": \"NaN\",\n" +
                                "                \"percentSymbol\": \"%\",\n" +
                                "                \"permillSymbol\": \"‰\"\n" +
                                "              },\n" +
                                "              \"formatter\": \"test-formatter\",\n" +
                                "              \"locale\": \"en-AU\",\n" +
                                "              \"parser\": \"test-parser\",\n" +
                                "              \"style\": \"color: black\",\n" +
                                "              \"validator\": \"test-validator\"\n" +
                                "            }\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.datetime.DateTimeSymbols\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"properties\",\n" +
                                "          \"value\": {\n" +
                                "            \"ampms\": \"am,pm\",\n" +
                                "            \"monthNameAbbreviations\": \"Jan.,Feb.,Mar.,Apr.,May,Jun.,Jul.,Aug.,Sep.,Oct.,Nov.,Dec.\",\n" +
                                "            \"monthNames\": \"January,February,March,April,May,June,July,August,September,October,November,December\",\n" +
                                "            \"weekDayNameAbbreviations\": \"Sun.,Mon.,Tue.,Wed.,Thu.,Fri.,Sat.\",\n" +
                                "            \"weekDayNames\": \"Sunday,Monday,Tuesday,Wednesday,Thursday,Friday,Saturday\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.datetime.DateTimeSymbols\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"decimal-number-symbols\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"spreadsheet-cell\",\n" +
                                "          \"value\": {\n" +
                                "            \"A1\": {\n" +
                                "              \"formula\": {\n" +
                                "                \"text\": \"=1+2+3\",\n" +
                                "                \"valueType\": \"Text\"\n" +
                                "              },\n" +
                                "              \"currencyExchangeRater\": \"test-currency-exchange-rater\",\n" +
                                "              \"dateTimeSymbols\": {\n" +
                                "                \"ampms\": [\n" +
                                "                  \"am\",\n" +
                                "                  \"pm\"\n" +
                                "                ],\n" +
                                "                \"monthNames\": [\n" +
                                "                  \"January\",\n" +
                                "                  \"February\",\n" +
                                "                  \"March\",\n" +
                                "                  \"April\",\n" +
                                "                  \"May\",\n" +
                                "                  \"June\",\n" +
                                "                  \"July\",\n" +
                                "                  \"August\",\n" +
                                "                  \"September\",\n" +
                                "                  \"October\",\n" +
                                "                  \"November\",\n" +
                                "                  \"December\"\n" +
                                "                ],\n" +
                                "                \"monthNameAbbreviations\": [\n" +
                                "                  \"Jan.\",\n" +
                                "                  \"Feb.\",\n" +
                                "                  \"Mar.\",\n" +
                                "                  \"Apr.\",\n" +
                                "                  \"May\",\n" +
                                "                  \"Jun.\",\n" +
                                "                  \"Jul.\",\n" +
                                "                  \"Aug.\",\n" +
                                "                  \"Sep.\",\n" +
                                "                  \"Oct.\",\n" +
                                "                  \"Nov.\",\n" +
                                "                  \"Dec.\"\n" +
                                "                ],\n" +
                                "                \"weekDayNames\": [\n" +
                                "                  \"Sunday\",\n" +
                                "                  \"Monday\",\n" +
                                "                  \"Tuesday\",\n" +
                                "                  \"Wednesday\",\n" +
                                "                  \"Thursday\",\n" +
                                "                  \"Friday\",\n" +
                                "                  \"Saturday\"\n" +
                                "                ],\n" +
                                "                \"weekDayNameAbbreviations\": [\n" +
                                "                  \"Sun.\",\n" +
                                "                  \"Mon.\",\n" +
                                "                  \"Tue.\",\n" +
                                "                  \"Wed.\",\n" +
                                "                  \"Thu.\",\n" +
                                "                  \"Fri.\",\n" +
                                "                  \"Sat.\"\n" +
                                "                ]\n" +
                                "              },\n" +
                                "              \"decimalNumberSymbols\": {\n" +
                                "                \"negativeSign\": \"-\",\n" +
                                "                \"positiveSign\": \"+\",\n" +
                                "                \"zeroDigit\": \"0\",\n" +
                                "                \"currencySymbol\": \"$\",\n" +
                                "                \"decimalSeparator\": \".\",\n" +
                                "                \"exponentSymbol\": \"e\",\n" +
                                "                \"groupSeparator\": \",\",\n" +
                                "                \"infinitySymbol\": \"∞\",\n" +
                                "                \"monetaryDecimalSeparator\": \".\",\n" +
                                "                \"nanSymbol\": \"NaN\",\n" +
                                "                \"percentSymbol\": \"%\",\n" +
                                "                \"permillSymbol\": \"‰\"\n" +
                                "              },\n" +
                                "              \"formatter\": \"test-formatter\",\n" +
                                "              \"locale\": \"en-AU\",\n" +
                                "              \"parser\": \"test-parser\",\n" +
                                "              \"style\": \"color: black\",\n" +
                                "              \"validator\": \"test-validator\"\n" +
                                "            }\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.math.DecimalNumberSymbols\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"locale\",\n" +
                                "          \"value\": \"en-AU\"\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.math.DecimalNumberSymbols\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"properties\",\n" +
                                "          \"value\": {\n" +
                                "            \"currencySymbol\": \"$\",\n" +
                                "            \"decimalSeparator\": \".\",\n" +
                                "            \"exponentSymbol\": \"e\",\n" +
                                "            \"groupSeparator\": \",\",\n" +
                                "            \"infinitySymbol\": \"∞\",\n" +
                                "            \"monetaryDecimalSeparator\": \".\",\n" +
                                "            \"nanSymbol\": \"NaN\",\n" +
                                "            \"negativeSign\": \"-\",\n" +
                                "            \"percentSymbol\": \"%\",\n" +
                                "            \"permillSymbol\": \"‰\",\n" +
                                "            \"positiveSign\": \"+\",\n" +
                                "            \"zeroDigit\": \"0\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.math.DecimalNumberSymbols\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"environment\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"environment\",\n" +
                                "          \"value\": {}\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.environment.Environment\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"environment\",\n" +
                                "          \"value\": {\n" +
                                "            \"charset\": {\n" +
                                "              \"type\": \"charset\",\n" +
                                "              \"value\": \"UTF-8\"\n" +
                                "            },\n" +
                                "            \"currency\": {\n" +
                                "              \"type\": \"currency\",\n" +
                                "              \"value\": \"AUD\"\n" +
                                "            }\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.String\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"environment\",\n" +
                                "          \"value\": {\n" +
                                "            \"charset\": {\n" +
                                "              \"type\": \"charset\",\n" +
                                "              \"value\": \"UTF-8\"\n" +
                                "            },\n" +
                                "            \"currency\": {\n" +
                                "              \"type\": \"currency\",\n" +
                                "              \"value\": \"AUD\"\n" +
                                "            }\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.Binary\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"expression\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": \"1+sum(2)\",\n" +
                                "        \"type\": \"walkingkooka.tree.expression.Expression\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"spreadsheet-cell\",\n" +
                                "          \"value\": {\n" +
                                "            \"A1\": {\n" +
                                "              \"formula\": {\n" +
                                "                \"expression\": {\n" +
                                "                  \"type\": \"value-expression\",\n" +
                                "                  \"value\": \"Expression String Value\"\n" +
                                "                }\n" +
                                "              }\n" +
                                "            }\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.tree.expression.Expression\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"json\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": \"Hello\",\n" +
                                "        \"type\": \"walkingkooka.tree.json.JsonNode\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"Hello\",\n" +
                                "        \"type\": \"walkingkooka.tree.json.JsonArray\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"Hello\",\n" +
                                "        \"type\": \"walkingkooka.tree.json.JsonBoolean\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"Hello\",\n" +
                                "        \"type\": \"walkingkooka.tree.json.JsonNumber\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"Hello\",\n" +
                                "        \"type\": \"walkingkooka.tree.json.JsonString\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"Hello\",\n" +
                                "        \"type\": \"walkingkooka.tree.json.JsonObject\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"[\\n  true,\\n  1\\n]\",\n" +
                                "        \"type\": \"walkingkooka.tree.json.JsonNode\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"[\\n  true,\\n  1\\n]\",\n" +
                                "        \"type\": \"walkingkooka.tree.json.JsonArray\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"true\",\n" +
                                "        \"type\": \"walkingkooka.tree.json.JsonNode\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"true\",\n" +
                                "        \"type\": \"walkingkooka.tree.json.JsonBoolean\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"null\",\n" +
                                "        \"type\": \"walkingkooka.tree.json.JsonNode\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"null\",\n" +
                                "        \"type\": \"walkingkooka.tree.json.JsonNull\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"123\",\n" +
                                "        \"type\": \"walkingkooka.tree.json.JsonNode\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"123\",\n" +
                                "        \"type\": \"walkingkooka.tree.json.JsonNumber\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"{\\n  \\\"hello\\\": \\\"world\\\"\\n}\",\n" +
                                "        \"type\": \"walkingkooka.tree.json.JsonNode\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"{\\n  \\\"hello\\\": \\\"world\\\"\\n}\",\n" +
                                "        \"type\": \"walkingkooka.tree.json.JsonString\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"\\\"HelloWorld\\\"\",\n" +
                                "        \"type\": \"walkingkooka.tree.json.JsonNode\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"\\\"HelloWorld\\\"\",\n" +
                                "        \"type\": \"walkingkooka.tree.json.JsonString\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"{\\n  \\\"A1\\\": {\\n    \\\"formula\\\": {\\n      \\\"text\\\": \\\"=1+2+3\\\",\\n      \\\"valueType\\\": \\\"Text\\\"\\n    },\\n    \\\"currencyExchangeRater\\\": \\\"test-currency-exchange-rater\\\",\\n    \\\"dateTimeSymbols\\\": {\\n      \\\"ampms\\\": [\\n        \\\"am\\\",\\n        \\\"pm\\\"\\n      ],\\n      \\\"monthNames\\\": [\\n        \\\"January\\\",\\n        \\\"February\\\",\\n        \\\"March\\\",\\n        \\\"April\\\",\\n        \\\"May\\\",\\n        \\\"June\\\",\\n        \\\"July\\\",\\n        \\\"August\\\",\\n        \\\"September\\\",\\n        \\\"October\\\",\\n        \\\"November\\\",\\n        \\\"December\\\"\\n      ],\\n      \\\"monthNameAbbreviations\\\": [\\n        \\\"Jan.\\\",\\n        \\\"Feb.\\\",\\n        \\\"Mar.\\\",\\n        \\\"Apr.\\\",\\n        \\\"May\\\",\\n        \\\"Jun.\\\",\\n        \\\"Jul.\\\",\\n        \\\"Aug.\\\",\\n        \\\"Sep.\\\",\\n        \\\"Oct.\\\",\\n        \\\"Nov.\\\",\\n        \\\"Dec.\\\"\\n      ],\\n      \\\"weekDayNames\\\": [\\n        \\\"Sunday\\\",\\n        \\\"Monday\\\",\\n        \\\"Tuesday\\\",\\n        \\\"Wednesday\\\",\\n        \\\"Thursday\\\",\\n        \\\"Friday\\\",\\n        \\\"Saturday\\\"\\n      ],\\n      \\\"weekDayNameAbbreviations\\\": [\\n        \\\"Sun.\\\",\\n        \\\"Mon.\\\",\\n        \\\"Tue.\\\",\\n        \\\"Wed.\\\",\\n        \\\"Thu.\\\",\\n        \\\"Fri.\\\",\\n        \\\"Sat.\\\"\\n      ]\\n    },\\n    \\\"decimalNumberSymbols\\\": {\\n      \\\"negativeSign\\\": \\\"-\\\",\\n      \\\"positiveSign\\\": \\\"+\\\",\\n      \\\"zeroDigit\\\": \\\"0\\\",\\n      \\\"currencySymbol\\\": \\\"$\\\",\\n      \\\"decimalSeparator\\\": \\\".\\\",\\n      \\\"exponentSymbol\\\": \\\"e\\\",\\n      \\\"groupSeparator\\\": \\\",\\\",\\n      \\\"infinitySymbol\\\": \\\"∞\\\",\\n      \\\"monetaryDecimalSeparator\\\": \\\".\\\",\\n      \\\"nanSymbol\\\": \\\"NaN\\\",\\n      \\\"percentSymbol\\\": \\\"%\\\",\\n      \\\"permillSymbol\\\": \\\"‰\\\"\\n    },\\n    \\\"formatter\\\": \\\"test-formatter\\\",\\n    \\\"locale\\\": \\\"en-AU\\\",\\n    \\\"parser\\\": \\\"test-parser\\\",\\n    \\\"style\\\": \\\"color: black\\\",\\n    \\\"validator\\\": \\\"test-validator\\\"\\n  }\\n}\",\n" +
                                "        \"type\": \"walkingkooka.spreadsheet.value.SpreadsheetCell\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"/json1/pointer2\",\n" +
                                "        \"type\": \"walkingkooka.tree.json.pointer.JsonPointer\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"//*/json1/pointer2/.\",\n" +
                                "        \"type\": \"walkingkooka.tree.json.select.JsonSelector\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"locale\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": \"en-AU\",\n" +
                                "        \"type\": \"walkingkooka.datetime.DateTimeSymbols\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"locale\",\n" +
                                "          \"value\": \"en-AU\"\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.datetime.DateTimeSymbols\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"en-AU\",\n" +
                                "        \"type\": \"walkingkooka.math.DecimalNumberSymbols\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"locale\",\n" +
                                "          \"value\": \"en-AU\"\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.math.DecimalNumberSymbols\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"en-AU\",\n" +
                                "        \"type\": \"java.util.Locale\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"locale\",\n" +
                                "          \"value\": \"en-AU\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.util.Locale\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"spreadsheet-cell\",\n" +
                                "          \"value\": {\n" +
                                "            \"A1\": {\n" +
                                "              \"formula\": {\n" +
                                "                \"text\": \"=1+2+3\",\n" +
                                "                \"valueType\": \"Text\"\n" +
                                "              },\n" +
                                "              \"currencyExchangeRater\": \"test-currency-exchange-rater\",\n" +
                                "              \"dateTimeSymbols\": {\n" +
                                "                \"ampms\": [\n" +
                                "                  \"am\",\n" +
                                "                  \"pm\"\n" +
                                "                ],\n" +
                                "                \"monthNames\": [\n" +
                                "                  \"January\",\n" +
                                "                  \"February\",\n" +
                                "                  \"March\",\n" +
                                "                  \"April\",\n" +
                                "                  \"May\",\n" +
                                "                  \"June\",\n" +
                                "                  \"July\",\n" +
                                "                  \"August\",\n" +
                                "                  \"September\",\n" +
                                "                  \"October\",\n" +
                                "                  \"November\",\n" +
                                "                  \"December\"\n" +
                                "                ],\n" +
                                "                \"monthNameAbbreviations\": [\n" +
                                "                  \"Jan.\",\n" +
                                "                  \"Feb.\",\n" +
                                "                  \"Mar.\",\n" +
                                "                  \"Apr.\",\n" +
                                "                  \"May\",\n" +
                                "                  \"Jun.\",\n" +
                                "                  \"Jul.\",\n" +
                                "                  \"Aug.\",\n" +
                                "                  \"Sep.\",\n" +
                                "                  \"Oct.\",\n" +
                                "                  \"Nov.\",\n" +
                                "                  \"Dec.\"\n" +
                                "                ],\n" +
                                "                \"weekDayNames\": [\n" +
                                "                  \"Sunday\",\n" +
                                "                  \"Monday\",\n" +
                                "                  \"Tuesday\",\n" +
                                "                  \"Wednesday\",\n" +
                                "                  \"Thursday\",\n" +
                                "                  \"Friday\",\n" +
                                "                  \"Saturday\"\n" +
                                "                ],\n" +
                                "                \"weekDayNameAbbreviations\": [\n" +
                                "                  \"Sun.\",\n" +
                                "                  \"Mon.\",\n" +
                                "                  \"Tue.\",\n" +
                                "                  \"Wed.\",\n" +
                                "                  \"Thu.\",\n" +
                                "                  \"Fri.\",\n" +
                                "                  \"Sat.\"\n" +
                                "                ]\n" +
                                "              },\n" +
                                "              \"decimalNumberSymbols\": {\n" +
                                "                \"negativeSign\": \"-\",\n" +
                                "                \"positiveSign\": \"+\",\n" +
                                "                \"zeroDigit\": \"0\",\n" +
                                "                \"currencySymbol\": \"$\",\n" +
                                "                \"decimalSeparator\": \".\",\n" +
                                "                \"exponentSymbol\": \"e\",\n" +
                                "                \"groupSeparator\": \",\",\n" +
                                "                \"infinitySymbol\": \"∞\",\n" +
                                "                \"monetaryDecimalSeparator\": \".\",\n" +
                                "                \"nanSymbol\": \"NaN\",\n" +
                                "                \"percentSymbol\": \"%\",\n" +
                                "                \"permillSymbol\": \"‰\"\n" +
                                "              },\n" +
                                "              \"formatter\": \"test-formatter\",\n" +
                                "              \"locale\": \"en-AU\",\n" +
                                "              \"parser\": \"test-parser\",\n" +
                                "              \"style\": \"color: black\",\n" +
                                "              \"validator\": \"test-validator\"\n" +
                                "            }\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.util.Locale\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"en-AU\",\n" +
                                "        \"type\": \"walkingkooka.locale.LocaleLanguageTag\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"locale\",\n" +
                                "          \"value\": \"en-AU\"\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.locale.LocaleLanguageTag\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"spreadsheet-cell\",\n" +
                                "          \"value\": {\n" +
                                "            \"A1\": {\n" +
                                "              \"formula\": {\n" +
                                "                \"text\": \"=1+2+3\",\n" +
                                "                \"valueType\": \"Text\"\n" +
                                "              },\n" +
                                "              \"currencyExchangeRater\": \"test-currency-exchange-rater\",\n" +
                                "              \"dateTimeSymbols\": {\n" +
                                "                \"ampms\": [\n" +
                                "                  \"am\",\n" +
                                "                  \"pm\"\n" +
                                "                ],\n" +
                                "                \"monthNames\": [\n" +
                                "                  \"January\",\n" +
                                "                  \"February\",\n" +
                                "                  \"March\",\n" +
                                "                  \"April\",\n" +
                                "                  \"May\",\n" +
                                "                  \"June\",\n" +
                                "                  \"July\",\n" +
                                "                  \"August\",\n" +
                                "                  \"September\",\n" +
                                "                  \"October\",\n" +
                                "                  \"November\",\n" +
                                "                  \"December\"\n" +
                                "                ],\n" +
                                "                \"monthNameAbbreviations\": [\n" +
                                "                  \"Jan.\",\n" +
                                "                  \"Feb.\",\n" +
                                "                  \"Mar.\",\n" +
                                "                  \"Apr.\",\n" +
                                "                  \"May\",\n" +
                                "                  \"Jun.\",\n" +
                                "                  \"Jul.\",\n" +
                                "                  \"Aug.\",\n" +
                                "                  \"Sep.\",\n" +
                                "                  \"Oct.\",\n" +
                                "                  \"Nov.\",\n" +
                                "                  \"Dec.\"\n" +
                                "                ],\n" +
                                "                \"weekDayNames\": [\n" +
                                "                  \"Sunday\",\n" +
                                "                  \"Monday\",\n" +
                                "                  \"Tuesday\",\n" +
                                "                  \"Wednesday\",\n" +
                                "                  \"Thursday\",\n" +
                                "                  \"Friday\",\n" +
                                "                  \"Saturday\"\n" +
                                "                ],\n" +
                                "                \"weekDayNameAbbreviations\": [\n" +
                                "                  \"Sun.\",\n" +
                                "                  \"Mon.\",\n" +
                                "                  \"Tue.\",\n" +
                                "                  \"Wed.\",\n" +
                                "                  \"Thu.\",\n" +
                                "                  \"Fri.\",\n" +
                                "                  \"Sat.\"\n" +
                                "                ]\n" +
                                "              },\n" +
                                "              \"decimalNumberSymbols\": {\n" +
                                "                \"negativeSign\": \"-\",\n" +
                                "                \"positiveSign\": \"+\",\n" +
                                "                \"zeroDigit\": \"0\",\n" +
                                "                \"currencySymbol\": \"$\",\n" +
                                "                \"decimalSeparator\": \".\",\n" +
                                "                \"exponentSymbol\": \"e\",\n" +
                                "                \"groupSeparator\": \",\",\n" +
                                "                \"infinitySymbol\": \"∞\",\n" +
                                "                \"monetaryDecimalSeparator\": \".\",\n" +
                                "                \"nanSymbol\": \"NaN\",\n" +
                                "                \"percentSymbol\": \"%\",\n" +
                                "                \"permillSymbol\": \"‰\"\n" +
                                "              },\n" +
                                "              \"formatter\": \"test-formatter\",\n" +
                                "              \"locale\": \"en-AU\",\n" +
                                "              \"parser\": \"test-parser\",\n" +
                                "              \"style\": \"color: black\",\n" +
                                "              \"validator\": \"test-validator\"\n" +
                                "            }\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.locale.LocaleLanguageTag\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"net\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": \"https://example.com/123\",\n" +
                                "        \"type\": \"walkingkooka.net.Url\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"mailto:user@example.com\",\n" +
                                "        \"type\": \"walkingkooka.net.Url\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"/path1/path2?k1=v1#fragment111\",\n" +
                                "        \"type\": \"walkingkooka.net.Url\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"user@example.com\",\n" +
                                "        \"type\": \"walkingkooka.net.email.EmailAddress\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"text/plain; charset=UTF-8\",\n" +
                                "        \"type\": \"walkingkooka.net.header.MediaType\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"https://example.com/123\",\n" +
                                "        \"type\": \"walkingkooka.net.HasHostAddress\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"user@example.com\",\n" +
                                "        \"type\": \"walkingkooka.net.HasHostAddress\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"mailto:user@example.com\",\n" +
                                "        \"type\": \"walkingkooka.net.HasHostAddress\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"number\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"type\": \"walkingkooka.tree.expression.ExpressionNumber\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"type\": \"java.lang.Byte\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"type\": \"java.lang.Short\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"type\": \"java.lang.Integer\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"type\": \"java.lang.Long\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"type\": \"java.lang.Float\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"type\": \"java.lang.Double\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"type\": \"java.math.BigInteger\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"type\": \"java.math.BigDecimal\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"int\",\n" +
                                "          \"value\": 1\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.tree.expression.ExpressionNumber\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"int\",\n" +
                                "          \"value\": 1\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Byte\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"int\",\n" +
                                "          \"value\": 1\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Short\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"int\",\n" +
                                "          \"value\": 1\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Integer\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"int\",\n" +
                                "          \"value\": 1\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Long\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"int\",\n" +
                                "          \"value\": 1\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Float\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"int\",\n" +
                                "          \"value\": 1\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Double\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"int\",\n" +
                                "          \"value\": 1\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigInteger\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"int\",\n" +
                                "          \"value\": 1\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigDecimal\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"number-to-color\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"int\",\n" +
                                "          \"value\": 12\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.color.Color\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"int\",\n" +
                                "          \"value\": 1193046\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.color.Color\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"int\",\n" +
                                "          \"value\": 1193046\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.color.RgbColor\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"optional-to\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"optional\",\n" +
                                "          \"value\": []\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Boolean\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"optional\",\n" +
                                "          \"value\": [\n" +
                                "            false\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Boolean\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"optional\",\n" +
                                "          \"value\": [\n" +
                                "            true\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Boolean\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"optional\",\n" +
                                "          \"value\": [\n" +
                                "            {\n" +
                                "              \"type\": \"int\",\n" +
                                "              \"value\": 123\n" +
                                "            }\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.tree.expression.ExpressionNumber\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"optional\",\n" +
                                "          \"value\": [\n" +
                                "            {\n" +
                                "              \"type\": \"int\",\n" +
                                "              \"value\": 123\n" +
                                "            }\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Byte\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"optional\",\n" +
                                "          \"value\": [\n" +
                                "            {\n" +
                                "              \"type\": \"int\",\n" +
                                "              \"value\": 123\n" +
                                "            }\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Short\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"optional\",\n" +
                                "          \"value\": [\n" +
                                "            {\n" +
                                "              \"type\": \"int\",\n" +
                                "              \"value\": 123\n" +
                                "            }\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Integer\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"optional\",\n" +
                                "          \"value\": [\n" +
                                "            {\n" +
                                "              \"type\": \"int\",\n" +
                                "              \"value\": 123\n" +
                                "            }\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Long\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"optional\",\n" +
                                "          \"value\": [\n" +
                                "            {\n" +
                                "              \"type\": \"int\",\n" +
                                "              \"value\": 123\n" +
                                "            }\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Float\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"optional\",\n" +
                                "          \"value\": [\n" +
                                "            {\n" +
                                "              \"type\": \"int\",\n" +
                                "              \"value\": 123\n" +
                                "            }\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Double\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"optional\",\n" +
                                "          \"value\": [\n" +
                                "            {\n" +
                                "              \"type\": \"int\",\n" +
                                "              \"value\": 123\n" +
                                "            }\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigInteger\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"optional\",\n" +
                                "          \"value\": [\n" +
                                "            {\n" +
                                "              \"type\": \"int\",\n" +
                                "              \"value\": 123\n" +
                                "            }\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigDecimal\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"optional\",\n" +
                                "          \"value\": [\n" +
                                "            {\n" +
                                "              \"type\": \"local-date\",\n" +
                                "              \"value\": \"1999-12-31\"\n" +
                                "            }\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"java.time.LocalDate\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"optional\",\n" +
                                "          \"value\": [\n" +
                                "            {\n" +
                                "              \"type\": \"local-date-time\",\n" +
                                "              \"value\": \"1999-12-31T12:58\"\n" +
                                "            }\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"java.time.LocalDateTime\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"optional\",\n" +
                                "          \"value\": [\n" +
                                "            {\n" +
                                "              \"type\": \"local-date-time\",\n" +
                                "              \"value\": \"1999-12-31T12:58\"\n" +
                                "            }\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.datetime.LocalDateTimeList\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"optional\",\n" +
                                "          \"value\": [\n" +
                                "            \"Hello\"\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.String\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"optional\",\n" +
                                "          \"value\": [\n" +
                                "            {\n" +
                                "              \"type\": \"local-time\",\n" +
                                "              \"value\": \"12:58\"\n" +
                                "            }\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"java.time.LocalTime\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"properties\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"spreadsheet-metadata\",\n" +
                                "          \"value\": {\n" +
                                "            \"spreadsheetId\": \"7b\",\n" +
                                "            \"spreadsheetName\": \"Spreadsheet111\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.props.Properties\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"storage-binary-to-storage-value-binary\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"storage-binary\",\n" +
                                "          \"value\": {\n" +
                                "            \"path\": \"/file.bin\",\n" +
                                "            \"binary\": \"AAEC\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.storage.StorageValue\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"storage-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"path\": \"/file.bin\",\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"binary\",\n" +
                                "              \"value\": \"AAEC\"\n" +
                                "            }\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.storage.StorageBinary\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"storage-binary-to-storage-value-csv\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"storage-binary\",\n" +
                                "          \"value\": {\n" +
                                "            \"path\": \"/file.csv\",\n" +
                                "            \"binary\": \"QXBwbGUgMSxCYW5hbmEgMg==\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.storage.StorageValue\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"storage-binary-to-storage-value-environment\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"storage-binary\",\n" +
                                "          \"value\": {\n" +
                                "            \"path\": \"/EnvironmentContext.env\",\n" +
                                "            \"binary\": \"Y2hhcnNldD1VVEYtOApjdXJyZW5jeT1BVUQKaW5kZW50YXRpb249IiAgIgpsaW5lRW5kaW5nPU5MCmxvY2FsZT1lbi1BVQ==\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.storage.StorageValue\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"storage-binary-to-storage-value-expression\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"storage-binary\",\n" +
                                "          \"value\": {\n" +
                                "            \"path\": \"/formula.expression.txt\",\n" +
                                "            \"binary\": \"MSsy\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.storage.StorageValue\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"storage-binary-to-storage-value-json\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"storage-binary\",\n" +
                                "          \"value\": {\n" +
                                "            \"path\": \"/file1/file2.json\",\n" +
                                "            \"binary\": \"ewogICJoZWxsbyI6ICJ3b3JsZCIKfQ==\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.storage.StorageValue\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"storage-binary-to-storage-value-pipe-string-list\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"storage-binary\",\n" +
                                "          \"value\": {\n" +
                                "            \"path\": \"/file1/file2.psv\",\n" +
                                "            \"binary\": \"UGlwZSAxfFBpcGUgMg==\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.storage.StorageValue\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"storage-binary-to-storage-value-properties\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"storage-binary\",\n" +
                                "          \"value\": {\n" +
                                "            \"path\": \"/file1/file2.properties\",\n" +
                                "            \"binary\": \"aGVsbG89d29ybGQNCg==\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.storage.StorageValue\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"storage-binary-to-storage-value-semi-colon-string-list\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"storage-binary\",\n" +
                                "          \"value\": {\n" +
                                "            \"path\": \"/file1/file2.ssv\",\n" +
                                "            \"binary\": \"U2VtaUNvbG9uIDE7U2VtaUNvbG9uIDI=\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.storage.StorageValue\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"storage-binary-to-storage-value-tsv\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"storage-binary\",\n" +
                                "          \"value\": {\n" +
                                "            \"path\": \"/file.tsv\",\n" +
                                "            \"binary\": \"QXBwbGUgMQlCYW5hbmEgMg==\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.storage.StorageValue\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"storage-binary-to-storage-value-txt\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"storage-binary\",\n" +
                                "          \"value\": {\n" +
                                "            \"path\": \"/file1.file2.txt\",\n" +
                                "            \"binary\": \"SGVsbG8gV29ybGQgVGV4dCAxMjM=\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.storage.StorageValue\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"storage-value-info-list-to-text\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"storage-value-info-list\",\n" +
                                "          \"value\": [\n" +
                                "            {\n" +
                                "              \"path\": \"/path1/file2.txt\",\n" +
                                "              \"auditInfo\": {\n" +
                                "                \"createdBy\": \"user@example.com\",\n" +
                                "                \"createdTimestamp\": \"1999-12-31T12:58\",\n" +
                                "                \"modifiedBy\": \"user@example.com\",\n" +
                                "                \"modifiedTimestamp\": \"1999-12-31T12:58\"\n" +
                                "              }\n" +
                                "            }\n" +
                                "          ]\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.String\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"storage-value-to-multi-line-text-csv\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"storage-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"path\": \"/file.csv\",\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"csv-string-list\",\n" +
                                "              \"value\": \"Apple 1,Banana 2\"\n" +
                                "            }\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.text.MultiLineText\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"storage-value-to-multi-line-text-environment\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"storage-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"path\": \"/EnvironmentContext.env\",\n" +
                                "            \"value\": \"charset=UTF-8\\ncurrency=AUD\\nindentation=\\\"  \\\"\\nlineEnding=NL\\nlocale=en-AU\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.text.MultiLineText\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"storage-value-to-multi-line-text-expression\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"storage-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"path\": \"/formula.expression.txt\",\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"value-expression\",\n" +
                                "              \"value\": \"Expression String Value\"\n" +
                                "            },\n" +
                                "            \"contentType\": \"text/expression\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.text.MultiLineText\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"storage-value-to-multi-line-text-json\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"storage-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"path\": \"/file1/file2.json\",\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"json\",\n" +
                                "              \"value\": {\n" +
                                "                \"hello\": \"world\"\n" +
                                "              }\n" +
                                "            },\n" +
                                "            \"contentType\": \"application/json\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.text.MultiLineText\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"storage-value-to-multi-line-text-pipe-string-list\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"storage-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"path\": \"/file1/file2.psv\",\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"pipe-string-list\",\n" +
                                "              \"value\": \"Pipe 1|Pipe 2\"\n" +
                                "            }\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.text.MultiLineText\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"storage-value-to-multi-line-text-properties\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"properties\",\n" +
                                "          \"value\": {\n" +
                                "            \"hello\": \"world\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.text.MultiLineText\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"storage-value-to-multi-line-text-semi-colon-string-list\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"storage-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"path\": \"/file1/file2.ssv\",\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"semi-colon-string-list\",\n" +
                                "              \"value\": \"SemiColon 1;SemiColon 2\"\n" +
                                "            }\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.text.MultiLineText\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"storage-value-to-multi-line-text-tsv\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"storage-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"path\": \"/file.tsv\",\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"tsv-string-list\",\n" +
                                "              \"value\": \"Apple 1\\tBanana 2\"\n" +
                                "            }\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.text.MultiLineText\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"storage-value-to-multi-line-text-txt\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"storage-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"path\": \"/file1.file2.txt\",\n" +
                                "            \"value\": \"Hello World Text 123\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.text.MultiLineText\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"storage-value-to-storage-binary-binary\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"storage-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"path\": \"/file.bin\",\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"binary\",\n" +
                                "              \"value\": \"SGVsbG8gV29ybGQgQmluYXJ5\"\n" +
                                "            }\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.storage.StorageBinary\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"storage-value-to-storage-binary-csv\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"storage-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"path\": \"/file.csv\",\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"csv-string-list\",\n" +
                                "              \"value\": \"Apple 1,Banana 2\"\n" +
                                "            }\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.storage.StorageBinary\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"storage-value-to-storage-binary-environment\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"storage-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"path\": \"/EnvironmentContext.env\",\n" +
                                "            \"value\": \"charset=UTF-8\\ncurrency=AUD\\nindentation=\\\"  \\\"\\nlineEnding=NL\\nlocale=en-AU\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.storage.StorageBinary\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"storage-value-to-storage-binary-expression\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"storage-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"path\": \"/formula.expression.txt\",\n" +
                                "            \"value\": \"1+2\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.storage.StorageBinary\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"storage-value-to-storage-binary-json\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"storage-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"path\": \"/file1/file2.json\",\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"json\",\n" +
                                "              \"value\": {\n" +
                                "                \"hello\": \"world\"\n" +
                                "              }\n" +
                                "            },\n" +
                                "            \"contentType\": \"application/json\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.storage.StorageBinary\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"storage-value-to-storage-binary-pipe-string-list\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"storage-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"path\": \"/file1/file2.psv\",\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"pipe-string-list\",\n" +
                                "              \"value\": \"Pipe 1|Pipe 2\"\n" +
                                "            }\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.storage.StorageBinary\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"storage-value-to-storage-binary-properties\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"storage-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"path\": \"/file1/file2.properties\",\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"properties\",\n" +
                                "              \"value\": {\n" +
                                "                \"hello\": \"world\"\n" +
                                "              }\n" +
                                "            }\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.storage.StorageBinary\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"storage-value-to-storage-binary-semi-colon-string-list\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"storage-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"path\": \"/file1/file2.ssv\",\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"semi-colon-string-list\",\n" +
                                "              \"value\": \"SemiColon 1;SemiColon 2\"\n" +
                                "            }\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.storage.StorageBinary\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"storage-value-to-storage-binary-tsv\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"storage-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"path\": \"/file.tsv\",\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"tsv-string-list\",\n" +
                                "              \"value\": \"Apple 1\\tBanana 2\"\n" +
                                "            }\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.storage.StorageBinary\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"storage-value-to-storage-binary-txt\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"storage-value\",\n" +
                                "          \"value\": {\n" +
                                "            \"path\": \"/file1.file2.txt\",\n" +
                                "            \"value\": \"Hello World Text 123\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.storage.StorageBinary\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"style\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"text-style\",\n" +
                                "          \"value\": \"color: black\"\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.tree.text.TextStyle\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"spreadsheet-cell\",\n" +
                                "          \"value\": {\n" +
                                "            \"A1\": {\n" +
                                "              \"formula\": \"\",\n" +
                                "              \"style\": \"color: black\"\n" +
                                "            }\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.tree.text.TextStyle\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"properties\",\n" +
                                "          \"value\": {\n" +
                                "            \"color\": \"black\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.tree.text.TextStyle\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"color=black\\r\\n\",\n" +
                                "        \"type\": \"walkingkooka.tree.text.TextStyle\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"black SOLID 1px\",\n" +
                                "        \"type\": \"walkingkooka.tree.text.Border\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"1px\",\n" +
                                "        \"type\": \"walkingkooka.tree.text.Margin\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"1px\",\n" +
                                "        \"type\": \"walkingkooka.tree.text.Padding\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"Text123\",\n" +
                                "        \"type\": \"walkingkooka.spreadsheet.format.SpreadsheetText\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"color: black\",\n" +
                                "        \"type\": \"walkingkooka.tree.text.TextStyle\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"background-color\",\n" +
                                "        \"type\": \"walkingkooka.tree.text.TextStylePropertyName\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"template\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"template-value-name\",\n" +
                                "          \"value\": \"TemplateValue123\"\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.template.TemplateValueName\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"text\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"character\",\n" +
                                "          \"value\": \"A\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.String\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"Text123\",\n" +
                                "        \"type\": \"java.lang.String\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"absolute-url\",\n" +
                                "          \"value\": \"https://example.com/123\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.String\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"spreadsheet-formula\",\n" +
                                "          \"value\": {\n" +
                                "            \"text\": \"=1+2+3\",\n" +
                                "            \"valueType\": \"Text\"\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.String\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"character\",\n" +
                                "          \"value\": \"Z\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Character\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"character\",\n" +
                                "          \"value\": \"Z\"\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.String\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"Z\",\n" +
                                "        \"type\": \"java.lang.Character\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"Z\",\n" +
                                "        \"type\": \"java.lang.String\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"UTF-8\",\n" +
                                "        \"type\": \"java.nio.charset.Charset\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"  \",\n" +
                                "        \"type\": \"walkingkooka.text.Indentation\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"    \",\n" +
                                "        \"type\": \"walkingkooka.text.Indentation\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"indentation\",\n" +
                                "          \"value\": \"  \"\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.text.Indentation\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"\\r\\n\",\n" +
                                "        \"type\": \"walkingkooka.text.LineEnding\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"crnl\",\n" +
                                "        \"type\": \"walkingkooka.text.LineEnding\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"text-node\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": \"https://example.com/123\",\n" +
                                "        \"type\": \"java.lang.String\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"https://example.com/123\",\n" +
                                "        \"type\": \"walkingkooka.tree.text.Hyperlink\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"https://example.com/123\",\n" +
                                "        \"type\": \"walkingkooka.tree.text.Image\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"text-style-node\",\n" +
                                "          \"value\": {\n" +
                                "            \"styles\": {\n" +
                                "              \"color\": \"black\"\n" +
                                "            },\n" +
                                "            \"children\": [\n" +
                                "              {\n" +
                                "                \"type\": \"text\",\n" +
                                "                \"value\": \"Text123\"\n" +
                                "              }\n" +
                                "            ]\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.tree.text.Styleable\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"text-style\",\n" +
                                "          \"value\": \"color: black\"\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.tree.text.Styleable\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"character\",\n" +
                                "          \"value\": \"A\"\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.tree.text.TextNode\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"Text123\",\n" +
                                "        \"type\": \"walkingkooka.tree.text.TextNode\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"text\",\n" +
                                "          \"value\": \"Text123\"\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.tree.text.TextNode\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"text-to-boolean-list\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": \"TRUE, FALSE, true\",\n" +
                                "        \"type\": \"walkingkooka.collect.list.BooleanList\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"text-to-color\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": \"#123456\",\n" +
                                "        \"type\": \"walkingkooka.color.Color\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"text-to-csv-string-list\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": \"Apple 1,Banana 2\",\n" +
                                "        \"type\": \"walkingkooka.collect.list.CsvStringList\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"text-to-date-list\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": \"1999/12/31\",\n" +
                                "        \"type\": \"walkingkooka.datetime.LocalDateList\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"text-to-date-time-list\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": \"1999/12/31 12:58\",\n" +
                                "        \"type\": \"walkingkooka.datetime.LocalDateTimeList\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"text-to-environment\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": \"currency=AUD\",\n" +
                                "        \"type\": \"walkingkooka.environment.Environment\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"text-to-environment-value-name\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": \"currency\",\n" +
                                "        \"type\": \"walkingkooka.environment.EnvironmentValueName\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"text-to-line-ending\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": \"\",\n" +
                                "        \"type\": \"walkingkooka.text.LineEnding\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"\\n\",\n" +
                                "        \"type\": \"walkingkooka.text.LineEnding\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"\\r\",\n" +
                                "        \"type\": \"walkingkooka.text.LineEnding\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"\\r\\n\",\n" +
                                "        \"type\": \"walkingkooka.text.LineEnding\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"CR\",\n" +
                                "        \"type\": \"walkingkooka.text.LineEnding\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"CRLF\",\n" +
                                "        \"type\": \"walkingkooka.text.LineEnding\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"LF\",\n" +
                                "        \"type\": \"walkingkooka.text.LineEnding\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"NL\",\n" +
                                "        \"type\": \"walkingkooka.text.LineEnding\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"text-to-number-list\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": \"1, 22, 333.5\",\n" +
                                "        \"type\": \"walkingkooka.math.NumberList\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"text-to-path\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": \"/tmp/File1.txt\",\n" +
                                "        \"type\": \"java.nio.file.Path\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"text-to-pipe-string-list\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": \"Pipe 1|Pipe 2\",\n" +
                                "        \"type\": \"walkingkooka.collect.list.PipeStringList\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"text-to-semi-colon-string-list\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": \"SemiColon 1;SemiColon 2\",\n" +
                                "        \"type\": \"walkingkooka.collect.list.SemiColonStringList\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"text-to-storage-path\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": \"/path1/file2.txt\",\n" +
                                "        \"type\": \"walkingkooka.storage.StoragePath\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"text-to-string-list\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": \"Apple 1, Banana 2\",\n" +
                                "        \"type\": \"walkingkooka.collect.list.StringList\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"text-to-time-list\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": \"12:58:59\",\n" +
                                "        \"type\": \"walkingkooka.datetime.LocalTimeList\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"text-to-tsv-string-list\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": \"Apple 1\\tBanana 2\",\n" +
                                "        \"type\": \"walkingkooka.collect.list.TsvStringList\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"to-color-properties\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": \"hello=BLACK\\r\\n\",\n" +
                                "        \"type\": \"walkingkooka.color.ColorProperties\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  },\n",
                                "  {\n" +
                                "    \"name\": \"value\",\n" +
                                "    \"values\": [\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"spreadsheet-error\",\n" +
                                "          \"value\": {\n" +
                                "            \"kind\": \"NAME\",\n" +
                                "            \"message\": \"Cell not found: \\\"A1\\\"\",\n" +
                                "            \"value\": {\n" +
                                "              \"type\": \"spreadsheet-cell-reference\",\n" +
                                "              \"value\": \"A1\"\n" +
                                "            }\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.spreadsheet.value.SpreadsheetError\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"type\": \"walkingkooka.tree.expression.ExpressionNumber\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"type\": \"java.lang.Byte\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"type\": \"java.lang.Short\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"type\": \"java.lang.Integer\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"type\": \"java.lang.Long\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"type\": \"java.lang.Float\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"type\": \"java.lang.Double\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"type\": \"java.math.BigInteger\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"type\": \"java.math.BigDecimal\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"int\",\n" +
                                "          \"value\": 1\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.tree.expression.ExpressionNumber\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"int\",\n" +
                                "          \"value\": 1\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Byte\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"int\",\n" +
                                "          \"value\": 1\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Short\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"int\",\n" +
                                "          \"value\": 1\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Integer\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"int\",\n" +
                                "          \"value\": 1\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Long\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"int\",\n" +
                                "          \"value\": 1\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Float\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"int\",\n" +
                                "          \"value\": 1\n" +
                                "        },\n" +
                                "        \"type\": \"java.lang.Double\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"int\",\n" +
                                "          \"value\": 1\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigInteger\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"int\",\n" +
                                "          \"value\": 1\n" +
                                "        },\n" +
                                "        \"type\": \"java.math.BigDecimal\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": 1,\n" +
                                "        \"type\": \"walkingkooka.tree.expression.ExpressionNumber\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": 1,\n" +
                                "        \"type\": \"java.lang.Byte\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": 1,\n" +
                                "        \"type\": \"java.lang.Short\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": 1,\n" +
                                "        \"type\": \"java.lang.Integer\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": 1,\n" +
                                "        \"type\": \"java.lang.Long\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": 1,\n" +
                                "        \"type\": \"java.lang.Float\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": 1,\n" +
                                "        \"type\": \"java.lang.Double\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": 1,\n" +
                                "        \"type\": \"java.math.BigInteger\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": 1,\n" +
                                "        \"type\": \"java.math.BigDecimal\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": \"\\n\",\n" +
                                "        \"type\": \"walkingkooka.text.LineEnding\"\n" +
                                "      },\n" +
                                "      {\n" +
                                "        \"value\": {\n" +
                                "          \"type\": \"spreadsheet-cell\",\n" +
                                "          \"value\": {\n" +
                                "            \"A1\": {\n" +
                                "              \"formula\": {\n" +
                                "                \"text\": \"=1+2+3\",\n" +
                                "                \"valueType\": \"Text\"\n" +
                                "              },\n" +
                                "              \"currencyExchangeRater\": \"test-currency-exchange-rater\",\n" +
                                "              \"dateTimeSymbols\": {\n" +
                                "                \"ampms\": [\n" +
                                "                  \"am\",\n" +
                                "                  \"pm\"\n" +
                                "                ],\n" +
                                "                \"monthNames\": [\n" +
                                "                  \"January\",\n" +
                                "                  \"February\",\n" +
                                "                  \"March\",\n" +
                                "                  \"April\",\n" +
                                "                  \"May\",\n" +
                                "                  \"June\",\n" +
                                "                  \"July\",\n" +
                                "                  \"August\",\n" +
                                "                  \"September\",\n" +
                                "                  \"October\",\n" +
                                "                  \"November\",\n" +
                                "                  \"December\"\n" +
                                "                ],\n" +
                                "                \"monthNameAbbreviations\": [\n" +
                                "                  \"Jan.\",\n" +
                                "                  \"Feb.\",\n" +
                                "                  \"Mar.\",\n" +
                                "                  \"Apr.\",\n" +
                                "                  \"May\",\n" +
                                "                  \"Jun.\",\n" +
                                "                  \"Jul.\",\n" +
                                "                  \"Aug.\",\n" +
                                "                  \"Sep.\",\n" +
                                "                  \"Oct.\",\n" +
                                "                  \"Nov.\",\n" +
                                "                  \"Dec.\"\n" +
                                "                ],\n" +
                                "                \"weekDayNames\": [\n" +
                                "                  \"Sunday\",\n" +
                                "                  \"Monday\",\n" +
                                "                  \"Tuesday\",\n" +
                                "                  \"Wednesday\",\n" +
                                "                  \"Thursday\",\n" +
                                "                  \"Friday\",\n" +
                                "                  \"Saturday\"\n" +
                                "                ],\n" +
                                "                \"weekDayNameAbbreviations\": [\n" +
                                "                  \"Sun.\",\n" +
                                "                  \"Mon.\",\n" +
                                "                  \"Tue.\",\n" +
                                "                  \"Wed.\",\n" +
                                "                  \"Thu.\",\n" +
                                "                  \"Fri.\",\n" +
                                "                  \"Sat.\"\n" +
                                "                ]\n" +
                                "              },\n" +
                                "              \"decimalNumberSymbols\": {\n" +
                                "                \"negativeSign\": \"-\",\n" +
                                "                \"positiveSign\": \"+\",\n" +
                                "                \"zeroDigit\": \"0\",\n" +
                                "                \"currencySymbol\": \"$\",\n" +
                                "                \"decimalSeparator\": \".\",\n" +
                                "                \"exponentSymbol\": \"e\",\n" +
                                "                \"groupSeparator\": \",\",\n" +
                                "                \"infinitySymbol\": \"∞\",\n" +
                                "                \"monetaryDecimalSeparator\": \".\",\n" +
                                "                \"nanSymbol\": \"NaN\",\n" +
                                "                \"percentSymbol\": \"%\",\n" +
                                "                \"permillSymbol\": \"‰\"\n" +
                                "              },\n" +
                                "              \"formatter\": \"test-formatter\",\n" +
                                "              \"locale\": \"en-AU\",\n" +
                                "              \"parser\": \"test-parser\",\n" +
                                "              \"style\": \"color: black\",\n" +
                                "              \"validator\": \"test-validator\"\n" +
                                "            }\n" +
                                "          }\n" +
                                "        },\n" +
                                "        \"type\": \"walkingkooka.validation.ValueType\"\n" +
                                "      }\n" +
                                "    ]\n" +
                                "  }\n" +
                                "]"
                       )
                    ).setContentLength()
            )
        );
    }

    @Test
    public void testConverterVerifyPostWithFormattingConverter() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/metadata/formattingConverter/verify",
            NO_HEADERS_TRANSACTION_ID,
            JSON_NODE_MARSHALL_CONTEXT.marshall(
                SPREADSHEET_METADATA.getOrFail(
                    SpreadsheetMetadataPropertyName.FORMATTING_CONVERTER
                )
            ).toString(),
            this.response(
                HttpStatusCode.OK.status(),
                HttpEntity.EMPTY.setContentType(HATEOS_CONTENT_TYPE)
                    .setHeader(
                        HateosResourceMappings.X_CONTENT_TYPE_NAME,
                        Lists.of(
                            MissingConverterSet.class.getSimpleName()
                        )
                    ).setBodyText("[]")
                    .setContentLength()
            )
        );
    }

    @Test
    public void testConverterVerifyPostWithFormulaConverter() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/metadata/formulaConverter/verify",
            NO_HEADERS_TRANSACTION_ID,
            JSON_NODE_MARSHALL_CONTEXT.marshall(
                SPREADSHEET_METADATA.getOrFail(
                    SpreadsheetMetadataPropertyName.FORMULA_CONVERTER
                )
            ).toString(),
            this.response(
                HttpStatusCode.OK.status(),
                HttpEntity.EMPTY.setContentType(HATEOS_CONTENT_TYPE)
                    .setHeader(
                        HateosResourceMappings.X_CONTENT_TYPE_NAME,
                        Lists.of(
                            MissingConverterSet.class.getSimpleName()
                        )
                    ).setBodyText("[]")
                    .setContentLength()
            )
        );
    }

    @Test
    public void testConverterVerifyPostWithQueryConverter() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/metadata/queryConverter/verify",
            NO_HEADERS_TRANSACTION_ID,
            JSON_NODE_MARSHALL_CONTEXT.marshall(
                SPREADSHEET_METADATA.getOrFail(
                    SpreadsheetMetadataPropertyName.QUERY_CONVERTER
                )
            ).toString(),
            this.response(
                HttpStatusCode.OK.status(),
                HttpEntity.EMPTY.setContentType(HATEOS_CONTENT_TYPE)
                    .setHeader(
                        HateosResourceMappings.X_CONTENT_TYPE_NAME,
                        Lists.of(
                            MissingConverterSet.class.getSimpleName()
                        )
                    ).setBodyText("[]")
                    .setContentLength()
            )
        );
    }

    @Test
    public void testConverterVerifyPostWithSortConverter() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/metadata/sortConverter/verify",
            NO_HEADERS_TRANSACTION_ID,
            JSON_NODE_MARSHALL_CONTEXT.marshall(
                SPREADSHEET_METADATA.getOrFail(
                    SpreadsheetMetadataPropertyName.SORT_CONVERTER
                )
            ).toString(),
            this.response(
                HttpStatusCode.OK.status(),
                HttpEntity.EMPTY.setContentType(HATEOS_CONTENT_TYPE)
                    .setHeader(
                        HateosResourceMappings.X_CONTENT_TYPE_NAME,
                        Lists.of(
                            MissingConverterSet.class.getSimpleName()
                        )
                    ).setBodyText("[]")
                    .setContentLength()
            )
        );
    }

    @Test
    public void testConverterVerifyPostWithScriptingConverter() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/metadata/scriptingConverter/verify",
            NO_HEADERS_TRANSACTION_ID,
            JSON_NODE_MARSHALL_CONTEXT.marshall(
                SPREADSHEET_METADATA.getOrFail(
                    SpreadsheetMetadataPropertyName.SCRIPTING_CONVERTER
                )
            ).toString(),
            this.response(
                HttpStatusCode.OK.status(),
                HttpEntity.EMPTY.setContentType(HATEOS_CONTENT_TYPE)
                    .setHeader(
                        HateosResourceMappings.X_CONTENT_TYPE_NAME,
                        Lists.of(
                            MissingConverterSet.class.getSimpleName()
                        )
                    ).setBodyText("[]")
                    .setContentLength()
            )
        );
    }

    @Test
    public void testConverterVerifyPostWithValidationConverter() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/metadata/validationConverter/verify",
            NO_HEADERS_TRANSACTION_ID,
            JSON_NODE_MARSHALL_CONTEXT.marshall(
                SPREADSHEET_METADATA.getOrFail(
                    SpreadsheetMetadataPropertyName.VALIDATION_CONVERTER
                )
            ).toString(),
            this.response(
                HttpStatusCode.OK.status(),
                HttpEntity.EMPTY.setContentType(HATEOS_CONTENT_TYPE)
                    .setHeader(
                        HateosResourceMappings.X_CONTENT_TYPE_NAME,
                        Lists.of(
                            MissingConverterSet.class.getSimpleName()
                        )
                    ).setBodyText("[]")
                    .setContentLength()
            )
        );
    }

    // Currency.........................................................................................................

    @Test
    public void testCurrencyByCurrencyCodeGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.GET,
            "/api/currency/AUD",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"currencyCode\": \"AUD\",\n" +
                    "  \"text\": \"Australian Dollar\"\n" +
                    "}",
                CurrencyHateosResource.class.getSimpleName()
            )
        );
    }

    @Test
    public void testCurrencyListGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.GET,
            "/api/currency/*?offset=1&count=3",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "[\n" +
                    "  {\n" +
                    "    \"currencyCode\": \"AED\",\n" +
                    "    \"text\": \"United Arab Emirates Dirham\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"currencyCode\": \"AFA\",\n" +
                    "    \"text\": \"Afghan Afghani (1927–2002)\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"currencyCode\": \"AFN\",\n" +
                    "    \"text\": \"Afghan Afghani\"\n" +
                    "  }\n" +
                    "]",
                CurrencyHateosResourceSet.class.getSimpleName()
            )
        );
    }

    // currencyExchangeRaters......................................................................................................

    @Test
    public void testCurrencyExchangeRatersGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/currencyExchangeRater",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "[\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/CurrencyExchangeRater/empty empty\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/CurrencyExchangeRater/properties properties\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/CurrencyExchangeRater/storage-properties storage-properties\"\n" +
                    "]",
                CurrencyExchangeRaterInfoSet.class.getSimpleName()
            )
        );
    }

    @Test
    public void testCurrencyExchangeRatersWithNameGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/currencyExchangeRater/empty",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "\"https://github.com/mP1/walkingkooka-spreadsheet/CurrencyExchangeRater/empty empty\"",
                CurrencyExchangeRaterInfo.class.getSimpleName()
            )
        );
    }

    @Test
    public void testCurrencyExchangeRatersWithNameUnknownGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/currencyExchangeRater/unknown",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.NO_CONTENT.status(),
                CurrencyExchangeRaterInfo.class.getSimpleName()
            )
        );
    }
    
    // DateTimeSymbols..................................................................................................

    @Test
    public void testDateTimeSymbolsByLocaleGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.GET,
            "/api/dateTimeSymbols/en-AU",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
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
                    "}",
                DateTimeSymbolsHateosResource.class.getSimpleName()
            )
        );
    }

    @Test
    public void testDateTimeSymbolsFindByLocaleStartsWith() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.GET,
            "/api/dateTimeSymbols/*/localeStartsWith/English?offset=7&count=1",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "[\n" +
                    "  {\n" +
                    "    \"locale\": \"en-AU\",\n" +
                    "    \"text\": \"English (Australia)\",\n" +
                    "    \"dateTimeSymbols\": {\n" +
                    "      \"ampms\": [\n" +
                    "        \"am\",\n" +
                    "        \"pm\"\n" +
                    "      ],\n" +
                    "      \"monthNames\": [\n" +
                    "        \"January\",\n" +
                    "        \"February\",\n" +
                    "        \"March\",\n" +
                    "        \"April\",\n" +
                    "        \"May\",\n" +
                    "        \"June\",\n" +
                    "        \"July\",\n" +
                    "        \"August\",\n" +
                    "        \"September\",\n" +
                    "        \"October\",\n" +
                    "        \"November\",\n" +
                    "        \"December\"\n" +
                    "      ],\n" +
                    "      \"monthNameAbbreviations\": [\n" +
                    "        \"Jan.\",\n" +
                    "        \"Feb.\",\n" +
                    "        \"Mar.\",\n" +
                    "        \"Apr.\",\n" +
                    "        \"May\",\n" +
                    "        \"Jun.\",\n" +
                    "        \"Jul.\",\n" +
                    "        \"Aug.\",\n" +
                    "        \"Sep.\",\n" +
                    "        \"Oct.\",\n" +
                    "        \"Nov.\",\n" +
                    "        \"Dec.\"\n" +
                    "      ],\n" +
                    "      \"weekDayNames\": [\n" +
                    "        \"Sunday\",\n" +
                    "        \"Monday\",\n" +
                    "        \"Tuesday\",\n" +
                    "        \"Wednesday\",\n" +
                    "        \"Thursday\",\n" +
                    "        \"Friday\",\n" +
                    "        \"Saturday\"\n" +
                    "      ],\n" +
                    "      \"weekDayNameAbbreviations\": [\n" +
                    "        \"Sun.\",\n" +
                    "        \"Mon.\",\n" +
                    "        \"Tue.\",\n" +
                    "        \"Wed.\",\n" +
                    "        \"Thu.\",\n" +
                    "        \"Fri.\",\n" +
                    "        \"Sat.\"\n" +
                    "      ]\n" +
                    "    }\n" +
                    "  }\n" +
                    "]",
                DateTimeSymbolsHateosResourceSet.class.getSimpleName()
            )
        );
    }

    @Test
    public void testDateTimeSymbolsFindByLocaleStartsWithUnknown() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.GET,
            "/api/dateTimeSymbols/*/localeStartsWith/ZZZ",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "[]",
                DateTimeSymbolsHateosResourceSet.class.getSimpleName()
            )
        );
    }

    // DateTimeSymbols..................................................................................................

    @Test
    public void testDecimalNumberSymbolsByLocaleGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.GET,
            "/api/decimalNumberSymbols/en-AU",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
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
                    "}",
                DecimalNumberSymbolsHateosResource.class.getSimpleName()
            )
        );
    }

    @Test
    public void testDecimalNumberSymbolsFindByLocaleStartsWith() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.GET,
            "/api/decimalNumberSymbols/*/localeStartsWith/English?offset=7&count=1",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "[\n" +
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
                    "  }\n" +
                    "]",
                DecimalNumberSymbolsHateosResourceSet.class.getSimpleName()
            )
        );
    }

    @Test
    public void testDecimalNumberSymbolsFindByLocaleStartsWithUnknown() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.GET,
            "/api/decimalNumberSymbols/*/localeStartsWith/ZZZ",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "[]",
                DecimalNumberSymbolsHateosResourceSet.class.getSimpleName()
            )
        );
    }

    // exporters........................................................................................................

    @Test
    public void testExportersGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/exporter",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "[\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetExporter/collection collection\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetExporter/empty empty\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetExporter/json json\"\n" +
                    "]",
                SpreadsheetExporterInfoSet.class.getSimpleName()
            )
        );
    }

    @Test
    public void testExportersWithNameGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/exporter/json",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "\"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetExporter/json json\"",
                SpreadsheetExporterInfo.class.getSimpleName()
            )
        );
    }

    @Test
    public void testExportersWithNameUnknownGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/exporter/unknown",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.NO_CONTENT.status(),
                SpreadsheetExporterInfo.class.getSimpleName()
            )
        );
    }

    // expression-function.............................................................................................

    @Test
    public void testExpressionFunctionGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/function",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "[\n" +
                    "  \"@https://example.com/expression-function-1 ExpressionFunction1\",\n" +
                    "  \"@https://example.com/expression-function-2 ExpressionFunction2\"\n" +
                    "]",
                ExpressionFunctionInfoSet.class.getSimpleName()
            )
        );
    }

    @Test
    public void testExpressionFunctionByNameGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.GET,
            "/api/function/ExpressionFunction1",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "\"@https://example.com/expression-function-1 ExpressionFunction1\"",
                ExpressionFunctionInfo.class.getSimpleName()
            )
        );
    }

    @Test
    public void testExpressionFunctionByNameNotFoundGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.GET,
            "/api/function/UnknownFunctionName",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.NO_CONTENT.status(),
                ExpressionFunctionInfo.class.getSimpleName()
            )
        );
    }

    // formatters.......................................................................................................

    @Test
    public void testFormattersGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/formatter",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "[\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/accounting accounting\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/automatic automatic\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/badge-error badge-error\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/collection collection\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/currency currency\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/date date\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/date-time date-time\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/default-text default-text\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/expression expression\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/full-date full-date\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/full-date-time full-date-time\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/full-time full-time\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/general general\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/hyperlinking hyperlinking\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/long-date long-date\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/long-date-time long-date-time\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/long-time long-time\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/medium-date medium-date\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/medium-date-time medium-date-time\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/medium-time medium-time\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/number number\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/percent percent\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/scientific scientific\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/short-date short-date\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/short-date-time short-date-time\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/short-time short-time\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/text text\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/time time\"\n" +
                    "]",
                SpreadsheetFormatterInfoSet.class.getSimpleName()
            )
        );
    }

    @Test
    public void testFormatterByNameGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/formatter/date",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "\"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/date date\"",
                SpreadsheetFormatterInfo.class.getSimpleName()
            )
        );
    }

    @Test
    public void testFormatterByNameNotFoundGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/formatter/unknown-formatter-404",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.NO_CONTENT.status(),
                SpreadsheetFormatterInfo.class.getSimpleName()
            )
        );
    }

    @Test
    public void testFormatterCellEditGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/cell/A1/formatter-edit/date%20yyyy/mm/ddd",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"selector\": \"date yyyy/mm/ddd\",\n" +
                    "  \"tokens\": [\n" +
                    "    {\n" +
                    "      \"label\": \"yyyy\",\n" +
                    "      \"text\": \"yyyy\",\n" +
                    "      \"alternatives\": [\n" +
                    "        {\n" +
                    "          \"label\": \"yy\",\n" +
                    "          \"text\": \"yy\"\n" +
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
                    "      \"label\": \"ddd\",\n" +
                    "      \"text\": \"ddd\",\n" +
                    "      \"alternatives\": [\n" +
                    "        {\n" +
                    "          \"label\": \"d\",\n" +
                    "          \"text\": \"d\"\n" +
                    "        },\n" +
                    "        {\n" +
                    "          \"label\": \"dd\",\n" +
                    "          \"text\": \"dd\"\n" +
                    "        },\n" +
                    "        {\n" +
                    "          \"label\": \"dddd\",\n" +
                    "          \"text\": \"dddd\"\n" +
                    "        }\n" +
                    "      ]\n" +
                    "    }\n" +
                    "  ],\n" +
                    "  \"next\": {\n" +
                    "    \"alternatives\": [\n" +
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
                    "      },\n" +
                    "      {\n" +
                    "        \"label\": \"yy\",\n" +
                    "        \"text\": \"yy\"\n" +
                    "      },\n" +
                    "      {\n" +
                    "        \"label\": \"yyyy\",\n" +
                    "        \"text\": \"yyyy\"\n" +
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
                    "      \"selector\": \"date yyyy/mm/ddd\",\n" +
                    "      \"value\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"1999/12/Fri.\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  ]\n" +
                    "}",
                SpreadsheetFormatterSelectorEdit.class.getSimpleName()
            )
        );
    }

    @Test
    public void testFormatterMetadataEditGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/metadata/dateTimeFormatter/edit/date%20yyyy/mm/ddd",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"selector\": \"date yyyy/mm/ddd\",\n" +
                    "  \"tokens\": [\n" +
                    "    {\n" +
                    "      \"label\": \"yyyy\",\n" +
                    "      \"text\": \"yyyy\",\n" +
                    "      \"alternatives\": [\n" +
                    "        {\n" +
                    "          \"label\": \"yy\",\n" +
                    "          \"text\": \"yy\"\n" +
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
                    "      \"label\": \"ddd\",\n" +
                    "      \"text\": \"ddd\",\n" +
                    "      \"alternatives\": [\n" +
                    "        {\n" +
                    "          \"label\": \"d\",\n" +
                    "          \"text\": \"d\"\n" +
                    "        },\n" +
                    "        {\n" +
                    "          \"label\": \"dd\",\n" +
                    "          \"text\": \"dd\"\n" +
                    "        },\n" +
                    "        {\n" +
                    "          \"label\": \"dddd\",\n" +
                    "          \"text\": \"dddd\"\n" +
                    "        }\n" +
                    "      ]\n" +
                    "    }\n" +
                    "  ],\n" +
                    "  \"next\": {\n" +
                    "    \"alternatives\": [\n" +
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
                    "      },\n" +
                    "      {\n" +
                    "        \"label\": \"yy\",\n" +
                    "        \"text\": \"yy\"\n" +
                    "      },\n" +
                    "      {\n" +
                    "        \"label\": \"yyyy\",\n" +
                    "        \"text\": \"yyyy\"\n" +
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
                    "      \"selector\": \"date yyyy/mm/ddd\",\n" +
                    "      \"value\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"1999/12/Fri.\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  ]\n" +
                    "}",
                SpreadsheetFormatterSelectorEdit.class.getSimpleName()
            )
        );
    }

    @Test
    public void testFormatterCellMenuGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/cell/A1/formatter-menu",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "[\n" +
                    "  {\n" +
                    "    \"label\": \"Accounting\",\n" +
                    "    \"selector\": \"accounting\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"Currency\",\n" +
                    "    \"selector\": \"currency\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"Short\",\n" +
                    "    \"selector\": \"date d/m/yy\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"Medium\",\n" +
                    "    \"selector\": \"date d mmm yyyy\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"Long\",\n" +
                    "    \"selector\": \"date d mmmm yyyy\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"Full\",\n" +
                    "    \"selector\": \"date dddd, d mmmm yyyy\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"Short\",\n" +
                    "    \"selector\": \"date-time d/m/yy, h:mm AM/PM\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"Medium\",\n" +
                    "    \"selector\": \"date-time d mmm yyyy, h:mm:ss AM/PM\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"Long\",\n" +
                    "    \"selector\": \"date-time d mmmm yyyy \\\\a\\\\t h:mm:ss AM/PM\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"Full\",\n" +
                    "    \"selector\": \"date-time dddd, d mmmm yyyy \\\\a\\\\t h:mm:ss AM/PM\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"Default\",\n" +
                    "    \"selector\": \"default-text @\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"Full Date\",\n" +
                    "    \"selector\": \"full-date\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"Full Date Time\",\n" +
                    "    \"selector\": \"full-date-time\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"Full Time\",\n" +
                    "    \"selector\": \"full-time\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"General\",\n" +
                    "    \"selector\": \"general\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"Long Date\",\n" +
                    "    \"selector\": \"long-date\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"Long Date Time\",\n" +
                    "    \"selector\": \"long-date-time\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"Long Time\",\n" +
                    "    \"selector\": \"long-time\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"Medium Date\",\n" +
                    "    \"selector\": \"medium-date\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"Medium Date Time\",\n" +
                    "    \"selector\": \"medium-date-time\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"Medium Time\",\n" +
                    "    \"selector\": \"medium-time\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"Number\",\n" +
                    "    \"selector\": \"number #,##0.###\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"Integer\",\n" +
                    "    \"selector\": \"number #,##0\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"Percent\",\n" +
                    "    \"selector\": \"number #,##0%\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"Currency\",\n" +
                    "    \"selector\": \"number $#,##0.00\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"Percent\",\n" +
                    "    \"selector\": \"percent\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"Scientific\",\n" +
                    "    \"selector\": \"scientific\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"Short Date\",\n" +
                    "    \"selector\": \"short-date\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"Short Date Time\",\n" +
                    "    \"selector\": \"short-date-time\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"Short Time\",\n" +
                    "    \"selector\": \"short-time\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"Default\",\n" +
                    "    \"selector\": \"text @\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"Short\",\n" +
                    "    \"selector\": \"time h:mm AM/PM\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"label\": \"Long\",\n" +
                    "    \"selector\": \"time h:mm:ss AM/PM\"\n" +
                    "  }\n" +
                    "]",
                SpreadsheetFormatterMenuList.class.getSimpleName()
            )
        );
    }

    // formHandlers.....................................................................................................

    @Test
    public void testFormHandlersGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/formHandler",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "[\n" +
                    "  \"https://github.com/mP1/walkingkooka-validation/FormHandler/basic basic\"\n" +
                    "]",
                FormHandlerInfoSet.class.getSimpleName()
            )
        );
    }

    @Test
    public void testFormHandlersWithNameGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/formHandler/basic",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "\"https://github.com/mP1/walkingkooka-validation/FormHandler/basic basic\"",
                FormHandlerInfo.class.getSimpleName()
            )
        );
    }

    @Test
    public void testFormHandlersWithNameUnknown() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/formHandler/unknown",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.NO_CONTENT.status(),
                FormHandlerInfo.class.getSimpleName()
            )
        );
    }

    // form.............................................................................................................

    @Test
    public void testFormLoadsWithOffsetAndCount() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        final Form<SpreadsheetValidationReference> form1 = SpreadsheetForms.form(FormName.with("Form1"))
            .setFields(
                Lists.of(
                    SpreadsheetForms.field(SpreadsheetSelection.A1)
                        .setLabel("FieldLabel1")
                )
            );

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/form/Form1",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setForms(
                    Sets.of(form1)
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                this.toJson(
                    SpreadsheetDelta.EMPTY.setForms(
                        Sets.of(form1)
                    ).setDeletedCells(
                        Sets.of(SpreadsheetSelection.A1)
                    ).setColumnWidths(
                        Maps.of(
                            SpreadsheetSelection.parseColumn("A"),
                            100.0
                        )
                    ).setRowHeights(
                        Maps.of(
                            SpreadsheetSelection.parseRow("1"),
                            50.0
                        )
                    ).setColumnCount(
                        OptionalInt.of(0)
                    ).setRowCount(
                        OptionalInt.of(0)
                    )
                ),
                SpreadsheetDelta.class.getSimpleName()
            )
        );

        final Form<SpreadsheetValidationReference> form2 = SpreadsheetForms.form(FormName.with("Form2"))
            .setFields(
                Lists.of(
                    SpreadsheetForms.field(SpreadsheetSelection.A1)
                        .setLabel("FieldLabel2")
                )
            );

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/form/Form2",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setForms(
                    Sets.of(form2)
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                this.toJson(
                    SpreadsheetDelta.EMPTY.setForms(
                        Sets.of(form2)
                    ).setDeletedCells(
                        Sets.of(SpreadsheetSelection.A1)
                    ).setColumnWidths(
                        Maps.of(
                            SpreadsheetSelection.parseColumn("A"),
                            100.0
                        )
                    ).setRowHeights(
                        Maps.of(
                            SpreadsheetSelection.parseRow("1"),
                            50.0
                        )
                    ).setColumnCount(
                        OptionalInt.of(0)
                    ).setRowCount(
                        OptionalInt.of(0)
                    )
                ),
                SpreadsheetDelta.class.getSimpleName()
            )
        );

        final Form<SpreadsheetValidationReference> form3 = SpreadsheetForms.form(FormName.with("Form3"))
            .setFields(
                Lists.of(
                    SpreadsheetForms.field(SpreadsheetSelection.A1)
                        .setLabel("FieldLabel3")
                )
            );

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/form/Form3",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setForms(
                    Sets.of(form3)
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                this.toJson(
                    SpreadsheetDelta.EMPTY.setForms(
                        Sets.of(form3)
                    ).setDeletedCells(
                        Sets.of(SpreadsheetSelection.A1)
                    ).setColumnWidths(
                        Maps.of(
                            SpreadsheetSelection.parseColumn("A"),
                            100.0
                        )
                    ).setRowHeights(
                        Maps.of(
                            SpreadsheetSelection.parseRow("1"),
                            50.0
                        )
                    ).setColumnCount(
                        OptionalInt.of(0)
                    ).setRowCount(
                        OptionalInt.of(0)
                    )
                ),
                SpreadsheetDelta.class.getSimpleName()
            )
        );

        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/form/*?offset=1&count=2",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                this.toJson(
                    SpreadsheetDelta.EMPTY.setForms(
                        Sets.of(
                            form2,
                            form3
                        )
                    ).setColumnCount(
                        OptionalInt.of(0)
                    ).setRowCount(
                        OptionalInt.of(0)
                    )
                ),
                SpreadsheetDelta.class.getSimpleName()
            )
        );
    }

    @Test
    public void testFormSave() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        final Form<SpreadsheetValidationReference> form = SpreadsheetForms.form(FormName.with("Form1"))
            .setFields(
                Lists.of(
                    SpreadsheetForms.field(SpreadsheetSelection.A1)
                        .setLabel("FieldLabel1")
                )
            );

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/form/Form1",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setForms(
                    Sets.of(
                        form
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                this.toJson(
                    SpreadsheetDelta.EMPTY.setForms(
                        Sets.of(
                            form
                        )
                    ).setDeletedCells(
                        Sets.of(SpreadsheetSelection.A1)
                    ).setColumnWidths(
                        Maps.of(
                            SpreadsheetSelection.parseColumn("A"),
                            100.0
                        )
                    ).setRowHeights(
                        Maps.of(
                            SpreadsheetSelection.parseRow("1"),
                            50.0
                        )
                    ).setColumnCount(
                        OptionalInt.of(0)
                    ).setRowCount(
                        OptionalInt.of(0)
                    )
                ),
                SpreadsheetDelta.class.getSimpleName()
            )
        );
    }

    @Test
    public void testFormUpdate() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        final Form<SpreadsheetValidationReference> form = SpreadsheetForms.form(FormName.with("Form1"))
            .setFields(
                Lists.of(
                    SpreadsheetForms.field(SpreadsheetSelection.A1)
                        .setLabel("FieldLabel1")
                )
            );

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/form/Form1",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setForms(
                    Sets.of(
                        form
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                this.toJson(
                    SpreadsheetDelta.EMPTY.setForms(
                        Sets.of(
                            form
                        )
                    ).setDeletedCells(
                        Sets.of(SpreadsheetSelection.A1)
                    ).setColumnWidths(
                        Maps.of(
                            SpreadsheetSelection.parseColumn("A"),
                            100.0
                        )
                    ).setRowHeights(
                        Maps.of(
                            SpreadsheetSelection.parseRow("1"),
                            50.0
                        )
                    ).setColumnCount(
                        OptionalInt.of(0)
                    ).setRowCount(
                        OptionalInt.of(0)
                    )
                ),
                SpreadsheetDelta.class.getSimpleName()
            )
        );
    }

    @Test
    public void testFormLoad() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        final Form<SpreadsheetValidationReference> form = SpreadsheetForms.form(FormName.with("Form123"))
            .setFields(
                Lists.of(
                    SpreadsheetForms.field(SpreadsheetSelection.A1)
                        .setLabel("FieldLabel1")
                )
            );

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/form/Form123",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setForms(
                    Sets.of(
                        form
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                this.toJson(
                    SpreadsheetDelta.EMPTY.setForms(
                        Sets.of(
                            form
                        )
                    ).setDeletedCells(
                        Sets.of(SpreadsheetSelection.A1)
                    ).setColumnWidths(
                        Maps.of(
                            SpreadsheetSelection.parseColumn("A"),
                            100.0
                        )
                    ).setRowHeights(
                        Maps.of(
                            SpreadsheetSelection.parseRow("1"),
                            50.0
                        )
                    ).setColumnCount(
                        OptionalInt.of(0)
                    ).setRowCount(
                        OptionalInt.of(0)
                    )
                ),
                SpreadsheetDelta.class.getSimpleName()
            )
        );

        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/form/Form123",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                this.toJson(
                    SpreadsheetDelta.EMPTY.setForms(
                        Sets.of(
                            form
                        )
                    ).setColumnCount(
                        OptionalInt.of(0)
                    ).setRowCount(
                        OptionalInt.of(0)
                    )
                ),
                SpreadsheetDelta.class.getSimpleName()
            )
        );
    }

    @Test
    public void testFormDelete() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        final Form<SpreadsheetValidationReference> form = SpreadsheetForms.form(FormName.with("Form123"))
            .setFields(
                Lists.of(
                    SpreadsheetForms.field(SpreadsheetSelection.A1)
                        .setLabel("FieldLabel1")
                )
            );

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/form/Form123",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setForms(
                    Sets.of(
                        form
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                this.toJson(
                    SpreadsheetDelta.EMPTY.setForms(
                        Sets.of(
                            form
                        )
                    ).setDeletedCells(
                        Sets.of(SpreadsheetSelection.A1)
                    ).setColumnWidths(
                        Maps.of(
                            SpreadsheetSelection.parseColumn("A"),
                            100.0
                        )
                    ).setRowHeights(
                        Maps.of(
                            SpreadsheetSelection.parseRow("1"),
                            50.0
                        )
                    ).setColumnCount(
                        OptionalInt.of(0)
                    ).setRowCount(
                        OptionalInt.of(0)
                    )
                ),
                SpreadsheetDelta.class.getSimpleName()
            )
        );

        server.handleAndCheck(
            HttpMethod.DELETE,
            "/api/spreadsheet/1/form/Form123",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                this.toJson(
                    SpreadsheetDelta.EMPTY.setColumnCount(
                        OptionalInt.of(0)
                    ).setRowCount(
                        OptionalInt.of(0)
                    )
                ),
                SpreadsheetDelta.class.getSimpleName()
            )
        );

        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/form/Form123",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                this.toJson(
                    SpreadsheetDelta.EMPTY.setColumnCount(
                        OptionalInt.of(0)
                    ).setRowCount(
                        OptionalInt.of(0)
                    )
                ),
                SpreadsheetDelta.class.getSimpleName()
            )
        );
    }

    @Test
    public void testFormPrepare() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        final Form<SpreadsheetValidationReference> form = SpreadsheetForms.form(FormName.with("Form123"))
            .setFields(
                Lists.of(
                    SpreadsheetForms.field(SpreadsheetSelection.A1)
                        .setLabel("FieldLabel1")
                )
            );

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/form/Form123",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setForms(
                    Sets.of(
                        form
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                this.toJson(
                    SpreadsheetDelta.EMPTY.setForms(
                        Sets.of(
                            form
                        )
                    ).setDeletedCells(
                        Sets.of(SpreadsheetSelection.A1)
                    ).setColumnWidths(
                        Maps.of(
                            SpreadsheetSelection.parseColumn("A"),
                            100.0
                        )
                    ).setRowHeights(
                        Maps.of(
                            SpreadsheetSelection.parseRow("1"),
                            50.0
                        )
                    ).setColumnCount(
                        OptionalInt.of(0)
                    ).setRowCount(
                        OptionalInt.of(0)
                    )
                ),
                SpreadsheetDelta.class.getSimpleName()
            )
        );

        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/cell/A1/form/Form123",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                this.toJson(
                    SpreadsheetDelta.EMPTY.setForms(
                        Sets.of(
                            form
                        )
                    ).setColumnCount(
                        OptionalInt.of(0)
                    ).setRowCount(
                        OptionalInt.of(0)
                    )
                ),
                SpreadsheetDelta.class.getSimpleName()
            )
        );
    }

    @Test
    public void testFormSubmit() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        final Form<SpreadsheetValidationReference> form = SpreadsheetForms.form(FormName.with("Form123"))
            .setFields(
                Lists.of(
                    SpreadsheetForms.field(SpreadsheetSelection.A1)
                        .setLabel("FieldLabel1")
                )
            );

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/form/Form123",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setForms(
                    Sets.of(
                        form
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                this.toJson(
                    SpreadsheetDelta.EMPTY.setForms(
                        Sets.of(
                            form
                        )
                    ).setDeletedCells(
                        Sets.of(SpreadsheetSelection.A1)
                    ).setColumnWidths(
                        Maps.of(
                            SpreadsheetSelection.parseColumn("A"),
                            100.0
                        )
                    ).setRowHeights(
                        Maps.of(
                            SpreadsheetSelection.parseRow("1"),
                            50.0
                        )
                    ).setColumnCount(
                        OptionalInt.of(0)
                    ).setRowCount(
                        OptionalInt.of(0)
                    )
                ),
                SpreadsheetDelta.class.getSimpleName()
            )
        );

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/A1/form/Form123",
            NO_HEADERS_TRANSACTION_ID,
            this.toJson(
                SpreadsheetDelta.EMPTY.setForms(
                    Sets.of(
                        form
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": \"\",\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text \"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                SpreadsheetDelta.class.getSimpleName()
            )
        );
    }

    @Test
    public void testFormFindByName() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        final FormName formName1 = FormName.with("Form111");
        final Form<SpreadsheetValidationReference> form1 = SpreadsheetForms.form(formName1);

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/form/Form111",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setForms(
                    Sets.of(form1)
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                this.toJson(
                    SpreadsheetDelta.EMPTY.setForms(
                        Sets.of(form1)
                    ).setColumnCount(
                        OptionalInt.of(0)
                    ).setRowCount(
                        OptionalInt.of(0)
                    )
                ),
                SpreadsheetDelta.class.getSimpleName()
            )
        );

        final FormName formName2 = FormName.with("Form222");
        final Form<SpreadsheetValidationReference> form2 = SpreadsheetForms.form(formName2);

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/form/Form222",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setForms(
                    Sets.of(form2)
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                this.toJson(
                    SpreadsheetDelta.EMPTY.setForms(
                        Sets.of(form2)
                    ).setColumnCount(
                        OptionalInt.of(0)
                    ).setRowCount(
                        OptionalInt.of(0)
                    )
                ),
                SpreadsheetDelta.class.getSimpleName()
            )
        );

        final FormName formName3 = FormName.with("Form333");
        final Form<SpreadsheetValidationReference> form3 = SpreadsheetForms.form(formName3);

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/form/Form333",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setForms(
                    Sets.of(form3)
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                this.toJson(
                    SpreadsheetDelta.EMPTY.setForms(
                        Sets.of(form3)
                    ).setColumnCount(
                        OptionalInt.of(0)
                    ).setRowCount(
                        OptionalInt.of(0)
                    )
                ),
                SpreadsheetDelta.class.getSimpleName()
            )
        );

        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/form/*/findByName/Form?offset=1&count=1",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                this.toJson(
                    SpreadsheetDelta.EMPTY.setForms(
                        Sets.of(form2)
                    )
                ),
                SpreadsheetDelta.class.getSimpleName()
            )
        );
    }

    // importers........................................................................................................

    @Test
    public void testImportersGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/importer",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "[\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetImporter/collection collection\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetImporter/empty empty\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetImporter/json json\"\n" +
                    "]",
                SpreadsheetImporterInfoSet.class.getSimpleName()
            )
        );
    }

    @Test
    public void testImportersWithNameGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/importer/json",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "\"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetImporter/json json\"",
                SpreadsheetImporterInfo.class.getSimpleName()
            )
        );
    }

    @Test
    public void testImportersWithNameUnknownGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/importer/unknown",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.NO_CONTENT.status(),
                SpreadsheetImporterInfo.class.getSimpleName()
            )
        );
    }

    // Locale...........................................................................................................

    @Test
    public void testLocaleByLanguageTagGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.GET,
            "/api/locale/EN-AU",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"locale\": \"en-AU\",\n" +
                    "  \"text\": \"English (Australia)\"\n" +
                    "}",
                LocaleHateosResource.class.getSimpleName()
            )
        );
    }

    @Test
    public void testLocaleListGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.GET,
            "/api/locale/*?offset=130&count=3",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "[\n" +
                    "  {\n" +
                    "    \"locale\": \"el-GR\",\n" +
                    "    \"text\": \"Greek (Greece)\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"locale\": \"en\",\n" +
                    "    \"text\": \"English\"\n" +
                    "  },\n" +
                    "  {\n" +
                    "    \"locale\": \"en-001\",\n" +
                    "    \"text\": \"English (World)\"\n" +
                    "  }\n" +
                    "]",
                LocaleHateosResourceSet.class.getSimpleName()
            )
        );
    }

    // label............................................................................................................

    @Test
    public void testLabelSavePost() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        final SpreadsheetCellReference reference = SpreadsheetSelection.parseCell("A99");
        final SpreadsheetLabelName label = SpreadsheetSelection.labelName("Label123");
        final SpreadsheetLabelMapping mapping = label.setLabelMappingReference(reference);

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/label/",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setLabels(
                    Sets.of(mapping)
                )
            ),
            this.response(
                HttpStatusCode.CREATED.status(),
                this.toJson(
                    SpreadsheetDelta.EMPTY.setLabels(
                        Sets.of(mapping)
                    ).setColumnCount(
                        OptionalInt.of(0)
                    ).setRowCount(
                        OptionalInt.of(0)
                    )
                ),
                SpreadsheetDelta.class.getSimpleName()
            )
        );
    }

    @Test
    public void testLabelSavePostAndLabelGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        final SpreadsheetCellReference reference = SpreadsheetSelection.parseCell("A99");
        final SpreadsheetLabelName label = SpreadsheetSelection.labelName("Label123");
        final SpreadsheetLabelMapping mapping = label.setLabelMappingReference(reference);

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/label/",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setLabels(
                    Sets.of(mapping)
                )
            ),
            this.response(
                HttpStatusCode.CREATED.status(),
                this.toJson(
                    SpreadsheetDelta.EMPTY.setLabels(
                        Sets.of(mapping)
                    ).setColumnCount(
                        OptionalInt.of(0)
                    ).setRowCount(
                        OptionalInt.of(0)
                    )
                ),
                SpreadsheetDelta.class.getSimpleName()
            )
        );

        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/label/" + label,
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                this.toJson(
                    SpreadsheetDelta.EMPTY.setLabels(
                        Sets.of(mapping)
                    ).setColumnCount(
                        OptionalInt.of(0)
                    ).setRowCount(
                        OptionalInt.of(0)
                    )
                ),
                SpreadsheetDelta.class.getSimpleName()
            )
        );
    }

    @Test
    public void testLabelWithOffsetAndCountGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        final SpreadsheetLabelMapping mapping1 = SpreadsheetSelection.labelName("Label111")
            .setLabelMappingReference(SpreadsheetSelection.A1);
        final SpreadsheetLabelMapping mapping2 = SpreadsheetSelection.labelName("Label222")
            .setLabelMappingReference(SpreadsheetSelection.parseCell("B2"));
        final SpreadsheetLabelMapping mapping3 = SpreadsheetSelection.labelName("Label333")
            .setLabelMappingReference(SpreadsheetSelection.parseCell("C3"));
        final SpreadsheetLabelMapping mapping4 = SpreadsheetSelection.labelName("Label444")
            .setLabelMappingReference(SpreadsheetSelection.parseCell("D4"));

        for (final SpreadsheetLabelMapping mapping : Lists.of(mapping1, mapping2, mapping3, mapping4)) {
            server.handleAndCheck(
                HttpMethod.POST,
                "/api/spreadsheet/1/label/",
                NO_HEADERS_TRANSACTION_ID,
                toJson(
                    SpreadsheetDelta.EMPTY.setLabels(
                        Sets.of(mapping)
                    )
                ),
                this.response(
                    HttpStatusCode.CREATED.status(),
                    this.toJson(
                        SpreadsheetDelta.EMPTY.setLabels(
                            Sets.of(mapping)
                        ).setColumnCount(
                            OptionalInt.of(0)
                        ).setRowCount(
                            OptionalInt.of(0)
                        )
                    ),
                    SpreadsheetDelta.class.getSimpleName()
                )
            );
        }

        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/label/*?offset=1&count=2",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                this.toJson(
                    SpreadsheetDelta.EMPTY.setLabels(
                        Sets.of(
                            mapping2,
                            mapping3
                        )
                    ).setColumnCount(
                        OptionalInt.of(0)
                    ).setRowCount(
                        OptionalInt.of(0)
                    )
                ),
                SpreadsheetDelta.class.getSimpleName()
            )
        );
    }

    @Test
    public void testLabelLoadsWithOffsetAndCountWithCellReferences() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        final SpreadsheetLabelMapping mapping1 = SpreadsheetSelection.labelName("Label111")
            .setLabelMappingReference(SpreadsheetSelection.A1);
        final SpreadsheetLabelMapping mapping2 = SpreadsheetSelection.labelName("Label222")
            .setLabelMappingReference(SpreadsheetSelection.parseCell("B2"));
        final SpreadsheetLabelMapping mapping3 = SpreadsheetSelection.labelName("Label333")
            .setLabelMappingReference(SpreadsheetSelection.parseCell("C3"));
        final SpreadsheetLabelMapping mapping4 = SpreadsheetSelection.labelName("Label444")
            .setLabelMappingReference(SpreadsheetSelection.parseCell("D4"));

        for (final SpreadsheetLabelMapping mapping : Lists.of(mapping1, mapping2, mapping3, mapping4)) {
            server.handleAndCheck(
                HttpMethod.POST,
                "/api/spreadsheet/1/label/",
                NO_HEADERS_TRANSACTION_ID,
                toJson(
                    SpreadsheetDelta.EMPTY.setLabels(
                        Sets.of(mapping)
                    )
                ),
                this.response(
                    HttpStatusCode.CREATED.status(),
                    this.toJson(
                        SpreadsheetDelta.EMPTY.setLabels(
                            Sets.of(mapping)
                        ).setColumnCount(
                            OptionalInt.of(0)
                        ).setRowCount(
                            OptionalInt.of(0)
                        )
                    ),
                    SpreadsheetDelta.class.getSimpleName()
                )
            );
        }

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/B2",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY
                    .setCells(
                        Sets.of(
                            SpreadsheetSelection.parseCell("B2")
                                .setFormula(
                                    formula("=100")
                                )
                        )
                    )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"B2\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=100\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"100\",\n" +
                    "                        \"text\": \"100\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"100\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=100\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"100\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"100\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 100.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"labels\": [\n" +
                    "    {\n" +
                    "      \"label\": \"Label222\",\n" +
                    "      \"reference\": \"B2\"\n" +
                    "    }\n" +
                    "  ],\n" +
                    "  \"references\": {\n" +
                    "    \"B2\": [\n" +
                    "      {\n" +
                    "        \"type\": \"spreadsheet-label-name\",\n" +
                    "        \"value\": \"Label222\"\n" +
                    "      }\n" +
                    "    ]\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 2,\n" +
                    "  \"rowCount\": 2\n" +
                    "}",
                DELTA
            )
        );

        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/label/*?offset=1&count=2",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"B2\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=100\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"100\",\n" +
                    "                        \"text\": \"100\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"100\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=100\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"100\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"100\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 100.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"labels\": [\n" +
                    "    {\n" +
                    "      \"label\": \"Label222\",\n" +
                    "      \"reference\": \"B2\"\n" +
                    "    },\n" +
                    "    {\n" +
                    "      \"label\": \"Label333\",\n" +
                    "      \"reference\": \"C3\"\n" +
                    "    }\n" +
                    "  ],\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 2,\n" +
                    "  \"rowCount\": 2\n" +
                    "}",
                SpreadsheetDelta.class.getSimpleName()
            )
        );
    }

    @Test
    public void testLabelDelete() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        final SpreadsheetCellReference reference = SpreadsheetSelection.parseCell("A99");
        final SpreadsheetLabelName label = SpreadsheetSelection.labelName("Label123");
        final SpreadsheetLabelMapping mapping = label.setLabelMappingReference(reference);

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/label/",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setLabels(
                    Sets.of(mapping)
                )
            ),
            this.response(
                HttpStatusCode.CREATED.status(),
                this.toJson(
                    SpreadsheetDelta.EMPTY.setLabels(
                        Sets.of(mapping)
                    ).setColumnCount(
                        OptionalInt.of(0)
                    ).setRowCount(
                        OptionalInt.of(0)
                    )
                ),
                SpreadsheetDelta.class.getSimpleName()
            )
        );

        server.handleAndCheck(
            HttpMethod.DELETE,
            "/api/spreadsheet/1/label/" + label,
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                this.toJson(
                    SpreadsheetDelta.EMPTY.setDeletedLabels(
                        Sets.of(label)
                    ).setColumnCount(
                        OptionalInt.of(0)
                    ).setRowCount(
                        OptionalInt.of(0)
                    )
                ),
                SpreadsheetDelta.class.getSimpleName()
            )
        );
    }

    @Test
    public void testLabelFindByName() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        final SpreadsheetCellReference reference = SpreadsheetSelection.parseCell("A99");
        final SpreadsheetLabelName label = SpreadsheetSelection.labelName("Label123");
        final SpreadsheetLabelMapping mapping = label.setLabelMappingReference(reference);

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/label/",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setLabels(
                    Sets.of(mapping)
                )
            ),
            this.response(
                HttpStatusCode.CREATED.status(),
                this.toJson(
                    SpreadsheetDelta.EMPTY.setLabels(
                        Sets.of(mapping)
                    ).setColumnCount(
                        OptionalInt.of(0)
                    ).setRowCount(
                        OptionalInt.of(0)
                    )
                ),
                SpreadsheetDelta.class.getSimpleName()
            )
        );

        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/label/*/findByName/Label",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                this.toJson(
                    SpreadsheetDelta.EMPTY.setLabels(
                        Sets.of(mapping)
                    )
                ),
                SpreadsheetDelta.class.getSimpleName()
            )
        );
    }

    // parsers......................................................................................................

    @Test
    public void testParsersGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/parser",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "[\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/date date\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/date-time date-time\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/full-date full-date\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/full-date-time full-date-time\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/full-time full-time\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/general general\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/long-date long-date\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/long-date-time long-date-time\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/long-time long-time\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/medium-date medium-date\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/medium-date-time medium-date-time\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/medium-time medium-time\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/number number\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/short-date short-date\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/short-date-time short-date-time\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/short-time short-time\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/time time\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/whole-number whole-number\"\n" +
                    "]",
                SpreadsheetParserInfoSet.class.getSimpleName()
            )
        );
    }

    @Test
    public void testParsersBySpreadsheetParserNameGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/parser/date",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "\"https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/date date\"",
                SpreadsheetParserInfo.class.getSimpleName()
            )
        );
    }

    @Test
    public void testParsersBySpreadsheetParserNameUnknownGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.GET,
            "/api/parser/unknown-parser-204",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.NO_CONTENT.status(),
                SpreadsheetParserInfo.class.getSimpleName()
            )
        );
    }

    @Test
    public void testParserEditGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/parser/*/edit/date%20yyyy/mm/ddd",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"selector\": \"date yyyy/mm/ddd\",\n" +
                    "  \"message\": \"\",\n" +
                    "  \"tokens\": [\n" +
                    "    {\n" +
                    "      \"label\": \"yyyy\",\n" +
                    "      \"text\": \"yyyy\",\n" +
                    "      \"alternatives\": [\n" +
                    "        {\n" +
                    "          \"label\": \"yy\",\n" +
                    "          \"text\": \"yy\"\n" +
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
                    "      \"label\": \"ddd\",\n" +
                    "      \"text\": \"ddd\",\n" +
                    "      \"alternatives\": [\n" +
                    "        {\n" +
                    "          \"label\": \"d\",\n" +
                    "          \"text\": \"d\"\n" +
                    "        },\n" +
                    "        {\n" +
                    "          \"label\": \"dd\",\n" +
                    "          \"text\": \"dd\"\n" +
                    "        },\n" +
                    "        {\n" +
                    "          \"label\": \"dddd\",\n" +
                    "          \"text\": \"dddd\"\n" +
                    "        }\n" +
                    "      ]\n" +
                    "    }\n" +
                    "  ],\n" +
                    "  \"next\": {\n" +
                    "    \"alternatives\": [\n" +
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
                    "      },\n" +
                    "      {\n" +
                    "        \"label\": \"yy\",\n" +
                    "        \"text\": \"yy\"\n" +
                    "      },\n" +
                    "      {\n" +
                    "        \"label\": \"yyyy\",\n" +
                    "        \"text\": \"yyyy\"\n" +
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
                    "      \"selector\": \"date yyyy/mm/ddd\",\n" +
                    "      \"value\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"1999/12/Fri.\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  ]\n" +
                    "}",
                SpreadsheetParserSelectorEdit.class.getSimpleName()
            )
        );
    }

    // row...........................................................................................................

    @Test
    public void testRowClearPost() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/B2",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        SpreadsheetSelection.parseCell("B2")
                            .setFormula(
                                formula("'Hello")
                            )
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"B2\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"'Hello\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"'\",\n" +
                    "                  \"text\": \"'\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"Hello\",\n" +
                    "                  \"text\": \"Hello\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"'Hello\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": \"Hello\"\n" +
                    "        },\n" +
                    "        \"value\": \"Hello\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text Hello\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 2,\n" +
                    "  \"rowCount\": 2\n" +
                    "}",
                DELTA
            )
        );

        // clear B
        server.handleAndCheck(HttpMethod.POST,
            "/api/spreadsheet/1/row/2/clear",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"deletedCells\": \"B2\",\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 0,\n" +
                    "  \"rowCount\": 0\n" +
                    "}",
                DELTA
            )
        );

        // GET deleted cell should return nothing.
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/cell/B2",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"deletedCells\": \"B2\",\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 0,\n" +
                    "  \"rowCount\": 0\n" +
                    "}",
                DELTA
            )
        );
    }

    @Test
    public void testRowClearPostRange() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/B2",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        SpreadsheetSelection.parseCell("B2")
                            .setFormula(
                                formula("'Hello")
                            )
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"B2\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"'Hello\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"'\",\n" +
                    "                  \"text\": \"'\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"Hello\",\n" +
                    "                  \"text\": \"Hello\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"'Hello\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": \"Hello\"\n" +
                    "        },\n" +
                    "        \"value\": \"Hello\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text Hello\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 2,\n" +
                    "  \"rowCount\": 2\n" +
                    "}",
                DELTA
            )
        );

        // clear A:C
        server.handleAndCheck(HttpMethod.POST,
            "/api/spreadsheet/1/row/1:3/clear",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"deletedCells\": \"B2\",\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 0,\n" +
                    "  \"rowCount\": 0\n" +
                    "}",
                DELTA
            )
        );

        // GET deleted cell should return nothing.
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/spreadsheet/1/cell/B2",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"deletedCells\": \"B2\",\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"B\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"2\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 0,\n" +
                    "  \"rowCount\": 0\n" +
                    "}",
                DELTA
            )
        );
    }

    @Test
    public void testRowInsertAfterPost() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save a cell at C3
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/C3",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        SpreadsheetSelection.parseCell("C3")
                            .setFormula(
                                formula("=123")
                            )
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"C3\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=123\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"123\",\n" +
                    "                        \"text\": \"123\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"123\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=123\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"123\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"123\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 123.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"C\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"3\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 3,\n" +
                    "  \"rowCount\": 3\n" +
                    "}",
                DELTA
            )
        );

        // save a cell at D4
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/D4",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        SpreadsheetSelection.parseCell("D4")
                            .setFormula(
                                formula("=456")
                            )
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"D4\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=456\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"456\",\n" +
                    "                        \"text\": \"456\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"456\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=456\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"456\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"456\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 456.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"D\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"4\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 4,\n" +
                    "  \"rowCount\": 4\n" +
                    "}",
                DELTA
            )
        );

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/row/3/insert-after?count=1",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"D5\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=456\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"456\",\n" +
                    "                        \"text\": \"456\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"456\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=456\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"456\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"456\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 456.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"deletedCells\": \"D4\",\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"D\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"4\": 50,\n" +
                    "    \"5\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 4,\n" +
                    "  \"rowCount\": 5\n" +
                    "}",
                SpreadsheetDelta.class.getSimpleName()
            )
        );
    }

    @Test
    public void testRowInsertBeforePost() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save a cell at C3
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/C3",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        SpreadsheetSelection.parseCell("C3")
                            .setFormula(
                                formula("=123")
                            )
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"C3\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=123\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"123\",\n" +
                    "                        \"text\": \"123\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"123\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=123\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"123\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"123\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 123.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"C\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"3\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 3,\n" +
                    "  \"rowCount\": 3\n" +
                    "}",
                DELTA
            )
        );

        // save a cell at D4
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/D4",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        SpreadsheetSelection.parseCell("D4")
                            .setFormula(
                                formula("=456")
                            )
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"D4\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=456\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"456\",\n" +
                    "                        \"text\": \"456\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"456\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=456\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"456\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"456\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 456.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"D\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"4\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 4,\n" +
                    "  \"rowCount\": 4\n" +
                    "}",
                DELTA
            )
        );

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/row/4/insert-before?count=1",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"D5\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"=456\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"expression-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"equals-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"=\",\n" +
                    "                  \"text\": \"=\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": [\n" +
                    "                    {\n" +
                    "                      \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                      \"value\": {\n" +
                    "                        \"value\": \"456\",\n" +
                    "                        \"text\": \"456\"\n" +
                    "                      }\n" +
                    "                    }\n" +
                    "                  ],\n" +
                    "                  \"text\": \"456\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"=456\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"456\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"456\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 456.000\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"deletedCells\": \"D4\",\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"D\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"4\": 50,\n" +
                    "    \"5\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 4,\n" +
                    "  \"rowCount\": 5\n" +
                    "}",
                SpreadsheetDelta.class.getSimpleName()
            )
        );
    }

    @Test
    public void testRowDeleteShiftsCellPost() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/C3",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        SpreadsheetSelection.parseCell("C3")
                            .setFormula(
                                formula("1.25")
                            )
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"C3\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"1.25\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"1\",\n" +
                    "                  \"text\": \"1\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"decimal-separator-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \".\",\n" +
                    "                  \"text\": \".\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"25\",\n" +
                    "                  \"text\": \"25\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"1.25\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"1.25\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"1.25\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 001.250\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"C\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"3\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 3,\n" +
                    "  \"rowCount\": 3\n" +
                    "}",
                DELTA
            )
        );

        server.handleAndCheck(
            HttpMethod.DELETE,
            "/api/spreadsheet/1/row/2",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"C2\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"1.25\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"number-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"1\",\n" +
                    "                  \"text\": \"1\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"decimal-separator-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \".\",\n" +
                    "                  \"text\": \".\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"digits-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"25\",\n" +
                    "                  \"text\": \"25\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"1.25\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": {\n" +
                    "            \"type\": \"expression-number\",\n" +
                    "            \"value\": \"1.25\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"value\": {\n" +
                    "          \"type\": \"expression-number\",\n" +
                    "          \"value\": \"1.25\"\n" +
                    "        }\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Number 001.250\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"deletedCells\": \"C3\",\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"C\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"2\": 50,\n" +
                    "    \"3\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 3,\n" +
                    "  \"rowCount\": 2\n" +
                    "}",
                SpreadsheetDelta.class.getSimpleName()
            )
        );
    }

    @Test
    public void testRowPatch() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.PATCH,
            "/api/spreadsheet/1/row/1",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setRows(
                    Sets.of(
                        SpreadsheetSelection.parseRow("1")
                            .row()
                            .setHidden(true)
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"rows\": {\n" +
                    "    \"1\": {\n" +
                    "      \"hidden\": true\n" +
                    "    }\n" +
                    "  }\n" +
                    "}",
                DELTA
            )
        );
    }

    @Test
    public void testRowPatchWithWindow() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        server.handleAndCheck(
            HttpMethod.PATCH,
            "/api/spreadsheet/1/row/1?window=A1",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setRows(
                    Sets.of(
                        SpreadsheetSelection.parseRow("1")
                            .row()
                            .setHidden(true)
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"rows\": {\n" +
                    "    \"1\": {\n" +
                    "      \"hidden\": true\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"window\": \"A1\"\n" +
                    "}",
                DELTA
            )
        );
    }

    @Test
    public void testRowPatchAfterCellSavePost() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell A1
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/1/cell/A1",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        SpreadsheetSelection.A1
                            .setFormula(
                                formula("'Hello A1")
                            )
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"cells\": {\n" +
                    "    \"A1\": {\n" +
                    "      \"formula\": {\n" +
                    "        \"text\": \"'Hello A1\",\n" +
                    "        \"token\": {\n" +
                    "          \"type\": \"text-spreadsheet-formula-parser-token\",\n" +
                    "          \"value\": {\n" +
                    "            \"value\": [\n" +
                    "              {\n" +
                    "                \"type\": \"apostrophe-symbol-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"'\",\n" +
                    "                  \"text\": \"'\"\n" +
                    "                }\n" +
                    "              },\n" +
                    "              {\n" +
                    "                \"type\": \"text-literal-spreadsheet-formula-parser-token\",\n" +
                    "                \"value\": {\n" +
                    "                  \"value\": \"Hello A1\",\n" +
                    "                  \"text\": \"Hello A1\"\n" +
                    "                }\n" +
                    "              }\n" +
                    "            ],\n" +
                    "            \"text\": \"'Hello A1\"\n" +
                    "          }\n" +
                    "        },\n" +
                    "        \"expression\": {\n" +
                    "          \"type\": \"value-expression\",\n" +
                    "          \"value\": \"Hello A1\"\n" +
                    "        },\n" +
                    "        \"value\": \"Hello A1\"\n" +
                    "      },\n" +
                    "      \"output\": {\n" +
                    "        \"type\": \"text\",\n" +
                    "        \"value\": \"Text Hello A1\"\n" +
                    "      }\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"columnWidths\": {\n" +
                    "    \"A\": 100\n" +
                    "  },\n" +
                    "  \"rowHeights\": {\n" +
                    "    \"1\": 50\n" +
                    "  },\n" +
                    "  \"columnCount\": 1,\n" +
                    "  \"rowCount\": 1\n" +
                    "}",
                DELTA
            )
        );

        server.handleAndCheck(
            HttpMethod.PATCH,
            "/api/spreadsheet/1/row/1?window=A1",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setRows(
                    Sets.of(
                        SpreadsheetSelection.parseRow("1")
                            .row()
                            .setHidden(true)
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"rows\": {\n" +
                    "    \"1\": {\n" +
                    "      \"hidden\": true\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"window\": \"A1\"\n" +
                    "}",
                DELTA
            )
        );

        server.handleAndCheck(
            HttpMethod.PATCH,
            "/api/spreadsheet/1/row/1?window=A1",
            NO_HEADERS_TRANSACTION_ID,
            toJson(
                SpreadsheetDelta.EMPTY.setRows(
                    Sets.of(
                        SpreadsheetSelection.parseRow("1")
                            .row()
                            .setHidden(false)
                    )
                )
            ),
            this.response(
                HttpStatusCode.OK.status(),
                "{\n" +
                    "  \"rows\": {\n" +
                    "    \"1\": {\n" +
                    "      \"hidden\": false\n" +
                    "    }\n" +
                    "  },\n" +
                    "  \"window\": \"A1\"\n" +
                    "}",
                DELTA
            )
        );
    }

    // storage..........................................................................................................

    @Test
    public void testStorageSaveAndLoad() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save storage
        server.handleAndCheck(
            HttpRequests.parse(
                HttpTransport.UNSECURED,
                "POST /api/spreadsheet/1/storage/uploaded-file.txt HTTP/1.0\r\n" +
                    "Content-Length: 16\r\n" +
                    "Content-Type: text/plain; charset=UTF-8\r\n" +
                    "\r\n" +
                    "Hello"
            ),
            HttpResponses.parse(
                "HTTP/1.0 200 OK\r\n" +
                    "\r\n"
            )
        );

        // load storage
        server.handleAndCheck(
            HttpRequests.parse(
                HttpTransport.UNSECURED,
                "GET /api/spreadsheet/1/storage/uploaded-file.txt HTTP/1.0\r\n" +
                    "Accept: */*\r\n" +
                    "Content-Length: 16\r\n" +
                    "Content-Type: text/plain; charset=UTF-8\r\n" +
                    "\r\n"
            ),
            HttpResponses.parse(
                "HTTP/1.0 200 OK\r\n" +
                    "Content-Length: 5\r\n" +
                    "Content-Type: text/plain; charset=UTF-8\r\n" +
                    "\r\n" +
                    "Hello"
            )
        );
    }

    @Test
    public void testStorageDelete() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save storage
        server.handleAndCheck(
            HttpRequests.parse(
                HttpTransport.UNSECURED,
                "POST /api/spreadsheet/1/storage/uploaded-file.txt HTTP/1.0\r\n" +
                    "Content-Length: 16\r\n" +
                    "Content-Type: text/plain; charset=UTF-8\r\n" +
                    "\r\n" +
                    "Hello"
            ),
            HttpResponses.parse(
                "HTTP/1.0 200 OK\r\n" +
                    "\r\n"
            )
        );

        // DELETE storage
        server.handleAndCheck(
            HttpRequests.parse(
                HttpTransport.UNSECURED,
                "DELETE /api/spreadsheet/1/storage/uploaded-file.txt HTTP/1.0\r\n" +
                    "\r\n"
            ),
            HttpResponses.parse(
                "HTTP/1.0 200 OK\r\n" +
                    "\r\n"
            )
        );

        // load storage
        server.handleAndCheck(
            HttpRequests.parse(
                HttpTransport.UNSECURED,
                "GET /api/spreadsheet/1/storage/uploaded-file.txt HTTP/1.0\r\n" +
                    "Accept: */*\r\n" +
                    "Content-Length: 16\r\n" +
                    "Content-Type: text/plain; charset=UTF-8\r\n" +
                    "\r\n"
            ),
            HttpResponses.parse(
                "HTTP/1.0 404 Not found\r\n" +
                    "\r\n"
            )
        );
    }

    @Test
    public void testStorageGetListing() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save storage
        server.handleAndCheck(
            HttpRequests.parse(
                HttpTransport.UNSECURED,
                "POST /api/spreadsheet/1/storage/uploaded-file.txt HTTP/1.0\r\n" +
                    "Content-Length: 16\r\n" +
                    "Content-Type: text/plain; charset=UTF-8\r\n" +
                    "\r\n" +
                    "Hello"
            ),
            HttpResponses.parse(
                "HTTP/1.0 200 OK\r\n" +
                    "\r\n"
            )
        );

        // load storage
        server.handleAndCheck(
            HttpRequests.parse(
                HttpTransport.UNSECURED,
                "GET /api/spreadsheet/1/storage/ HTTP/1.0\r\n" +
                    "Accept: */*\r\n" +
                    "Content-Length: 16\r\n" +
                    "Content-Type: text/plain; charset=UTF-8\r\n" +
                    "\r\n"
            ),
            HttpResponses.parse(
                "HTTP/1.0 200 OK\r\n" +
                    "Content-Length: 253\r\n" +
                    "Content-Type: application/json; charset=UTF-8\r\n" +
                    "\r\n" +
                    "[\n" +
                    "  {\n" +
                    "    \"path\": \"/uploaded-file.txt\",\n" +
                    "    \"auditInfo\": {\n" +
                    "      \"createdBy\": \"user123@example.com\",\n" +
                    "      \"createdTimestamp\": \"1999-12-31T12:58:59\",\n" +
                    "      \"modifiedBy\": \"user123@example.com\",\n" +
                    "      \"modifiedTimestamp\": \"1999-12-31T12:58:59\"\n" +
                    "    }\n" +
                    "  }\n" +
                    "]"
            )
        );
    }

    // validators........................................................................................................

    @Test
    public void testValidatorsGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/validator",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "[\n" +
                    "  \"https://github.com/mP1/walkingkooka-validation/Validator/absolute-url absolute-url\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-validation/Validator/checkbox checkbox\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-validation/Validator/choice-list choice-list\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-validation/Validator/collection collection\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-validation/Validator/email-address email-address\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-validation/Validator/expression expression\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-validation/Validator/non-null non-null\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-validation/Validator/text-length text-length\",\n" +
                    "  \"https://github.com/mP1/walkingkooka-validation/Validator/text-mask text-mask\"\n" +
                    "]",
                ValidatorInfoSet.class.getSimpleName()
            )
        );
    }

    @Test
    public void testValidatorsWithNameGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/validator/non-null",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.OK.status(),
                "\"https://github.com/mP1/walkingkooka-validation/Validator/non-null non-null\"",
                ValidatorInfo.class.getSimpleName()
            )
        );
    }

    @Test
    public void testValidatorsWithNameUnknownGet() {
        final TestHttpServer server = this.startServerAndCreateEmptySpreadsheet();

        // save cell B2
        server.handleAndCheck(
            HttpMethod.GET,
            "/api/validator/unknown",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.NO_CONTENT.status(),
                ValidatorInfo.class.getSimpleName()
            )
        );
    }

    // file server......................................................................................................

    @Test
    public void testFileFoundGet() {
        final TestHttpServer server = this.startServer();

        server.handleAndCheck(
            HttpMethod.POST,
            FILE.value(),
            Maps.of(
                HttpHeaderName.ACCEPT,
                Lists.of(MediaType.ALL.accept())
            ),
            "",
            this.response(
                HttpStatusCode.OK.status(),
                HttpEntity.EMPTY.setContentType(FILE_CONTENT_TYPE)
                    .addHeader(HttpHeaderName.CONTENT_LENGTH, 6L)
                    .setLastModified(FILE_LAST_MODIFIED)
                    .setBody(FILE_BINARY)));
    }

    @Test
    public void testFileFoundWithAcceptEncodingGzip() throws IOException {
        final TestHttpServer server = this.startServer();

        server.handleAndCheck(
            HttpMethod.POST,
            FILE.value(),
            Maps.of(
                HttpHeaderName.ACCEPT,
                Lists.of(
                    MediaType.ALL.accept()
                ),
                HttpHeaderName.ACCEPT_ENCODING,
                Lists.of(
                    AcceptEncoding.with(
                        Lists.of(AcceptEncodingValue.GZIP)
                    )
                )
            ),
            "",
            this.response(
                HttpStatusCode.OK.status(),
                HttpEntity.EMPTY.setContentType(FILE_CONTENT_TYPE)
                    .addHeader(HttpHeaderName.CONTENT_ENCODING, ContentEncoding.GZIP)
                    .setLastModified(FILE_LAST_MODIFIED)
                    .setBody(FILE_BINARY.gzip())
                    .setContentLength()
            )
        );
    }

    @Test
    public void testFileNotFoundGet() {
        final TestHttpServer server = this.startServer();

        server.handleAndCheck(
            HttpMethod.POST,
            "/file/not/found.txt",
            HttpRequest.NO_HEADERS,
            "",
            FILE_NOT_FOUND,
            ""
        );
    }

    // helpers..........................................................................................................

    private TestHttpServer startServer() {
        return this.startServer(HTTP_REQUEST_DEFAULT_USER);
    }

    private TestHttpServer startServer(final Function<HttpRequest, Optional<EmailAddress>> httpRequestUserExtractor) {
        this.httpServer = new TestHttpServer(
            this.createSpreadsheetServerContext(
                OPTIONAL_USER,
                OPTIONAL_DIFFERENT_LOCALE
            )
        );

        SpreadsheetHttpServer.with(
            this.publicHttpHandler(),
            this::server,
            this::createSpreadsheetServerContext,
            httpRequestUserExtractor
        );

        this.httpServer.start();
        return this.httpServer;
    }

    private SpreadsheetServerContext createSpreadsheetServerContext(final Optional<EmailAddress> user,
                                                                    final Optional<Locale> locale) {
        final SpreadsheetEnvironmentContext spreadsheetEnvironmentContext = SpreadsheetEnvironmentContexts.basic(
            SPREADSHEET_METADATA_LOADER,
            Storages.treeMapStore(),
            STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment()
        );
        spreadsheetEnvironmentContext.setUser(user); // replace the "default" user with the given
        if(locale.isPresent()) {
            spreadsheetEnvironmentContext.setLocale(
                locale.get()
            );
        }

        final StorageEnvironmentContext providerEnvironmentContext = STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment();
        providerEnvironmentContext.clearUser();

        return SpreadsheetServerContexts.basic(
            MEDIA_TYPE_DETECTOR,
            MULTIPLIER,
            SPREADSHEET_ENGINE,
            (SpreadsheetId spreadsheetId) -> {
                SpreadsheetStoreRepository repo = SpreadsheetHttpServerTest.this.spreadsheetIdToRepository.get(spreadsheetId);

                if(null == repo) {
                    final SpreadsheetMetadata metadata = SpreadsheetHttpServerTest.this.metadataStore.load(spreadsheetId)
                        .orElse(null);
                    if(null != metadata) {
                        repo = SpreadsheetStoreRepositories.treeMap(SpreadsheetHttpServerTest.this.metadataStore);
                        this.spreadsheetIdToRepository.put(
                            spreadsheetId,
                            repo
                        );
                    }
                }

                return Optional.ofNullable(repo);
            },
            SpreadsheetProviders.basic(
                SPREADSHEET_COMPARATOR_PROVIDER,
                CONVERTER_PROVIDER,
                CURRENCY_EXCHANGE_RATER_PROVIDER,
                SPREADSHEET_EXPORTER_PROVIDER,
                EXPRESSION_FUNCTION_PROVIDER, // not HasSpreadsheetMetadataTesting see constant above
                SPREADSHEET_FORMATTER_PROVIDER,
                FORM_HANDLER_PROVIDER,
                SPREADSHEET_IMPORTER_PROVIDER,
                SPREADSHEET_PARSER_PROVIDER,
                VALIDATOR_PROVIDER
            ),
            CURRENCY_LOCALE_CONTEXT,
            SpreadsheetEnvironmentContexts.readOnly(
                Predicates.always(), // all values are readonly
                spreadsheetEnvironmentContext
            ), // EnvironmentContext
            SpreadsheetMetadataContexts.basic(
                (u, l) -> SpreadsheetHttpServerTest.this.metadataStore.save(
                    this.createMetadata()
                        .set(
                            SpreadsheetMetadataPropertyName.AUDIT_INFO,
                            AuditInfo.create(
                                u,
                                NOW
                            )
                        )
                ),
                metadataStore
            ),
            HATEOS_HANDLER_CONTEXT,
            ProviderContexts.basic(
                StorageContexts.basic(
                    CONVERTER_LIKE,
                    MEDIA_TYPE_DETECTOR,
                    STORAGE,
                    providerEnvironmentContext
                )
            ),
            TERMINAL_SERVER_CONTEXT
        );
    }

    private final Map<SpreadsheetId, SpreadsheetStoreRepository> spreadsheetIdToRepository = Maps.sorted();

    private TestHttpServer startServerAndCreateEmptySpreadsheet() {
        return this.startServerAndCreateEmptySpreadsheet(HTTP_REQUEST_DEFAULT_USER);
    }

    private TestHttpServer startServerAndCreateEmptySpreadsheet(final Function<HttpRequest, Optional<EmailAddress>> currentUserExtractor) {
        final TestHttpServer server = this.startServer(currentUserExtractor);

        // create spreadsheet
        server.handleAndCheck(
            HttpMethod.POST,
            "/api/spreadsheet/",
            NO_HEADERS_TRANSACTION_ID,
            "",
            this.response(
                HttpStatusCode.CREATED.status(),
                this.createMetadata()
                    .set(
                        SpreadsheetMetadataPropertyName.SPREADSHEET_ID,
                        SPREADSHEET_ID
                    )
            )
        );
        return server;
    }

    private SpreadsheetMetadata createMetadata() {
        return this.createMetadata(LOCALE);
    }

    private SpreadsheetMetadata createMetadata(final Locale locale) {
        return HasSpreadsheetMetadataTesting.SPREADSHEET_METADATA
            .set(SpreadsheetMetadataPropertyName.LOCALE, locale)
            .set(SpreadsheetMetadataPropertyName.DATE_FORMATTER, SpreadsheetPattern.parseDateFormatPattern("\"Date\" yyyy/mm/dd").spreadsheetFormatterSelector())
            .set(SpreadsheetMetadataPropertyName.DATE_PARSER, SpreadsheetPattern.parseDateParsePattern("yyyy/mm/dd").spreadsheetParserSelector())
            .set(SpreadsheetMetadataPropertyName.DATE_TIME_FORMATTER, SpreadsheetPattern.parseDateTimeFormatPattern("\"DateTime\" yyyy/mm/dd hh:mm").spreadsheetFormatterSelector())
            .set(SpreadsheetMetadataPropertyName.DATE_TIME_PARSER, SpreadsheetPattern.parseDateTimeParsePattern("yyyy/mm/dd hh:mm").spreadsheetParserSelector())
            .set(SpreadsheetMetadataPropertyName.NUMBER_FORMATTER, SpreadsheetPattern.parseNumberFormatPattern("\"Number\" 000.000").spreadsheetFormatterSelector())
            .set(SpreadsheetMetadataPropertyName.NUMBER_PARSER, SpreadsheetPattern.parseNumberParsePattern("000.000").spreadsheetParserSelector())
            .set(SpreadsheetMetadataPropertyName.TEXT_FORMATTER, SpreadsheetPattern.parseTextFormatPattern("\"Text\" @").spreadsheetFormatterSelector())
            .set(SpreadsheetMetadataPropertyName.TIME_FORMATTER, SpreadsheetPattern.parseTimeFormatPattern("\"Time\" hh:mm").spreadsheetFormatterSelector())
            .set(SpreadsheetMetadataPropertyName.TIME_PARSER, SpreadsheetPattern.parseTimeParsePattern("hh:mm").spreadsheetParserSelector())
            .set(
                SpreadsheetMetadataPropertyName.FUNCTIONS,
                SpreadsheetExpressionFunctions.parseAliasSet("ExpressionFunction1, ExpressionFunction2")
            ).set(
                SpreadsheetMetadataPropertyName.FORMULA_FUNCTIONS,
                SpreadsheetExpressionFunctions.parseAliasSet("ExpressionFunction1, ExpressionFunction2")
            );
    }

    private final SpreadsheetMetadataStore metadataStore = SpreadsheetMetadataStores.treeMap();

    private HttpHandler<SpreadsheetServerContext> publicHttpHandler() {
        return HttpHandlers.webFile(
            UrlPath.ROOT,
            (UrlPath path) -> path.normalize().equals(FILE) ?
                Either.left(new WebFile() {
                    @Override
                    public LocalDateTime lastModified() {
                        return FILE_LAST_MODIFIED;
                    }

                    @Override
                    public MediaType contentType() {
                        return FILE_CONTENT_TYPE;
                    }

                    @Override
                    public long contentSize() {
                        return FILE_BINARY.size();
                    }

                    @Override
                    public InputStream content() {
                        return FILE_BINARY.inputStream();
                    }

                    @Override
                    public Optional<ETag> etag() {
                        return Optional.empty();
                    }

                    @Override
                    public String toString() {
                        return path.toString();
                    }
                }) :
                Either.right(FILE_NOT_FOUND)
        );
    }

    private static SpreadsheetFormula formula(final String text) {
        return SpreadsheetFormula.EMPTY
            .setText(text);
    }

    /**
     * Initializes the test {@link HttpServer}.
     */
    private HttpServer server(final HttpHandler<SpreadsheetServerContext> handler) {
        this.checkNotEquals(null, handler, "handler");
        this.httpServer.setHandler(handler);
        return this.httpServer;
    }

    private TestHttpServer httpServer;

    /**
     * A {@link HttpServer} that allows direct invocation of the main handler skipping the HTTP transport layer
     */
    private class TestHttpServer implements HttpServer {

        private TestHttpServer(final SpreadsheetServerContext context) {
            super();
            this.context = context;
        }

        void setHandler(final HttpHandler<SpreadsheetServerContext> handler) {
            this.handler = handler;
        }

        @Override
        public void start() {
            this.started = true;
        }

        @Override
        public void stop() {
            this.started = false;
        }

        void handleAndCheck(final HttpMethod method,
                            final String url,
                            final Map<HttpHeaderName<?>, List<?>> headers,
                            final String body,
                            final HttpStatus status,
                            final String bodyTextContains) {
            this.handleAndCheck(
                request(method, url, headers, body),
                status,
                bodyTextContains
            );
        }

        void handleAndCheck(final HttpRequest request,
                            final HttpStatus status,
                            final String bodyTextContains) {
            final HttpResponse response = this.handle(request);
            checkEquals(status, response.status().orElse(null), "status");

            final String body = response.entity()
                .bodyText();
            if (body.isEmpty()) {
                checkEquals(
                    bodyTextContains,
                    body,
                    () -> "REQUEST\n" + request + "\nRESPONSE\n" + response
                );
            } else {
                checkNotEquals(
                    "",
                    bodyTextContains,
                    "bodyTextContains must not be empty"
                );

                checkEquals(
                    true,
                    body.contains(bodyTextContains),
                    () -> "REQUEST\n" + request + "\nRESPONSE\n" + response
                );
            }
        }

        void handleAndCheck(final HttpMethod method,
                            final String url,
                            final Map<HttpHeaderName<?>, List<?>> headers,
                            final String body,
                            final HttpResponse expected) {
            this.handleAndCheck(request(method, url, headers, body), expected);
        }

        void handleAndCheck(final HttpRequest request,
                            final HttpResponse expected) {
            final HttpResponse response = this.handle(request);

            checkEquals(expected, response, () -> "" + request);
        }

        HttpResponse handle(final HttpRequest request) {
            if (!this.started) {
                Assertions.fail("Server not running");
            }
            final HttpResponse response = HttpResponses.recording();
            this.handler.handle(
                request,
                response,
                this.context
            );
            checkNotEquals(null, response.status(), "status not set");
            return response;
        }

        private boolean started;

        private HttpHandler<SpreadsheetServerContext> handler;

        private final SpreadsheetServerContext context;

        @Override
        public String toString() {
            return "handler: "+ this.handler;
        }
    }

    private static Binary binary(final String body,
                                 final MediaType contentType) {
        return body.isEmpty() ?
            Binary.EMPTY :
            Binary.with(
                bytes(
                    body,
                    contentType
                )
            );
    }

    /**
     * Turns the text to bytes using the {@link MediaType content type}.
     */
    private static byte[] bytes(final String body,
                                final MediaType contentType) {
        final Charset charset = MediaTypeParameterName.CHARSET.parameterValue(contentType)
            .orElseThrow(() -> new IllegalStateException("Charset missing from " + contentType))
            .charset()
            .orElseThrow(() -> new IllegalStateException("Content type missing charset " + contentType));
        return body.getBytes(charset);
    }

    private static HttpRequest request(final HttpMethod method,
                                       final String url,
                                       final Map<HttpHeaderName<?>, List<?>> headers,
                                       final String body) {
        final Map<HttpHeaderName<?>, List<?>> headers2 = Maps.sorted();
        headers2.put(
            HttpHeaderName.ACCEPT,
            Lists.of(CONTENT_TYPE_UTF8.accept()
            )
        );
        headers2.put(
            HttpHeaderName.ACCEPT_CHARSET,
            Lists.of(
                AcceptCharset.parse(
                    CHARSET_NAME.text()
                )
            )
        );
        headers2.put(
            HttpHeaderName.CONTENT_TYPE,
            Lists.of(CONTENT_TYPE_UTF8)
        );
        headers2.putAll(headers);

        final byte[] bodyBytes = bytes(body, CONTENT_TYPE_UTF8);
        if (null != bodyBytes) {
            headers2.put(
                HttpHeaderName.CONTENT_LENGTH,
                Lists.of(
                    Long.valueOf(bodyBytes.length)
                )
            );
        }
        return new HttpRequest() {
            @Override
            public HttpTransport transport() {
                return HttpTransport.SECURED;
            }

            @Override
            public HttpProtocolVersion protocolVersion() {
                return HttpProtocolVersion.VERSION_1_0;
            }

            @Override
            public HttpMethod method() {
                return method;
            }

            @Override
            public RelativeUrl url() {
                return Url.parseRelative(url);
            }

            @Override
            public Map<HttpHeaderName<?>, List<?>> headers() {
                return headers2;
            }

            @Override
            public byte[] body() {
                return bodyBytes;
            }

            @Override
            public Map<HttpRequestParameterName, List<String>> parameters() {
                final Map<HttpRequestParameterName, List<String>> parameters = Maps.ordered();

                this.url()
                    .query()
                    .parameters()
                    .forEach((key, value) -> parameters.put(HttpRequestParameterName.with(key.value()), value));

                return Maps.immutable(parameters);
            }

            @Override
            public List<String> parameterValues(final HttpRequestParameterName parameterName) {
                return Optional.ofNullable(this.parameters().get(parameterName)).orElse(Lists.empty());
            }

            @Override
            public String toString() {
                return method + " " + url + "\n" + headers.entrySet().stream().map(e -> e.getKey() + ": " + e.getValue() + "\n").collect(Collectors.joining()) + "\n" + body;
            }
        };
    }

    private HttpResponse response(final HttpStatus status) {
        final HttpResponse response = HttpResponses.recording();

        response.setVersion(HttpProtocolVersion.VERSION_1_0);
        response.setStatus(status);
        return response;
    }

    private HttpResponse response(final HttpStatus status,
                                  final String bodyTypeName) {
        final HttpResponse response = this.response(status);
        response.setEntity(
            HttpEntity.EMPTY.addHeader(
                HateosResourceMappings.X_CONTENT_TYPE_NAME,
                bodyTypeName
            )
        );
        return response;
    }

    private HttpResponse response(final HttpStatus status,
                                  final SpreadsheetMetadata body) {
        return this.response(status,
            NO_TRANSACTION_ID,
            toJson(body),
            SpreadsheetMetadata.class.getSimpleName());
    }

    private HttpResponse response(final HttpStatus status,
                                  final String body,
                                  final String bodyTypeName) {
        return this.response(
            status,
            NO_TRANSACTION_ID,
            binary(
                body,
                CONTENT_TYPE_UTF8
            ),
            bodyTypeName
        );
    }

    private HttpResponse response(final HttpStatus status,
                                  final Optional<String> transactionId,
                                  final String body,
                                  final String bodyTypeName) {
        return this.response(status,
            transactionId,
            binary(body, CONTENT_TYPE_UTF8),
            bodyTypeName);
    }

    private HttpResponse response(final HttpStatus status,
                                  final Optional<String> transactionId,
                                  final Binary body,
                                  final String bodyTypeName) {
        return this.response(status,
            HttpEntity.EMPTY
                .setHeader(SpreadsheetHttpServer.TRANSACTION_ID, transactionId.map(Lists::of).orElse(Lists.empty()))
                .setContentType(CONTENT_TYPE_UTF8)
                .addHeader(HateosResourceMappings.X_CONTENT_TYPE_NAME, bodyTypeName)
                .addHeader(HttpHeaderName.CONTENT_LENGTH, (long) body.value().length)
                .setLastModified(
                    new HasOptionalLastModified() {

                        /**
                         * Return {@link SpreadsheetHttpServerTest#NOW} if the response body is a type that implements {@link HasLastModified} or
                         * {@link HasOptionalLastModified}
                         */
                        @Override
                        public Optional<LocalDateTime> lastModified() {
                            return Optional.ofNullable(
                                bodyTypeName.equals(SpreadsheetMetadata.class.getSimpleName()) ?
                                    NOW :
                                    null
                            );
                        }
                    }
                ).setBody(body));
    }

    private HttpResponse response(final HttpStatus status,
                                  final HttpEntity body) {
        final HttpResponse response = this.response(status);
        response.setEntity(body);
        return response;
    }
    
    private String toJson(final Object body) {
        return JSON_NODE_MARSHALL_CONTEXT.marshall(body)
            .toString();
    }

    /**
     * Necessary because some end points like PATCH do not set the {@link HttpHeaderName#LAST_MODIFIED},
     * but the above response helpers do set.
     */
    private static HttpResponse removeLastModified(final HttpResponse response) {
        response.setEntity(
            response.entity()
                .removeHeader(HttpHeaderName.LAST_MODIFIED)
        );
        return response;
    }

    // toString.........................................................................................................

    @Test
    public void testToString() {
        this.toStringAndCheck(
            SpreadsheetHttpServer.with(
                new FakeHttpHandler<>() {
                    @Override
                    public String toString() {
                        return "HTTP HANDLER 111";
                    }
                },
                new Function<>() {
                    @Override
                    public HttpServer apply(final HttpHandler<SpreadsheetServerContext> spreadsheetServerContextHttpHandler) {
                        return new TestHttpServer(
                            SpreadsheetServerContexts.fake()
                        );
                    }

                    @Override
                    public String toString() {
                        return "SERVER 222";
                    }
                },
                new BiFunction<>() {
                    @Override
                    public SpreadsheetServerContext apply(final Optional<EmailAddress> emailAddress,
                                                          final Optional<Locale> locale) {
                        return SpreadsheetServerContexts.fake();
                    }

                    @Override
                    public String toString() {
                        return "SPREADSHEET SERVER CONTEXT FACTORY 333";
                    }
                },
                new Function<>() {
                    @Override
                    public Optional<EmailAddress> apply(final HttpRequest httpRequest) {
                        return Optional.empty();
                    }

                    @Override
                    public String toString() {
                        return "HTTP REQUEST USER EXTRACTOR 444";
                    }
                }
            ),
            // server=null horrible
            "publicHttpHandler=SpreadsheetHttpServerHttpHandler server=handler: null spreadsheetServerContextFactory=SPREADSHEET SERVER CONTEXT FACTORY 333 httpRequestUserExtractor=HTTP REQUEST USER EXTRACTOR 444"
        );
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetHttpServer> type() {
        return SpreadsheetHttpServer.class;
    }

    @Override
    public String typeNamePrefix() {
        return "Spreadsheet";
    }

    @Override
    public String typeNameSuffix() {
        return HttpServer.class.getSimpleName();
    }
}
