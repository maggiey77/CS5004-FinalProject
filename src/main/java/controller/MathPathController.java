package controller;

import com.sun.net.httpserver.HttpExchange;
import model.*;
import view.WebView;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;
import static view.WebView.quote;

/** Connects browser actions to the Java model and repository. */
public final class MathPathController {
    private final StudentRepository repository;
    private final ProgressRepository progress;
    private final WebView view = new WebView();
    private final Map<String, Session> sessions = new HashMap<>();
    private static final class Session {
        final String name;
        Quiz quiz;
        String save = "Not yet saved";
        Session(String name, Quiz quiz) { this.name = name; this.quiz = quiz; }
    }

    //OOD: Constructor Injection - receives the repository as a dependency.
    public MathPathController(StudentRepository repository) {
        this.repository = repository;
        this.progress = new ProgressRepository(repository.path().resolveSibling("progress"));
    }

    public synchronized void handle(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            if (!path.startsWith("/api/")) { view.staticFile(exchange); return; }
            Map<String, String> data = parse(exchange.getRequestURI().getRawQuery());
            if (path.equals("/api/history") && exchange.getRequestMethod().equals("GET")) {
                var results = repository.load(data.get("name"));
                Quiz draft = progress.load(data.get("name"));
                String list = results.stream().map(this::resultJson).collect(Collectors.joining(","));
                view.json(exchange, 200, "{\"history\":[" + list + "],\"path\":" + quote(repository.path().toString())
                        + ",\"resumeQuestion\":" + (draft == null ? "null" : draft.number()) + "}");
                return;
            }
            if (!exchange.getRequestMethod().equals("POST")) { view.json(exchange, 405, "{\"error\":\"Method not allowed\"}"); return; }
            byte[] body = exchange.getRequestBody().readNBytes(4097);
            if (body.length > 4096) throw new IllegalArgumentException("Request is too large.");
            data = parse(new String(body, StandardCharsets.UTF_8));
            if (path.equals("/api/start")) {
                Student student = new Student(data.get("name"));
                String name = student.name();
                Quiz quiz = progress.load(name);
                if (quiz == null) {
                    Level level = Level.fromNumber(Integer.parseInt(data.getOrDefault("level", "1")));
                    String op = data.getOrDefault("topic", "Mixed");
                    Operation topic = op.equals("Mixed") ? null : Operation.valueOf(op);
                    if (topic != null && topic.ordinal() >= Math.min(4, level.number() + 1)) throw new IllegalArgumentException("This topic is not available at this level.");
                    quiz = new Quiz(student.name(), level, topic, new Random());
                    progress.save(name, quiz);
                }
                String id = UUID.randomUUID().toString();
                Session session = new Session(name, quiz);
                if (quiz.finished()) finish(session);
                sessions.values().removeIf(previous ->
                        previous.name.toLowerCase(Locale.ROOT).equals(name.toLowerCase(Locale.ROOT)));
                sessions.put(id, session);
                view.json(exchange, 200, state(id, session));
                return;
            }
            String id = data.get("session");
            Session session = sessions.get(id);
            if (session == null) throw new IllegalArgumentException("Start a new expedition first.");
            Quiz quiz;
            switch (path) {
                case "/api/answer" -> {
                    quiz = loadActive(session);
                    quiz.submit(Integer.parseInt(data.getOrDefault("answer", "")));
                }
                case "/api/next" -> {
                    quiz = loadActive(session);
                    quiz.advance();
                }
                case "/api/leave" -> { sessions.remove(id); view.json(exchange, 200, "{\"ok\":true}"); return; }
                default -> { view.json(exchange, 404, "{\"error\":\"Not found\"}"); return; }
            }
            progress.save(session.name, quiz);
            session.quiz = quiz;
            if (quiz.finished()) finish(session);
            view.json(exchange, 200, state(id, session));
        } catch (IllegalArgumentException | IllegalStateException e) {
            view.json(exchange, 400, "{\"error\":" + quote(e instanceof NumberFormatException ? "Enter a whole number." : e.getMessage()) + "}");
        } catch (IOException e) {
            view.json(exchange, 500, "{\"error\":\"Unable to access the local data or resource.\"}");
        } finally { exchange.close(); }
    }
    private Quiz loadActive(Session session) throws IOException {
        Quiz quiz = progress.load(session.name);
        if (quiz == null || quiz.finished()) throw new IllegalStateException("This expedition is already complete.");
        return quiz;
    }

    private void finish(Session session) {
        try {
            repository.save(session.quiz.result());
            progress.clear(session.name);
            session.save = "Saved successfully";
        } catch (IOException e) {
            session.save = "Could not archive results. Reopen this expedition to retry.";
        }
    }
    private static Map<String, String> parse(String query) {
        Map<String, String> map = new HashMap<>();
        if (query != null && !query.isBlank()) for (String pair : query.split("&")) {
            String[] p = pair.split("=", 2);
            if (p.length == 2) map.put(URLDecoder.decode(p[0], StandardCharsets.UTF_8), URLDecoder.decode(p[1], StandardCharsets.UTF_8));
        }
        return map;
    }
    private String state(String id, Session session) {
        Quiz q = session.quiz;
        String feedback = q.feedback() == null ? "" : q.feedback().name();
        String message = switch (feedback) {
            case "HINT" -> q.question().hint();
            case "SOLUTION" -> q.question().explanation();
            case "CORRECT" -> "Excellent work!";
            case "RETRY_CORRECT" -> "You found it on your second try!";
            default -> "";
        };
        return "{\"session\":" + quote(id) + ",\"number\":" + q.number() + ",\"completed\":" + q.completed() + ",\"total\":" + Quiz.LENGTH +
                ",\"level\":" + q.questionLevel().number() + ",\"nextLevel\":" + q.nextLevel().number() + ",\"prompt\":" + quote(q.question().prompt()) +
                ",\"firstCorrect\":" + q.firstCorrect() + ",\"rescued\":" + q.rescued() + ",\"streak\":" + q.consecutiveWrong() +
                ",\"attempts\":" + q.attempts() + ",\"resolved\":" + q.resolved() + ",\"finished\":" + q.finished() + ",\"downgraded\":" + q.downgraded() +
                ",\"feedback\":" + quote(feedback) + ",\"message\":" + quote(message) + ",\"answer\":" + (q.resolved() ? q.question().answer() : "null") +
                ",\"save\":" + quote(session.save) + ",\"path\":" + quote(repository.path().toString()) + ",\"result\":" + (q.finished() ? resultJson(q.result()) : "null") + "}";
    }
    private String resultJson(QuizResult r) {
        return "{\"date\":" + quote(r.date().toString()) + ",\"topic\":" + quote(r.topic()) + ",\"startLevel\":" + r.startingLevel() +
                ",\"endLevel\":" + r.endingLevel() + ",\"firstCorrect\":" + r.firstCorrect() + ",\"rescued\":" + r.rescued() +
                ",\"total\":" + r.total() + ",\"accuracy\":" + r.accuracy() + "}";
    }
}
