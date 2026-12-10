package de.theelri12.asmp.commands.argument_types;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import de.theelri12.asmp.fractions.Fraction;
import io.papermc.paper.command.brigadier.argument.CustomArgumentType;
import org.jspecify.annotations.NonNull;

import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public class ASMPArgumentTypes {

    public static ArgumentType<Fraction> fraction() {
        return new EnumArgument<>(Fraction.class);
    }

    private record EnumArgument<E extends Enum<E>>(Class<E> type) implements CustomArgumentType.Converted<E, String> {

        @Override
        public @NonNull E convert(String input) throws CommandSyntaxException {
            for (E value : type.getEnumConstants()) {
                if (value.name().equalsIgnoreCase(input)) return value;
            }
            throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownArgument().create();
        }

        @Override
        public @NonNull ArgumentType<String> getNativeType() {
            return StringArgumentType.word();
        }

        @Override
        public <S> @NonNull CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
            for (E value : type.getEnumConstants()) {
                String name = value.name().toLowerCase(Locale.ROOT);
                if (name.startsWith(builder.getRemainingLowerCase())) builder.suggest(name);
            }
            return builder.buildFuture();
        }
    }

}
