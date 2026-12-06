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

import walkingkooka.collect.iterator.Iterators;
import walkingkooka.collect.set.ImmutableSortedSetDefaults;
import walkingkooka.collect.set.SortedSets;
import walkingkooka.locale.LocaleLanguageTag;
import walkingkooka.net.http.server.hateos.HateosResourceSet;
import walkingkooka.text.printer.IndentingPrinter;
import walkingkooka.text.printer.TreePrintable;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallable;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;

import java.util.AbstractSet;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;

/**
 * An immutable {@link Set} containing unique {@link DecimalNumberSymbolsHateosResource resources}.
 */
public final class DecimalNumberSymbolsHateosResourceSet extends AbstractSet<DecimalNumberSymbolsHateosResource>
    implements HateosResourceSet<DecimalNumberSymbolsHateosResource, LocaleLanguageTag>,
    ImmutableSortedSetDefaults<DecimalNumberSymbolsHateosResourceSet, DecimalNumberSymbolsHateosResource>,
    JsonNodeMarshallable<JsonNodeMarshallContext>,
    TreePrintable {

    /**
     * An empty {@link DecimalNumberSymbolsHateosResourceSet}.
     */
    public static final DecimalNumberSymbolsHateosResourceSet EMPTY = new DecimalNumberSymbolsHateosResourceSet(SortedSets.empty());

    // @VisibleForTesting
    static DecimalNumberSymbolsHateosResourceSet withCopy(final SortedSet<DecimalNumberSymbolsHateosResource> resources) {
        return resources.isEmpty() ?
            EMPTY :
            new DecimalNumberSymbolsHateosResourceSet(resources);
    }

    private DecimalNumberSymbolsHateosResourceSet(final SortedSet<DecimalNumberSymbolsHateosResource> resources) {
        super();
        this.resources = resources;
    }

    // ImmutableSortedSet...............................................................................................

    @Override
    public Iterator<DecimalNumberSymbolsHateosResource> iterator() {
        return Iterators.readOnly(
            this.resources.iterator()
        );
    }

    @Override
    public int size() {
        return this.resources.size();
    }

    @Override
    public Comparator<DecimalNumberSymbolsHateosResource> comparator() {
        return null;
    }

    @Override
    public DecimalNumberSymbolsHateosResourceSet subSet(final DecimalNumberSymbolsHateosResource from,
                                                        final DecimalNumberSymbolsHateosResource to) {
        return withCopy(
            this.resources.subSet(
                from,
                to
            )
        );
    }

    @Override
    public DecimalNumberSymbolsHateosResourceSet headSet(final DecimalNumberSymbolsHateosResource resource) {
        return withCopy(
            this.resources.headSet(resource)
        );
    }

    @Override
    public DecimalNumberSymbolsHateosResourceSet tailSet(final DecimalNumberSymbolsHateosResource resource) {
        return withCopy(
            this.resources.tailSet(resource)
        );
    }

    @Override
    public DecimalNumberSymbolsHateosResource first() {
        return this.resources.first();
    }

    @Override
    public DecimalNumberSymbolsHateosResource last() {
        return this.resources.last();
    }

    @Override
    public SortedSet<DecimalNumberSymbolsHateosResource> toSet() {
        return new TreeSet<>(this.resources);
    }

    @Override
    public DecimalNumberSymbolsHateosResourceSet setElements(final Collection<DecimalNumberSymbolsHateosResource> resources) {
        final DecimalNumberSymbolsHateosResourceSet decimalNumberSymbolsHateosResourceSet;

        if (resources instanceof DecimalNumberSymbolsHateosResourceSet) {
            decimalNumberSymbolsHateosResourceSet = (DecimalNumberSymbolsHateosResourceSet) resources;
        } else {
            final TreeSet<DecimalNumberSymbolsHateosResource> copy = new TreeSet<>(
                Objects.requireNonNull(resources, "resources")
            );
            decimalNumberSymbolsHateosResourceSet = this.resources.equals(copy) ?
                this :
                withCopy(copy);
        }

        return decimalNumberSymbolsHateosResourceSet;
    }

    private final SortedSet<DecimalNumberSymbolsHateosResource> resources;

    @Override
    public void elementCheck(final DecimalNumberSymbolsHateosResource resource) {
        Objects.requireNonNull(resource, "resource");
    }

    // TreePrintable....................................................................................................

    @Override
    public void printTree(final IndentingPrinter printer) {
        printer.println(this.getClass().getSimpleName());

        printer.indent();
        {
            for (final DecimalNumberSymbolsHateosResource resource : this) {
                resource.printTree(printer);
            }
        }
        printer.outdent();
    }

    // Json.............................................................................................................

    @Override
    public JsonNode marshall(final JsonNodeMarshallContext context) {
        Objects.requireNonNull(context, "context");

        return context.marshallCollection(this);
    }

    static DecimalNumberSymbolsHateosResourceSet unmarshall(final JsonNode node,
                                                            final JsonNodeUnmarshallContext context) {
        return EMPTY.setElements(
            context.unmarshallSet(
                node,
                DecimalNumberSymbolsHateosResource.class
            )
        );
    }

    static {
        JsonNodeContext.register(
            JsonNodeContext.computeTypeName(DecimalNumberSymbolsHateosResourceSet.class),
            DecimalNumberSymbolsHateosResourceSet::unmarshall,
            DecimalNumberSymbolsHateosResourceSet::marshall,
            DecimalNumberSymbolsHateosResourceSet.class
        );
    }
}
