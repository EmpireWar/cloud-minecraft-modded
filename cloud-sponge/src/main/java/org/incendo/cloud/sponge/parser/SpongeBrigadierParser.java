//
// MIT License
//
// Copyright (c) 2024 Incendo
//
// Permission is hereby granted, free of charge, to any person obtaining a copy
// of this software and associated documentation files (the "Software"), to deal
// in the Software without restriction, including without limitation the rights
// to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
// copies of the Software, and to permit persons to whom the Software is
// furnished to do so, subject to the following conditions:
//
// The above copyright notice and this permission notice shall be included in all
// copies or substantial portions of the Software.
//
// THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
// IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
// FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
// AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
// LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
// OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
// SOFTWARE.
//
package org.incendo.cloud.sponge.parser;

import com.mojang.brigadier.arguments.ArgumentType;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.CommandBox;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.ParseContext;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.incendo.cloud.brigadier.parser.WrappedBrigadierParser;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;
import org.incendo.cloud.parser.ArgumentParseResult;
import org.incendo.cloud.sponge.SpongeCommandContextKeys;

/**
 * {@link WrappedBrigadierParser} for Vanilla argument types. Not API.
 *
 * <p>Vanilla argument types resolve registries, feature flags, and selector permissions from a {@link ParseContext}, which is
 * only bound while Vanilla's own dispatcher is parsing. Cloud parses outside of that dispatcher, so the context must be bound
 * here instead.</p>
 *
 * @param <C> command sender type
 * @param <T> value type
 */
final class SpongeBrigadierParser<C, T> extends WrappedBrigadierParser<C, T> {

    SpongeBrigadierParser(final @NonNull ArgumentType<T> argumentType) {
        super(argumentType);
    }

    @Override
    public @NonNull CompletableFuture<@NonNull ArgumentParseResult<T>> parseFuture(
        final @NonNull CommandContext<@NonNull C> commandContext,
        final @NonNull CommandInput commandInput
    ) {
        final ParseContext parseContext = ParseContext.of(
            (CommandSourceStack) commandContext.get(SpongeCommandContextKeys.COMMAND_CAUSE)
        );
        // parse is synchronous, so the context does not need to outlive this call
        return CompletableFuture.completedFuture(
            ParseContextBinder.parse(parseContext, () -> this.parse(commandContext, commandInput))
        );
    }

    /**
     * Exposes {@link CommandBox}'s protected context binding.
     */
    private static final class ParseContextBinder extends CommandBox<ParseContext> {

        private ParseContextBinder() {
            super(null);
        }

        static <R> R parse(final ParseContext parseContext, final ScopedValue.CallableOp<R, RuntimeException> action) {
            return runWithParseContext(action, parseContext);
        }

    }

}
