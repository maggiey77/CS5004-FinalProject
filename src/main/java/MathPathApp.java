import com.sun.net.httpserver.HttpServer;
import controller.MathPathController;
import model.StudentRepository;
import java.net.InetSocketAddress;
import java.nio.file.Path;

/** Launches the local Java web application. */
public final class MathPathApp {
    public static void main(String[] args) throws Exception {
        int port = args.length == 0 ? 8080 : Integer.parseInt(args[0]);
        StudentRepository repository = new StudentRepository(Path.of("data", "student_results.csv"));
        MathPathController controller = new MathPathController(repository);
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/", controller::handle);
        server.start();
        System.out.println("MathPath Dino Adventure: http://localhost:" + server.getAddress().getPort());
        System.out.println("Student results: " + repository.path());
        System.out.println("Stop the program in IntelliJ to close the server.");
    }
}
