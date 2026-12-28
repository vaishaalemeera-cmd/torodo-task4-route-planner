import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.concurrent.Callable;

public class Web {
    public static void start(Callable<String> report) throws Exception {
        HttpServer s = HttpServer.create(new InetSocketAddress("127.0.0.1", 8080), 0);
        s.createContext("/", ex -> {
            byte[] out;
            String type = "text/html";
            if (ex.getRequestURI().getPath().equals("/run")) {
                type = "text/plain";
                String text;
                try { text = report.call(); }
                catch (Exception e) { text = "Error: " + e; }
                out = text.getBytes(StandardCharsets.UTF_8);
            } else out = Files.readAllBytes(Path.of("index.html"));
            ex.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
            ex.sendResponseHeaders(200, out.length);
            ex.getResponseBody().write(out);
            ex.close();
        });
        s.start();
        System.out.println("Open http://localhost:8080");
    }
}