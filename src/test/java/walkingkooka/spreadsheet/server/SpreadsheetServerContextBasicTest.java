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

import org.junit.jupiter.api.Test;
import walkingkooka.Cast;
import walkingkooka.ToStringTesting;
import walkingkooka.environment.AuditInfo;
import walkingkooka.environment.EnvironmentValueName;
import walkingkooka.logging.CanLog;
import walkingkooka.logging.CanLogs;
import walkingkooka.logging.LoggingLevel;
import walkingkooka.net.email.EmailAddress;
import walkingkooka.net.http.server.hateos.FakeHateosHandlerContext;
import walkingkooka.net.http.server.hateos.HateosHandlerContext;
import walkingkooka.plugin.FakeProviderContext;
import walkingkooka.plugin.ProviderContexts;
import walkingkooka.spreadsheet.SpreadsheetContext;
import walkingkooka.spreadsheet.engine.FakeSpreadsheetEngine;
import walkingkooka.spreadsheet.engine.SpreadsheetEngine;
import walkingkooka.spreadsheet.environment.FakeSpreadsheetEnvironmentContext;
import walkingkooka.spreadsheet.environment.SpreadsheetEnvironmentContext;
import walkingkooka.spreadsheet.environment.SpreadsheetEnvironmentContexts;
import walkingkooka.spreadsheet.meta.FakeSpreadsheetMetadataContext;
import walkingkooka.spreadsheet.meta.HasSpreadsheetMetadataTesting;
import walkingkooka.spreadsheet.meta.SpreadsheetId;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadata;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadataContext;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadataContexts;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadataPropertyName;
import walkingkooka.spreadsheet.meta.store.SpreadsheetMetadataStore;
import walkingkooka.spreadsheet.meta.store.SpreadsheetMetadataStores;
import walkingkooka.spreadsheet.provider.SpreadsheetProviderContexts;
import walkingkooka.spreadsheet.store.SpreadsheetLabelStore;
import walkingkooka.spreadsheet.store.SpreadsheetLabelStores;
import walkingkooka.spreadsheet.store.repo.FakeSpreadsheetStoreRepository;
import walkingkooka.spreadsheet.store.repo.SpreadsheetStoreRepositories;
import walkingkooka.spreadsheet.store.repo.SpreadsheetStoreRepository;
import walkingkooka.storage.StorageContextTesting;
import walkingkooka.storage.StorageEnvironmentContexts;
import walkingkooka.store.StoreWatcher;
import walkingkooka.terminal.TerminalContext;
import walkingkooka.terminal.TerminalId;
import walkingkooka.terminal.server.FakeTerminalServerContext;
import walkingkooka.terminal.server.TerminalServerContext;
import walkingkooka.text.printer.Printers;
import walkingkooka.text.printer.TreePrintableTesting;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContextObjectPostProcessor;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContextPreProcessor;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public final class SpreadsheetServerContextBasicTest implements SpreadsheetServerContextTesting2<SpreadsheetServerContextBasic>,
    ToStringTesting,
    HasSpreadsheetMetadataTesting,
    StorageContextTesting,
    TreePrintableTesting {

    private final static SpreadsheetEngine SPREADSHEET_ENGINE = new FakeSpreadsheetEngine() {
        @Override
        public String toString() {
            return FakeSpreadsheetEngine.class.getSimpleName();
        }
    };

    private final static Function<SpreadsheetId, Optional<SpreadsheetStoreRepository>> SPREADSHEET_ID_TO_SPREADSHEET_STORE_REPOSITORY = (i) -> Optional.of(SpreadsheetStoreRepositories.fake());

    private final static SpreadsheetMetadataContext SPREADSHEET_METADATA_CONTEXT = new FakeSpreadsheetMetadataContext() {
        @Override
        public String toString() {
            return FakeSpreadsheetMetadataContext.class.getSimpleName();
        }
    };

    private final static HateosHandlerContext HATEOS_HANDLER_CONTEXT = new FakeHateosHandlerContext() {
        @Override
        public HateosHandlerContext setObjectPostProcessor(final JsonNodeMarshallContextObjectPostProcessor processor) {
            return this;
        }

        @Override
        public HateosHandlerContext setPreProcessor(final JsonNodeUnmarshallContextPreProcessor processor) {
            return this;
        }

        @Override
        public String toString() {
            return FakeHateosHandlerContext.class.getSimpleName();
        }
    };

    // with.............................................................................................................

    @Test
    public void testWithNullMediaTypeDetectorFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetServerContextBasic.with(
                null,
                MULTIPLIER,
                SPREADSHEET_ENGINE,
                SPREADSHEET_ID_TO_SPREADSHEET_STORE_REPOSITORY,
                SPREADSHEET_PROVIDER,
                CURRENCY_LOCALE_CONTEXT,
                SPREADSHEET_ENVIRONMENT_CONTEXT,
                SPREADSHEET_METADATA_CONTEXT,
                HATEOS_HANDLER_CONTEXT,
                PROVIDER_CONTEXT,
                TERMINAL_SERVER_CONTEXT
            )
        );
    }

    @Test
    public void testWithNullMultiplierFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetServerContextBasic.with(
                MEDIA_TYPE_DETECTOR,
                null,
                SPREADSHEET_ENGINE,
                SPREADSHEET_ID_TO_SPREADSHEET_STORE_REPOSITORY,
                SPREADSHEET_PROVIDER,
                CURRENCY_LOCALE_CONTEXT,
                SPREADSHEET_ENVIRONMENT_CONTEXT,
                SPREADSHEET_METADATA_CONTEXT,
                HATEOS_HANDLER_CONTEXT,
                PROVIDER_CONTEXT,
                TERMINAL_SERVER_CONTEXT
            )
        );
    }

    @Test
    public void testWithNullSpreadsheetEngineFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetServerContextBasic.with(
                MEDIA_TYPE_DETECTOR,
                MULTIPLIER,
                null,
                SPREADSHEET_ID_TO_SPREADSHEET_STORE_REPOSITORY,
                SPREADSHEET_PROVIDER,
                CURRENCY_LOCALE_CONTEXT,
                SPREADSHEET_ENVIRONMENT_CONTEXT,
                SPREADSHEET_METADATA_CONTEXT,
                HATEOS_HANDLER_CONTEXT,
                PROVIDER_CONTEXT,
                TERMINAL_SERVER_CONTEXT
            )
        );
    }

    @Test
    public void testWithNullSpreadsheetIdToSpreadsheetServerRepositoryFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetServerContextBasic.with(
                MEDIA_TYPE_DETECTOR,
                MULTIPLIER,
                SPREADSHEET_ENGINE,
                null,
                SPREADSHEET_PROVIDER,
                CURRENCY_LOCALE_CONTEXT,
                SPREADSHEET_ENVIRONMENT_CONTEXT,
                SPREADSHEET_METADATA_CONTEXT,
                HATEOS_HANDLER_CONTEXT,
                PROVIDER_CONTEXT,
                TERMINAL_SERVER_CONTEXT
            )
        );
    }

    @Test
    public void testWithNullSpreadsheetProviderFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetServerContextBasic.with(
                MEDIA_TYPE_DETECTOR,
                MULTIPLIER,
                SPREADSHEET_ENGINE,
                SPREADSHEET_ID_TO_SPREADSHEET_STORE_REPOSITORY,
                null,
                CURRENCY_LOCALE_CONTEXT,
                SPREADSHEET_ENVIRONMENT_CONTEXT,
                SPREADSHEET_METADATA_CONTEXT,
                HATEOS_HANDLER_CONTEXT,
                PROVIDER_CONTEXT,
                TERMINAL_SERVER_CONTEXT
            )
        );
    }

    @Test
    public void testWithNullCurrencyLocaleContextFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetServerContextBasic.with(
                MEDIA_TYPE_DETECTOR,
                MULTIPLIER,
                SPREADSHEET_ENGINE,
                SPREADSHEET_ID_TO_SPREADSHEET_STORE_REPOSITORY,
                SPREADSHEET_PROVIDER,
                null,
                SPREADSHEET_ENVIRONMENT_CONTEXT,
                SPREADSHEET_METADATA_CONTEXT,
                HATEOS_HANDLER_CONTEXT,
                PROVIDER_CONTEXT,
                TERMINAL_SERVER_CONTEXT
            )
        );
    }

    @Test
    public void testWithNullEnvironmentContextFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetServerContextBasic.with(
                MEDIA_TYPE_DETECTOR,
                MULTIPLIER,
                SPREADSHEET_ENGINE,
                SPREADSHEET_ID_TO_SPREADSHEET_STORE_REPOSITORY,
                SPREADSHEET_PROVIDER,
                CURRENCY_LOCALE_CONTEXT,
                null,
                SPREADSHEET_METADATA_CONTEXT,
                HATEOS_HANDLER_CONTEXT,
                PROVIDER_CONTEXT,
                TERMINAL_SERVER_CONTEXT
            )
        );
    }

    @Test
    public void testWithNullSpreadsheetMetadataContextFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetServerContextBasic.with(
                MEDIA_TYPE_DETECTOR,
                MULTIPLIER,
                SPREADSHEET_ENGINE,
                SPREADSHEET_ID_TO_SPREADSHEET_STORE_REPOSITORY,
                SPREADSHEET_PROVIDER,
                CURRENCY_LOCALE_CONTEXT,
                SPREADSHEET_ENVIRONMENT_CONTEXT,
                null,
                HATEOS_HANDLER_CONTEXT,
                PROVIDER_CONTEXT,
                TERMINAL_SERVER_CONTEXT
            )
        );
    }

    @Test
    public void testWithNullHateosHandlerContextFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetServerContextBasic.with(
                MEDIA_TYPE_DETECTOR,
                MULTIPLIER,
                SPREADSHEET_ENGINE,
                SPREADSHEET_ID_TO_SPREADSHEET_STORE_REPOSITORY,
                SPREADSHEET_PROVIDER,
                CURRENCY_LOCALE_CONTEXT,
                SPREADSHEET_ENVIRONMENT_CONTEXT,
                SPREADSHEET_METADATA_CONTEXT,
                null,
                PROVIDER_CONTEXT,
                TERMINAL_SERVER_CONTEXT
            )
        );
    }

    @Test
    public void testWithNullProviderContextFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetServerContextBasic.with(
                MEDIA_TYPE_DETECTOR,
                MULTIPLIER,
                SPREADSHEET_ENGINE,
                SPREADSHEET_ID_TO_SPREADSHEET_STORE_REPOSITORY,
                SPREADSHEET_PROVIDER,
                CURRENCY_LOCALE_CONTEXT,
                SPREADSHEET_ENVIRONMENT_CONTEXT,
                SPREADSHEET_METADATA_CONTEXT,
                HATEOS_HANDLER_CONTEXT,
                null,
                TERMINAL_SERVER_CONTEXT
            )
        );
    }

    @Test
    public void testWithNullTerminalServerContextFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetServerContextBasic.with(
                MEDIA_TYPE_DETECTOR,
                MULTIPLIER,
                SPREADSHEET_ENGINE,
                SPREADSHEET_ID_TO_SPREADSHEET_STORE_REPOSITORY,
                SPREADSHEET_PROVIDER,
                CURRENCY_LOCALE_CONTEXT,
                SPREADSHEET_ENVIRONMENT_CONTEXT,
                SPREADSHEET_METADATA_CONTEXT,
                HATEOS_HANDLER_CONTEXT,
                PROVIDER_CONTEXT,
                null
            )
        );
    }

    // serverUrl........................................................................................................

    @Test
    public void testServerUrl() {
        this.serverUrlAndCheck(
            this.createContext(),
            SERVER_URL
        );
    }

    // createSpreadsheetContext.........................................................................................

    @Test
    public void testCreateEmptySpreadsheet() {
        final SpreadsheetServerContext spreadsheetServerContext = this.createContext();
        final SpreadsheetContext spreadsheetContext = spreadsheetServerContext.createEmptySpreadsheet(OPTIONAL_LOCALE);
        this.checkNotEquals(
            null,
            spreadsheetContext
        );

        this.userAndCheck(
            spreadsheetContext,
            USER
        );

        this.localeAndCheck(
            spreadsheetContext,
            LOCALE
        );
    }

    @Test
    public void testCreateEmptySpreadsheetEnvironmentValueSpreadsheetIdReplaced() {
        final SpreadsheetId spreadsheetId = SpreadsheetId.with(0x9999);

        final SpreadsheetEnvironmentContext spreadsheetEnvironmentContext = SPREADSHEET_ENVIRONMENT_CONTEXT.cloneEnvironment();
        spreadsheetEnvironmentContext.setEnvironmentValue(
            SpreadsheetEnvironmentContext.SPREADSHEET_ID,
            spreadsheetId
        );

        final SpreadsheetServerContext spreadsheetServerContext = this.createContext(
            SpreadsheetEnvironmentContexts.basic(
                SPREADSHEET_METADATA_LOADER,
                Cast.to(STORAGE),
                spreadsheetEnvironmentContext
            )
        );

        final SpreadsheetContext spreadsheetContext = spreadsheetServerContext.createEmptySpreadsheet(OPTIONAL_LOCALE);
        this.checkNotEquals(
            null,
            spreadsheetContext
        );

        this.spreadsheetIdAndCheck(
            spreadsheetContext,
            SpreadsheetId.with(1)
        );

        // original EnvironmentContext and SpreadsheetServerContext not changed.
        this.environmentValueAndCheck(
            spreadsheetEnvironmentContext,
            SpreadsheetEnvironmentContext.SPREADSHEET_ID,
            spreadsheetId
        );

        this.spreadsheetIdAndCheck(
            spreadsheetServerContext,
            spreadsheetId
        );

        this.userAndCheck(
            spreadsheetContext,
            USER
        );

        this.localeAndCheck(
            spreadsheetContext,
            LOCALE
        );
    }

    @Test
    public void testCreateEmptySpreadsheetTwice() {
        final SpreadsheetServerContext spreadsheetServerContext = this.createContext(USER);

        final SpreadsheetContext spreadsheetContext1 = spreadsheetServerContext.createEmptySpreadsheet(OPTIONAL_LOCALE);
        this.checkNotEquals(
            null,
            spreadsheetContext1
        );

        spreadsheetServerContext.setUser(
            Optional.of(DIFFERENT_USER)
        );
        final SpreadsheetContext spreadsheetContext2 = spreadsheetServerContext.createEmptySpreadsheet(OPTIONAL_LOCALE);
        this.checkNotEquals(
            null,
            spreadsheetContext2
        );

        this.userAndCheck(
            spreadsheetContext1,
            USER
        );

        this.localeAndCheck(
            spreadsheetContext1,
            LOCALE
        );

        this.userAndCheck(
            spreadsheetContext2,
            DIFFERENT_USER
        );

        this.localeAndCheck(
            spreadsheetContext2,
            LOCALE
        );
    }

    @Test
    public void testAddMetadataWatcherAndCreateEmptySpreadsheet() {
        final SpreadsheetServerContext spreadsheetServerContext = this.createContext();

        this.fired = false;

        spreadsheetServerContext.addMetadataWatcher(
            new StoreWatcher<SpreadsheetMetadata>() {
                @Override
                public void onValueChange(final Optional<SpreadsheetMetadata> oldValue,
                                          final Optional<SpreadsheetMetadata> newValue) {
                    checkEquals(
                        Optional.empty(),
                        oldValue,
                        "oldValue"
                    );
                    checkNotEquals(
                        Optional.empty(),
                        newValue,
                        "newValue"
                    );

                    SpreadsheetServerContextBasicTest.this.fired = true;
                }
            }
        );

        final SpreadsheetContext spreadsheetContext = spreadsheetServerContext.createEmptySpreadsheet(OPTIONAL_LOCALE);

        this.checkEquals(
            true,
            this.fired,
            "fired"
        );

        this.checkNotEquals(
            null,
            spreadsheetContext
        );

        this.userAndCheck(
            spreadsheetContext,
            USER
        );

        this.localeAndCheck(
            spreadsheetContext,
            LOCALE
        );
    }

    private boolean fired;

    // createSpreadsheetContext.........................................................................................

    @Test
    public void testCreateSpreadsheetContext() {
        final SpreadsheetServerContextBasic context = this.createContext();

        final SpreadsheetContext spreadsheetContext1 = context.createSpreadsheetContext();

        this.spreadsheetIdAndCheck(
            spreadsheetContext1,
            SPREADSHEET_ID
        );

        final SpreadsheetContext spreadsheetContext2 = context.createSpreadsheetContext();

        this.spreadsheetIdAndCheck(
            spreadsheetContext2,
            SPREADSHEET_ID
        );

        assertNotSame(
            spreadsheetContext1,
            spreadsheetContext2
        );
    }

    // spreadsheetContext...............................................................................................

    @Test
    public void testSpreadsheetContextWithMissingSpreadsheetId() {
        final SpreadsheetServerContext context = this.createContext();

        this.checkNotEquals(
            null,
            context.spreadsheetContext(
                SpreadsheetId.with(404)
            )
        );
    }

    @Test
    public void testSpreadsheetContextAfterSaveMetadata() {
        final SpreadsheetServerContextBasic spreadsheetServerContext = this.createContext();

        final SpreadsheetMetadata spreadsheetMetadata = spreadsheetServerContext.saveMetadata(
            SPREADSHEET_METADATA
        );

        final SpreadsheetId spreadsheetId = spreadsheetMetadata.getOrFail(SpreadsheetMetadataPropertyName.SPREADSHEET_ID);

        final SpreadsheetContext spreadsheetContext = spreadsheetServerContext.spreadsheetContextOrFail(spreadsheetId);

        this.checkNotEquals(
            null,
            spreadsheetContext,
            () -> "spreadsheetId " + spreadsheetId + " " + spreadsheetContext
        );

        this.spreadsheetMetadataAndCheck(
            spreadsheetContext,
            spreadsheetMetadata
        );

        // SpreadsheetContext should be cached
        this.spreadsheetContextAndCheck(
            spreadsheetServerContext,
            spreadsheetId,
            spreadsheetContext
        );
    }

    @Test
    public void testSpreadsheetContextAfterCreateEmptySpreadsheet() {
        final SpreadsheetServerContextBasic spreadsheetServerContext = this.createContext();

        final SpreadsheetContext spreadsheetContext = spreadsheetServerContext.createEmptySpreadsheet(OPTIONAL_LOCALE);
        this.checkNotEquals(
            null,
            spreadsheetContext
        );

        this.spreadsheetContextAndCheck(
            spreadsheetServerContext,
            spreadsheetContext.spreadsheetIdOrFail(),
            spreadsheetContext
        );
    }

    // EnvironmentContext...............................................................................................

    @Test
    public void testSetEnvironmentContextWithDifferent() {
        final SpreadsheetServerContext before = SpreadsheetServerContextBasic.with(
            MEDIA_TYPE_DETECTOR,
            MULTIPLIER,
            SPREADSHEET_ENGINE,
            SPREADSHEET_ID_TO_SPREADSHEET_STORE_REPOSITORY,
            SPREADSHEET_PROVIDER,
            CURRENCY_LOCALE_CONTEXT,
            SPREADSHEET_ENVIRONMENT_CONTEXT,
            SPREADSHEET_METADATA_CONTEXT,
            HATEOS_HANDLER_CONTEXT,
            ProviderContexts.basic(
                STORAGE_CONTEXT
            ),
            TERMINAL_SERVER_CONTEXT
        );


        final SpreadsheetServerContext after = before.setEnvironmentContext(DIFFERENT_ENVIRONMENT_CONTEXT);
        this.checkNotEquals(
            before,
            after
        );
    }

    // locale...........................................................................................................

    @Test
    public void testLocale() {
        this.localeAndCheck(
            this.createContext(
                new FakeSpreadsheetEnvironmentContext() {
                    @Override
                    public Locale locale() {
                        return DIFFERENT_LOCALE;
                    }

                    @Override
                    public <T> Optional<T> environmentValue(final EnvironmentValueName<T> name) {
                        checkEquals(LOCALE, name);
                        return Optional.of(
                            Cast.to(DIFFERENT_LOCALE)
                        );
                    }
                }
            ),
            DIFFERENT_LOCALE
        );
    }

    @Test
    public void testSetLocale() {
        final SpreadsheetServerContextBasic context = this.createContext();
        this.localeAndCheck(
            context,
            LOCALE
        );

        context.setLocale(DIFFERENT_LOCALE);

        this.localeAndCheck(
            context,
            DIFFERENT_LOCALE
        );
    }

    // user...........................................................................................................

    @Test
    public void testUser() {
        final SpreadsheetEnvironmentContext spreadsheetEnvironmentContext = SpreadsheetEnvironmentContexts.basic(
            SPREADSHEET_METADATA_LOADER,
            STORAGE_SPREADSHEET_STORAGE_CONTEXT,
            SPREADSHEET_ENVIRONMENT_CONTEXT.cloneEnvironment()
        );
        spreadsheetEnvironmentContext.setUser(
            Optional.of(DIFFERENT_USER)
        );

        this.userAndCheck(
            this.createContext(spreadsheetEnvironmentContext),
            DIFFERENT_USER
        );
    }

    @Test
    public void testSetUser() {
        final SpreadsheetServerContextBasic context = this.createContext();
        this.userAndCheck(
            context,
            USER
        );

        this.setUserAndCheck(
            context,
            DIFFERENT_USER
        );
    }

    // logXXX...........................................................................................................

    private final static String MESSAGE1 = "Message111";
    private final static String MESSAGE2 = "Message222";
    private final static String MESSAGE3 = "Message333";
    private final static String MESSAGE4 = "Message444";

    @Test
    public void testLogDisabled() {
        final SpreadsheetServerContextBasic context = this.createContext(
            CanLogs.fake()
        );

        this.isLoggingEnabledAndCheck(
            context,
            LoggingLevel.DEBUG,
            false
        );

        context.debug(MESSAGE1);
    }

    @Test
    public void testLogEnabled() {
        final StringBuilder b = new StringBuilder();

        final SpreadsheetServerContextBasic context = this.createContext(b);
        context.setLoggingLevel(LoggingLevel.DEBUG);

        this.isLoggingEnabledAndCheck(
            context,
            LoggingLevel.DEBUG,
            true
        );

        context.debug(MESSAGE1);

        this.checkEquals(
            "environment DEBUG environmentValue loggingLevel change NONE to DEBUG\n" +
                "DEBUG Message111\n",
            b.toString()
        );
    }

    @Test
    public void testLoggingLevelChanged() {
        final StringBuilder b = new StringBuilder();

        final SpreadsheetServerContextBasic context = this.createContext(b);

        context.setLoggingLevel(LoggingLevel.INFO);
        context.debug(MESSAGE1);
        context.info(MESSAGE2);

        context.setLoggingLevel(LoggingLevel.WARN);
        context.warn(MESSAGE3);

        context.setLoggingLevel(LoggingLevel.NONE);
        context.warn(MESSAGE4);

        this.checkEquals(
            "INFO " + MESSAGE2 + LINE_ENDING +
                "WARN " + MESSAGE3 + LINE_ENDING,
            b.toString()
        );
    }

    @Override
    public SpreadsheetServerContextBasic createContext() {
        return this.createContext(USER);
    }

    private SpreadsheetServerContextBasic createContext(final EmailAddress user) {
        final SpreadsheetEnvironmentContext context = SPREADSHEET_ENVIRONMENT_CONTEXT.cloneEnvironment();
        context.setUser(
            Optional.of(user)
        );
        context.setEnvironmentValue(
            SpreadsheetEnvironmentContext.SPREADSHEET_ID,
            SPREADSHEET_ID
        );

        return this.createContext(context);
    }

    private SpreadsheetServerContextBasic createContext(final StringBuilder b) {
        return this.createContext(
            CanLogs.printer(
                Printers.stringBuilder(
                    b,
                    LINE_ENDING
                )
            )
        );
    }

    private SpreadsheetServerContextBasic createContext(final CanLog canLog) {
        return this.createContext(
            SpreadsheetEnvironmentContexts.basic(
                SPREADSHEET_METADATA_LOADER,
                Cast.to(STORAGE),
                StorageEnvironmentContexts.basic(
                    SPREADSHEET_ENVIRONMENT_CONTEXT.cloneEnvironment()
                        .environment()
                        .setCanLog(canLog)
                        .environmentContext()
                        .cloneEnvironment()
                )
            )
        );
    }

    private SpreadsheetServerContextBasic createContext(final SpreadsheetEnvironmentContext spreadsheetEnvironmentContext) {
        final SpreadsheetMetadataStore spreadsheetMetadataStore = SpreadsheetMetadataStores.treeMap();

        return SpreadsheetServerContextBasic.with(
            MEDIA_TYPE_DETECTOR,
            MULTIPLIER,
            SPREADSHEET_ENGINE,
            (id) -> Optional.of(
                new FakeSpreadsheetStoreRepository() {

                    @Override
                    public SpreadsheetLabelStore labels() {
                        return SpreadsheetLabelStores.fake();
                    }

                    @Override
                    public SpreadsheetMetadataStore metadatas() {
                        return spreadsheetMetadataStore;
                    }
                }
            ),
            SPREADSHEET_PROVIDER,
            CURRENCY_LOCALE_CONTEXT,
            spreadsheetEnvironmentContext,
            SpreadsheetMetadataContexts.basic(
                (u, l) -> {
                    final SpreadsheetMetadata metadata = SpreadsheetMetadata.EMPTY.set(
                        SpreadsheetMetadataPropertyName.LOCALE,
                        l.get()
                    ).set(
                        SpreadsheetMetadataPropertyName.AUDIT_INFO,
                        AuditInfo.create(
                            u,
                            LocalDateTime.MIN
                        )
                    );
                    return spreadsheetMetadataStore.save(metadata);
                },
                spreadsheetMetadataStore
            ),
            HATEOS_HANDLER_CONTEXT,
            SpreadsheetProviderContexts.spreadsheet(
                MEDIA_TYPE_DETECTOR,
                MULTIPLIER,
                STORAGE,
                CURRENCY_LOCALE_CONTEXT,
                SpreadsheetMetadata.EMPTY.set(
                    SpreadsheetMetadataPropertyName.LOCALE,
                    LOCALE
                ).set(
                    SpreadsheetMetadataPropertyName.DATE_OFFSET,
                    DATE_OFFSET
                ).set(
                    SpreadsheetMetadataPropertyName.DATE_FORMATTER,
                    SPREADSHEET_METADATA.getOrFail(SpreadsheetMetadataPropertyName.DATE_FORMATTER)
                ).set(
                    SpreadsheetMetadataPropertyName.DATE_PARSER,
                    SPREADSHEET_METADATA.getOrFail(SpreadsheetMetadataPropertyName.DATE_PARSER)
                ).set(
                    SpreadsheetMetadataPropertyName.DATE_TIME_FORMATTER,
                    SPREADSHEET_METADATA.getOrFail(SpreadsheetMetadataPropertyName.DATE_TIME_FORMATTER)
                ).set(
                    SpreadsheetMetadataPropertyName.DATE_TIME_PARSER,
                    SPREADSHEET_METADATA.getOrFail(SpreadsheetMetadataPropertyName.DATE_TIME_PARSER)
                ).set(
                    SpreadsheetMetadataPropertyName.DECIMAL_NUMBER_DIGIT_COUNT,
                    DECIMAL_NUMBER_DIGIT_COUNT
                ).set(
                    SpreadsheetMetadataPropertyName.DEFAULT_YEAR,
                    DEFAULT_YEAR
                ).set(
                    SpreadsheetMetadataPropertyName.ERROR_FORMATTER,
                    SPREADSHEET_METADATA.getOrFail(SpreadsheetMetadataPropertyName.ERROR_FORMATTER)
                ).set(
                    SpreadsheetMetadataPropertyName.EXPRESSION_NUMBER_KIND,
                    EXPRESSION_NUMBER_KIND
                ).set(
                    SpreadsheetMetadataPropertyName.NUMBER_FORMATTER,
                    SPREADSHEET_METADATA.getOrFail(SpreadsheetMetadataPropertyName.NUMBER_FORMATTER)
                ).set(
                    SpreadsheetMetadataPropertyName.NUMBER_PARSER,
                    SPREADSHEET_METADATA.getOrFail(SpreadsheetMetadataPropertyName.NUMBER_PARSER)
                ).set(
                    SpreadsheetMetadataPropertyName.PRECISION,
                    MATH_CONTEXT.getPrecision()
                ).set(
                    SpreadsheetMetadataPropertyName.ROUNDING_MODE,
                    MATH_CONTEXT.getRoundingMode()
                ).set(
                    SpreadsheetMetadataPropertyName.TEXT_FORMATTER,
                    SPREADSHEET_METADATA.getOrFail(SpreadsheetMetadataPropertyName.TEXT_FORMATTER)
                ).set(
                    SpreadsheetMetadataPropertyName.TIME_FORMATTER,
                    SPREADSHEET_METADATA.getOrFail(SpreadsheetMetadataPropertyName.TIME_FORMATTER)
                ).set(
                    SpreadsheetMetadataPropertyName.TIME_PARSER,
                    SPREADSHEET_METADATA.getOrFail(SpreadsheetMetadataPropertyName.TIME_PARSER)
                ).set(
                    SpreadsheetMetadataPropertyName.TWO_DIGIT_YEAR,
                    TWO_DIGIT_YEAR
                ).set(
                    SpreadsheetMetadataPropertyName.VALUE_SEPARATOR,
                    VALUE_SEPARATOR
                ).spreadsheetEnvironmentContext(
                    SPREADSHEET_ENVIRONMENT_CONTEXT.cloneEnvironment()
                ),
                JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT
            ),
            new FakeTerminalServerContext() {

                @Override
                public Optional<TerminalContext> terminalContext(final TerminalId id) {
                    Objects.requireNonNull(id, "id");
                    throw new UnsupportedOperationException();
                }

                @Override
                public TerminalServerContext removeTerminalContext(final TerminalId id) {
                    Objects.requireNonNull(id, "id");
                    throw new UnsupportedOperationException();
                }
            }
        );
    }

    // toString.........................................................................................................

    @Test
    public void testToString() {
        this.toStringAndCheck(
            SpreadsheetServerContextBasic.with(
                MEDIA_TYPE_DETECTOR,
                MULTIPLIER,
                SPREADSHEET_ENGINE,
                SPREADSHEET_ID_TO_SPREADSHEET_STORE_REPOSITORY,
                SPREADSHEET_PROVIDER,
                CURRENCY_LOCALE_CONTEXT,
                SPREADSHEET_ENVIRONMENT_CONTEXT,
                SPREADSHEET_METADATA_CONTEXT,
                HATEOS_HANDLER_CONTEXT,
                PROVIDER_CONTEXT,
                TERMINAL_SERVER_CONTEXT
            ),
            "mediaTypeDetector=application/octet-stream multiplier=walkingkooka.tree.expression.convert.BasicMultiplyBinaryNumberConverterFunction spreadsheetEngine=FakeSpreadsheetEngine currencyLocaleContext=JRE ReadOnly JRE en-AU spreadsheetEnvironmentContext={charset=UTF-8, currency=AUD, currentWorkingDirectory=/current1/working2/directory3, homeDirectory=/users/user123@example.com, indentation=\"  \", lineEnding=\"\\n\", locale=en_AU, loggingLevel=NONE, serverUrl=https://example.com, timeOffset=Z, user=user123@example.com} spreadsheetMetadataContext=FakeSpreadsheetMetadataContext hateosHandlerContext=FakeHateosHandlerContext spreadsheetProvider=spreadsheetComparatorProvider=[https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/background-color background-color, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/border-bottom-color border-bottom-color, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/border-color border-color, https://github.co"
        );
    }

    // HasEnvironmentContext............................................................................................

    @Test
    @Override
    public void testEnvironmentContext() {
        final SpreadsheetEnvironmentContext spreadsheetEnvironmentContext = SpreadsheetEnvironmentContexts.fake();

        this.environmentContextAndCheck(
            this.createContext(spreadsheetEnvironmentContext),
            spreadsheetEnvironmentContext
        );
    }

    // TreePrintable....................................................................................................

    @Test
    public void testPrintTree() {
        this.treePrintAndCheck(
            SpreadsheetServerContextBasic.with(
                MEDIA_TYPE_DETECTOR,
                MULTIPLIER,
                SPREADSHEET_ENGINE,
                SPREADSHEET_ID_TO_SPREADSHEET_STORE_REPOSITORY,
                SPREADSHEET_PROVIDER,
                CURRENCY_LOCALE_CONTEXT,
                SPREADSHEET_ENVIRONMENT_CONTEXT,
                new TestSpreadsheetMetadataContext(),
                new TestHateosHandlerContext(),
                new TestProviderContext(),
                new TestTerminalServerContext()
            ),
            "SpreadsheetServerContextBasic\n" +
                "  mediaTypeDetector\n" +
                "    application/octet-stream (walkingkooka.net.header.MediaTypeDetectorBinary)\n" +
                "  currencyLocaleContext\n" +
                "    JRE ReadOnly JRE en-AU (walkingkooka.currency.CurrencyLocaleContextReadOnly)\n" +
                "  spreadsheetEnvironmentContext\n" +
                "    SpreadsheetEnvironmentContextReadOnly\n" +
                "      SpreadsheetEnvironmentContextBasic\n" +
                "        environment\n" +
                "          StorageEnvironmentContextBasic\n" +
                "            EnvironmentContextSharedMap\n" +
                "              charset\n" +
                "                UTF-8 (sun.nio.cs.UTF_8)\n" +
                "              currency\n" +
                "                AUD (java.util.Currency)\n" +
                "              currentWorkingDirectory\n" +
                "                /current1/working2/directory3\n" +
                "              homeDirectory\n" +
                "                /users/user123@example.com\n" +
                "              indentation\n" +
                "                \"  \" (walkingkooka.text.Indentation)\n" +
                "              lineEnding\n" +
                "                \"\\n\"\n" +
                "              locale\n" +
                "                en_AU (java.util.Locale)\n" +
                "              loggingLevel\n" +
                "                NONE\n" +
                "              now\n" +
                "                1999-12-31T12:58:59 (java.time.LocalDateTime)\n" +
                "              serverUrl\n" +
                "                https://example.com (walkingkooka.net.AbsoluteUrl)\n" +
                "              timeOffset\n" +
                "                Z (java.time.ZoneOffset)\n" +
                "              user\n" +
                "                user123@example.com (walkingkooka.net.email.EmailAddress)\n" +
                "        spreadsheetMetadataLoader\n" +
                "          SpreadsheetMetadataLoaderEmpty (walkingkooka.spreadsheet.meta.SpreadsheetMetadataLoaderEmpty)\n" +
                "        storage\n" +
                "          {} (walkingkooka.storage.StorageShared2Empty)\n" +
                "  spreadsheetMetadataContext\n" +
                "    TestSpreadsheetMetadataContext (walkingkooka.spreadsheet.server.SpreadsheetServerContextBasicTest$TestSpreadsheetMetadataContext)\n" +
                "  hateosHandlerContext\n" +
                "    TestHateosHandlerContext (walkingkooka.spreadsheet.server.SpreadsheetServerContextBasicTest$TestHateosHandlerContext)\n" +
                "  spreadsheetProvider\n" +
                "    SpreadsheetProviderBasic\n" +
                "      comparatorProvider\n" +
                "        [https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/background-color background-color, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/border-bottom-color border-bottom-color, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/border-color border-color, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/border-left-color border-left-color, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/border-right-color border-right-color, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/border-top-color border-top-color, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/color color, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/currency currency, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/custom-list custom-list, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/custom-list-case-insensitive custom-list-case-insensitive, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/date date, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/date-time date-time, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/day-of-month day-of-month, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/day-of-week day-of-week, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/error error, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/formatter formatter, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/hour-of-am-pm hour-of-am-pm, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/hour-of-day hour-of-day, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/locale locale, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/minute-of-hour minute-of-hour, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/month-of-year month-of-year, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/nano-of-second nano-of-second, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/number number, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/outline-color outline-color, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/parser parser, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/seconds-of-minute seconds-of-minute, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/text text, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/text-case-insensitive text-case-insensitive, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/text-decoration-color text-decoration-color, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/text-with-numbers text-with-numbers, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/text-with-numbers-case-insensitive text-with-numbers-case-insensitive, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/time time, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/validator validator, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/value-type value-type, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetComparator/year year] (walkingkooka.spreadsheet.compare.provider.AliasesSpreadsheetComparatorProvider)\n" +
                "      converterProvider\n" +
                "        [https://github.com/mP1/walkingkooka-spreadsheet/Converter/binary binary, https://github.com/mP1/walkingkooka-spreadsheet/Converter/binary-to-text binary-to-text, https://github.com/mP1/walkingkooka-spreadsheet/Converter/boolean boolean, https://github.com/mP1/walkingkooka-spreadsheet/Converter/boolean-to-text boolean-to-text, https://github.com/mP1/walkingkooka-spreadsheet/Converter/collection collection, https://github.com/mP1/walkingkooka-spreadsheet/Converter/collection-to collection-to, https://github.com/mP1/walkingkooka-spreadsheet/Converter/collection-to-list collection-to-list, https://github.com/mP1/walkingkooka-spreadsheet/Converter/color color, https://github.com/mP1/walkingkooka-spreadsheet/Converter/color-to-number color-to-number, https://github.com/mP1/walkingkooka-spreadsheet/Converter/csv csv, https://github.com/mP1/walkingkooka-spreadsheet/Converter/currency currency, https://github.com/mP1/walkingkooka-spreadsheet/Converter/currency-code-to-currency currency-code-to-currency, https://github.com/mP1/walkingkooka-spreadsheet/Converter/currency-value-to currency-value-to, https://github.com/mP1/walkingkooka-spreadsheet/Converter/currency-value-to-number currency-value-to-number, https://github.com/mP1/walkingkooka-spreadsheet/Converter/date-time date-time, https://github.com/mP1/walkingkooka-spreadsheet/Converter/date-time-symbols date-time-symbols, https://github.com/mP1/walkingkooka-spreadsheet/Converter/decimal-number-symbols decimal-number-symbols, https://github.com/mP1/walkingkooka-spreadsheet/Converter/environment environment, https://github.com/mP1/walkingkooka-spreadsheet/Converter/environment-to-binary environment-to-binary, https://github.com/mP1/walkingkooka-spreadsheet/Converter/environment-to-text environment-to-text, https://github.com/mP1/walkingkooka-spreadsheet/Converter/error-throwing error-throwing, https://github.com/mP1/walkingkooka-spreadsheet/Converter/error-to-error error-to-error, https://github.com/mP1/walkingkooka-spreadsheet/Converter/error-to-number error-to-number, https://github.com/mP1/walkingkooka-spreadsheet/Converter/expression expression, https://github.com/mP1/walkingkooka-spreadsheet/Converter/form-and-validation form-and-validation, https://github.com/mP1/walkingkooka-spreadsheet/Converter/format-pattern-to-string format-pattern-to-string, https://github.com/mP1/walkingkooka-spreadsheet/Converter/json json, https://github.com/mP1/walkingkooka-spreadsheet/Converter/json-node-to json-node-to, https://github.com/mP1/walkingkooka-spreadsheet/Converter/locale locale, https://github.com/mP1/walkingkooka-spreadsheet/Converter/locale-to-text locale-to-text, https://github.com/mP1/walkingkooka-spreadsheet/Converter/logging logging, https://github.com/mP1/walkingkooka-spreadsheet/Converter/net net, https://github.com/mP1/walkingkooka-spreadsheet/Converter/never never, https://github.com/mP1/walkingkooka-spreadsheet/Converter/null-to-number null-to-number, https://github.com/mP1/walkingkooka-spreadsheet/Converter/number number, https://github.com/mP1/walkingkooka-spreadsheet/Converter/number-to-color number-to-color, https://github.com/mP1/walkingkooka-spreadsheet/Converter/number-to-currency-value number-to-currency-value, https://github.com/mP1/walkingkooka-spreadsheet/Converter/number-to-number number-to-number, https://github.com/mP1/walkingkooka-spreadsheet/Converter/number-to-text number-to-text, https://github.com/mP1/walkingkooka-spreadsheet/Converter/object-to-text object-to-text, https://github.com/mP1/walkingkooka-spreadsheet/Converter/optional-to optional-to, https://github.com/mP1/walkingkooka-spreadsheet/Converter/pipe-string-list pipe-string-list, https://github.com/mP1/walkingkooka-spreadsheet/Converter/plugins plugins, https://github.com/mP1/walkingkooka-spreadsheet/Converter/properties properties, https://github.com/mP1/walkingkooka-spreadsheet/Converter/properties-to-date-time-symbols properties-to-date-time-symbols, https://github.com/mP1/walkingkooka-spreadsheet/Converter/properties-to-decimal-number-symbols properties-to-decimal-number-symbols, https://github.com/mP1/walkingkooka-spreadsheet/Converter/properties-to-spreadsheet-metadata properties-to-spreadsheet-metadata, https://github.com/mP1/walkingkooka-spreadsheet/Converter/properties-to-text-style properties-to-text-style, https://github.com/mP1/walkingkooka-spreadsheet/Converter/semi-colon-string-list semi-colon-string-list, https://github.com/mP1/walkingkooka-spreadsheet/Converter/simple simple, https://github.com/mP1/walkingkooka-spreadsheet/Converter/spreadsheet-cell-set spreadsheet-cell-set, https://github.com/mP1/walkingkooka-spreadsheet/Converter/spreadsheet-id-to-spreadsheet-metadata spreadsheet-id-to-spreadsheet-metadata, https://github.com/mP1/walkingkooka-spreadsheet/Converter/spreadsheet-metadata spreadsheet-metadata, https://github.com/mP1/walkingkooka-spreadsheet/Converter/spreadsheet-metadata-to-text spreadsheet-metadata-to-text, https://github.com/mP1/walkingkooka-spreadsheet/Converter/spreadsheet-selection spreadsheet-selection, https://github.com/mP1/walkingkooka-spreadsheet/Converter/spreadsheet-selection-to-spreadsheet-selection spreadsheet-selection-to-spreadsheet-selection, https://github.com/mP1/walkingkooka-spreadsheet/Converter/spreadsheet-selection-to-text spreadsheet-selection-to-text, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage storage, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-binary-to-storage-value-binary storage-binary-to-storage-value-binary, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-binary-to-storage-value-csv storage-binary-to-storage-value-csv, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-binary-to-storage-value-environment storage-binary-to-storage-value-environment, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-binary-to-storage-value-expression storage-binary-to-storage-value-expression, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-binary-to-storage-value-json storage-binary-to-storage-value-json, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-binary-to-storage-value-pipe-string-list storage-binary-to-storage-value-pipe-string-list, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-binary-to-storage-value-properties storage-binary-to-storage-value-properties, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-binary-to-storage-value-semi-colon-string-list storage-binary-to-storage-value-semi-colon-string-list, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-binary-to-storage-value-tsv storage-binary-to-storage-value-tsv, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-binary-to-storage-value-txt storage-binary-to-storage-value-txt, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-info-list-to-text storage-value-info-list-to-text, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-multi-line-text-csv storage-value-to-multi-line-text-csv, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-multi-line-text-environment storage-value-to-multi-line-text-environment, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-multi-line-text-expression storage-value-to-multi-line-text-expression, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-multi-line-text-json storage-value-to-multi-line-text-json, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-multi-line-text-pipe-string-list storage-value-to-multi-line-text-pipe-string-list, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-multi-line-text-properties storage-value-to-multi-line-text-properties, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-multi-line-text-semi-colon-string-list storage-value-to-multi-line-text-semi-colon-string-list, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-multi-line-text-tsv storage-value-to-multi-line-text-tsv, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-multi-line-text-txt storage-value-to-multi-line-text-txt, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-storage-binary-binary storage-value-to-storage-binary-binary, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-storage-binary-csv storage-value-to-storage-binary-csv, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-storage-binary-environment storage-value-to-storage-binary-environment, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-storage-binary-expression storage-value-to-storage-binary-expression, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-storage-binary-json storage-value-to-storage-binary-json, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-storage-binary-multi-line-text storage-value-to-storage-binary-multi-line-text, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-storage-binary-pipe-string-list storage-value-to-storage-binary-pipe-string-list, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-storage-binary-properties storage-value-to-storage-binary-properties, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-storage-binary-semi-colon-string-list storage-value-to-storage-binary-semi-colon-string-list, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-storage-binary-tsv storage-value-to-storage-binary-tsv, https://github.com/mP1/walkingkooka-spreadsheet/Converter/storage-value-to-storage-binary-txt storage-value-to-storage-binary-txt, https://github.com/mP1/walkingkooka-spreadsheet/Converter/style style, https://github.com/mP1/walkingkooka-spreadsheet/Converter/system system, https://github.com/mP1/walkingkooka-spreadsheet/Converter/template template, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text text, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-node text-node, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-binary text-to-binary, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-boolean-list text-to-boolean-list, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-border text-to-border, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-charset text-to-charset, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-color text-to-color, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-converter-selector text-to-converter-selector, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-csv-string-list text-to-csv-string-list, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-currency text-to-currency, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-currency-code text-to-currency-code, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-currency-exchange-rater-selector text-to-currency-exchange-rater-selector, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-currency-value text-to-currency-value, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-date-list text-to-date-list, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-date-time-list text-to-date-time-list, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-email-address text-to-email-address, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-environment text-to-environment, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-environment-value-name text-to-environment-value-name, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-error text-to-error, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-expression text-to-expression, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-expression-function-selector text-to-expression-function-selector, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-flag text-to-flag, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-form-name text-to-form-name, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-has-host-address text-to-has-host-address, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-host-address text-to-host-address, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-indentation text-to-indentation, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-json-node text-to-json-node, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-json-pointer text-to-json-pointer, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-json-selector text-to-json-selector, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-line-ending text-to-line-ending, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-locale text-to-locale, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-locale-language-tag text-to-locale-language-tag, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-logging-level text-to-logging-level, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-margin text-to-margin, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-media-type text-to-media-type, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-number-list text-to-number-list, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-object text-to-object, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-padding text-to-padding, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-path text-to-path, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-pipe-string-list text-to-pipe-string-list, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-properties text-to-properties, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-semi-colon-string-list text-to-semi-colon-string-list, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-spreadsheet-comparator-selector text-to-spreadsheet-comparator-selector, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-spreadsheet-formatter-selector text-to-spreadsheet-formatter-selector, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-spreadsheet-id text-to-spreadsheet-id, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-spreadsheet-metadata text-to-spreadsheet-metadata, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-spreadsheet-metadata-color text-to-spreadsheet-metadata-color, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-spreadsheet-metadata-property-name text-to-spreadsheet-metadata-property-name, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-spreadsheet-name text-to-spreadsheet-name, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-spreadsheet-parser-selector text-to-spreadsheet-parser-selector, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-spreadsheet-selection text-to-spreadsheet-selection, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-spreadsheet-text text-to-spreadsheet-text, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-storage-path text-to-storage-path, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-string-list text-to-string-list, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-template-value-name text-to-template-value-name, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-text text-to-text, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-text-node text-to-text-node, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-text-style text-to-text-style, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-text-style-property-name text-to-text-style-property-name, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-time-list text-to-time-list, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-tsv-string-list text-to-tsv-string-list, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-url text-to-url, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-url-fragment text-to-url-fragment, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-url-query-string text-to-url-query-string, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-validation-error text-to-validation-error, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-validator-selector text-to-validator-selector, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-value-type text-to-value-type, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-web-color-name text-to-web-color-name, https://github.com/mP1/walkingkooka-spreadsheet/Converter/text-to-zone-offset text-to-zone-offset, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-binary to-binary, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-boolean to-boolean, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-color to-color, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-color-properties to-color-properties, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-csv-string-list to-csv-string-list, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-currency to-currency, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-currency-code to-currency-code, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-currency-value to-currency-value, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-date-time-symbols to-date-time-symbols, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-decimal-number-symbols to-decimal-number-symbols, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-environment to-environment, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-expression to-expression, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-formatter-selector to-formatter-selector, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-has-host-address to-has-host-address, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-host-address to-host-address, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-json-node to-json-node, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-locale to-locale, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-locale-language-tag to-locale-language-tag, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-multi-line-text to-multi-line-text, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-number to-number, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-parser-selector to-parser-selector, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-pipe-string-list to-pipe-string-list, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-properties to-properties, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-semi-colon-string-list to-semi-colon-string-list, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-spreadsheet-id to-spreadsheet-id, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-spreadsheet-selection to-spreadsheet-selection, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-style to-style, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-styleable to-styleable, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-text to-text, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-text-node to-text-node, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-tsv-string-list to-tsv-string-list, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-validation-checkbox to-validation-checkbox, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-validation-choice to-validation-choice, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-validation-choice-list to-validation-choice-list, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-validation-error-list to-validation-error-list, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-validator-selector to-validator-selector, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-value to-value, https://github.com/mP1/walkingkooka-spreadsheet/Converter/to-value-type to-value-type, https://github.com/mP1/walkingkooka-spreadsheet/Converter/tsv tsv, https://github.com/mP1/walkingkooka-spreadsheet/Converter/url url, https://github.com/mP1/walkingkooka-spreadsheet/Converter/url-to-hyperlink url-to-hyperlink, https://github.com/mP1/walkingkooka-spreadsheet/Converter/url-to-image url-to-image, https://github.com/mP1/walkingkooka-spreadsheet/Converter/value value] (walkingkooka.convert.provider.AliasesConverterProvider)\n" +
                "      currencyExchangeRaterProvider\n" +
                "        EmptyCurrencyExchangeRaterProvider (walkingkooka.currency.provider.EmptyCurrencyExchangeRaterProvider)\n" +
                "      spreadsheetExporterProvider\n" +
                "        [https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetExporter/collection collection, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetExporter/empty empty, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetExporter/json json] (walkingkooka.spreadsheet.export.provider.AliasesSpreadsheetExporterProvider)\n" +
                "      expressionFunctionProvider\n" +
                "        [] (walkingkooka.tree.expression.function.provider.AliasesExpressionFunctionProvider)\n" +
                "      spreadsheetFormatterProvider\n" +
                "        [https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/accounting accounting, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/automatic automatic, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/badge-error badge-error, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/collection collection, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/currency currency, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/date date, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/date-time date-time, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/default-text default-text, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/expression expression, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/full-date full-date, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/full-date-time full-date-time, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/full-time full-time, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/general general, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/hyperlinking hyperlinking, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/long-date long-date, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/long-date-time long-date-time, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/long-time long-time, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/medium-date medium-date, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/medium-date-time medium-date-time, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/medium-time medium-time, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/number number, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/percent percent, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/scientific scientific, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/short-date short-date, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/short-date-time short-date-time, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/short-time short-time, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/text text, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetFormatter/time time] (walkingkooka.spreadsheet.format.provider.AliasesSpreadsheetFormatterProvider)\n" +
                "      formHandlerProvider\n" +
                "        [] (walkingkooka.validation.form.provider.AliasesFormHandlerProvider)\n" +
                "      spreadsheetImporterProvider\n" +
                "        [https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetImporter/collection collection, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetImporter/empty empty, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetImporter/json json] (walkingkooka.spreadsheet.importer.provider.AliasesSpreadsheetImporterProvider)\n" +
                "      spreadsheetParserProvider\n" +
                "        [https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/date date, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/date-time date-time, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/full-date full-date, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/full-date-time full-date-time, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/full-time full-time, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/general general, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/long-date long-date, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/long-date-time long-date-time, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/long-time long-time, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/medium-date medium-date, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/medium-date-time medium-date-time, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/medium-time medium-time, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/number number, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/short-date short-date, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/short-date-time short-date-time, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/short-time short-time, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/time time, https://github.com/mP1/walkingkooka-spreadsheet/SpreadsheetParser/whole-number whole-number] (walkingkooka.spreadsheet.parser.provider.AliasesSpreadsheetParserProvider)\n" +
                "      validatorProvider\n" +
                "        [https://github.com/mP1/walkingkooka-validation/Validator/absolute-url absolute-url, https://github.com/mP1/walkingkooka-validation/Validator/checkbox checkbox, https://github.com/mP1/walkingkooka-validation/Validator/choice-list choice-list, https://github.com/mP1/walkingkooka-validation/Validator/collection collection, https://github.com/mP1/walkingkooka-validation/Validator/email-address email-address, https://github.com/mP1/walkingkooka-validation/Validator/expression expression, https://github.com/mP1/walkingkooka-validation/Validator/non-null non-null, https://github.com/mP1/walkingkooka-validation/Validator/text-length text-length, https://github.com/mP1/walkingkooka-validation/Validator/text-mask text-mask] (walkingkooka.validation.provider.AliasesValidatorProvider)\n" +
                "  providerContext\n" +
                "    TestProviderContext (walkingkooka.spreadsheet.server.SpreadsheetServerContextBasicTest$TestProviderContext)\n" +
                "  terminalServerContext\n" +
                "    TestTerminalServerContext (walkingkooka.spreadsheet.server.SpreadsheetServerContextBasicTest$TestTerminalServerContext)\n"
        );
    }

    final static class TestSpreadsheetMetadataContext extends FakeSpreadsheetMetadataContext {
        @Override
        public String toString() {
            return this.getClass().getSimpleName();
        }
    }

    final static class TestHateosHandlerContext extends FakeHateosHandlerContext {

        @Override
        public String toString() {
            return this.getClass().getSimpleName();
        }
    }

    final static class TestProviderContext extends FakeProviderContext {

        @Override
        public String toString() {
            return this.getClass().getSimpleName();
        }
    }

    final static class TestTerminalServerContext extends FakeTerminalServerContext {

        @Override
        public String toString() {
            return this.getClass().getSimpleName();
        }
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetServerContextBasic> type() {
        return SpreadsheetServerContextBasic.class;
    }

    @Override
    public void testTypeNaming() {
        throw new UnsupportedOperationException();
    }
}
