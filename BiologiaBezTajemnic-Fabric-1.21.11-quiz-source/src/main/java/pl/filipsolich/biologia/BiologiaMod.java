package pl.filipsolich.biologia;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public class BiologiaMod implements ModInitializer {
    private static final Map<UUID, Integer> CURRENT_QUESTION = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> SCORE = new ConcurrentHashMap<>();

    private record Question(String text, String[] answers, int correct, String explanation) {}

    private static final Question[] QUIZ = {
        new Question("Jakie ciało mają płazińce?",
            new String[]{"Spłaszczone", "Kuliste", "Segmentowane", "Muszlowate"}, 0,
            "Płazińce mają ciało spłaszczone grzbietobrzusznie."),
        new Question("Który organizm jest płazińcem?",
            new String[]{"Wypławek", "Dżdżownica", "Glista", "Ślimak"}, 0,
            "Wypławek należy do płazińców."),
        new Question("Jak najtrafniej opisać ciało nicieni?",
            new String[]{"Wydłużone i obłe", "Spłaszczone i członowane", "Miękkie i z muszlą", "Podzielone na odnóża"}, 0,
            "Nicienie mają wydłużone, obłe, nieczłonowane ciało."),
        new Question("Która cecha może pomagać pasożytowi utrzymać się w ciele żywiciela?",
            new String[]{"Narządy czepne", "Skrzydła do lotu", "Liście", "Korzenie"}, 0,
            "U niektórych pasożytów narządy czepne pomagają przytwierdzać się do żywiciela."),
        new Question("Które działanie pomaga ograniczać ryzyko zakażenia pasożytami?",
            new String[]{"Mycie rąk i warzyw", "Jedzenie niemytych owoców", "Picie nieznanej wody", "Dzielenie się brudnymi sztućcami"}, 0,
            "Higiena rąk i żywności oraz picie bezpiecznej wody zmniejszają ryzyko zakażeń.")
    };

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(literal("biologia")
                .then(literal("quiz").executes(ctx -> startQuiz(ctx.getSource())))
                .then(literal("odpowiedz")
                    .then(argument("litera", StringArgumentType.word())
                        .executes(ctx -> answer(ctx.getSource(),
                            StringArgumentType.getString(ctx, "litera")))))
                .then(literal("wynik").executes(ctx -> showScore(ctx.getSource())))
                .then(literal("temat")
                    .then(argument("nazwa", StringArgumentType.word())
                        .executes(ctx -> showTopic(ctx.getSource(),
                            StringArgumentType.getString(ctx, "nazwa")))))
            );
        });
    }

    private static int startQuiz(ServerCommandSource source) {
        ServerPlayerEntity player = source.getPlayer();
        UUID id = player.getUuid();
        CURRENT_QUESTION.put(id, 0);
        SCORE.put(id, 0);
        source.sendFeedback(() -> Text.literal("§a=== QUIZ: BIOLOGIA BEZ TAJEMNIC ==="), false);
        sendQuestion(source, 0);
        return 1;
    }

    private static void sendQuestion(ServerCommandSource source, int index) {
        Question q = QUIZ[index];
        source.sendFeedback(() -> Text.literal("§ePytanie " + (index + 1) + "/" + QUIZ.length + ": §f" + q.text()), false);
        for (int i = 0; i < q.answers().length; i++) {
            String letter = String.valueOf((char)('A' + i));
            String answer = q.answers()[i];
            source.sendFeedback(() -> Text.literal("§b" + letter + ") §f" + answer), false);
        }
        source.sendFeedback(() -> Text.literal("§7Wpisz: /biologia odpowiedz a   (lub b, c, d)"), false);
    }

    private static int answer(ServerCommandSource source, String raw) {
        ServerPlayerEntity player = source.getPlayer();
        UUID id = player.getUuid();
        Integer index = CURRENT_QUESTION.get(id);
        if (index == null) {
            source.sendError(Text.literal("Najpierw uruchom quiz: /biologia quiz"));
            return 0;
        }
        String choice = raw.toLowerCase();
        if (!choice.matches("[a-d]")) {
            source.sendError(Text.literal("Wybierz jedną literę: a, b, c albo d."));
            return 0;
        }
        Question q = QUIZ[index];
        int selected = choice.charAt(0) - 'a';
        boolean correct = selected == q.correct();
        if (correct) {
            SCORE.merge(id, 1, Integer::sum);
            source.sendFeedback(() -> Text.literal("§aDobrze! §f" + q.explanation()), false);
        } else {
            source.sendFeedback(() -> Text.literal("§cTym razem nie. §fPoprawna odpowiedź: "
                + (char)('A' + q.correct()) + ". " + q.explanation()), false);
        }
        int next = index + 1;
        if (next >= QUIZ.length) {
            int points = SCORE.getOrDefault(id, 0);
            CURRENT_QUESTION.remove(id);
            source.sendFeedback(() -> Text.literal("§6=== KONIEC QUIZU ==="), false);
            source.sendFeedback(() -> Text.literal("§eTwój wynik: §f" + points + "/" + QUIZ.length), false);
            source.sendFeedback(() -> Text.literal("§7Możesz zagrać ponownie: /biologia quiz"), false);
        } else {
            CURRENT_QUESTION.put(id, next);
            sendQuestion(source, next);
        }
        return 1;
    }

    private static int showScore(ServerCommandSource source) {
        ServerPlayerEntity player = source.getPlayer();
        int points = SCORE.getOrDefault(player.getUuid(), 0);
        source.sendFeedback(() -> Text.literal("§eWynik z ostatniego quizu: §f" + points + "/" + QUIZ.length), false);
        return 1;
    }

    private static int showTopic(ServerCommandSource source, String topic) {
        String key = topic.toLowerCase();
        String text = switch (key) {
            case "plazience" -> "Płazińce to bezkręgowce o spłaszczonym ciele. Należą do nich m.in. wypławki i tasiemce.";
            case "nicienie" -> "Nicienie mają wydłużone, obłe, nieczłonowane ciało. Żyją w wodzie, glebie lub jako pasożyty.";
            case "pasozyty" -> "Pasożyt korzysta z organizmu żywiciela. U niektórych pasożytów występują przystosowania, np. narządy czepne.";
            case "choroby" -> "Przykłady chorób wywoływanych przez pasożyty to glistnica, owsica i tasiemczyca. Profilaktyka obejmuje higienę.";
            default -> null;
        };
        if (text == null) {
            source.sendError(Text.literal("Tematy: plazience, nicienie, pasozyty, choroby."));
            return 0;
        }
        source.sendFeedback(() -> Text.literal("§a[Biologia] §f" + text), false);
        return 1;
    }
}
