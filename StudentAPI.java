import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class StudentAPI {
    private static final Student student = new Student(101, "Alex Morgan", "Computer Engineering");

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 8080), 0);
        server.createContext("/", StudentAPI::handleRequest);
        server.start();
        System.out.println("Open http://127.0.0.1:8080/student");
    }

    private static void handleRequest(HttpExchange request) throws IOException {
        String method = request.getRequestMethod();
        String path = request.getRequestURI().getPath();

        if (path.equals("/student")) {
            if (method.equals("GET")) {
                send(request, 200, "ID: " + student.getStudentId() + "\nName: " + student.getName()
                    + "\nDepartment: " + student.getDepartment() + "\nCourses: " + student.getCourses());
            } else {
                notAllowed(request, "GET");
            }
        } else if (path.equals("/courses")) {
            if (method.equals("GET")) {
                send(request, 200, student.getCourses().toString());
            } else if (method.equals("POST")) {
                saveCourse(request, null);
            } else {
                notAllowed(request, "GET, POST");
            }
        } else if (path.matches("/courses/[a-zA-Z0-9][a-zA-Z0-9_-]{0,23}")) {
            String code = path.substring("/courses/".length()).toUpperCase(Locale.ROOT);
            if (method.equals("DELETE")) {
                if (student.dropCourse(code)) {
                    send(request, 200, code + " dropped.");
                } else {
                    send(request, 404, "Course not found.");
                }
            } else if (method.equals("PUT")) {
                saveCourse(request, code);
            } else {
                notAllowed(request, "PUT, DELETE");
            }
        } else {
            send(request, 404, "Page not found.");
        }
    }

    // POST adds a course. PUT replaces one of the registered courses.
    private static void saveCourse(HttpExchange request, String oldCode) throws IOException {
        byte[] body = request.getRequestBody().readNBytes(65);
        String code = new String(body, StandardCharsets.UTF_8).trim().toUpperCase(Locale.ROOT);
        if (body.length > 64 || !code.matches("[A-Z0-9][A-Z0-9_-]{0,23}")) {
            send(request, 400, "Send a course code such as AII003.");
        } else if (oldCode != null && !student.getCourses().contains(oldCode)) {
            send(request, 404, "Course not found.");
        } else if (code.equals(oldCode)) {
            send(request, 200, "No change.");
        } else if (!student.registerCourse(code)) {
            send(request, 409, "Course already registered.");
        } else if (oldCode == null) {
            send(request, 201, code + " registered.");
        } else {
            student.dropCourse(oldCode);
            send(request, 200, oldCode + " replaced with " + code + ".");
        }
    }

    private static void notAllowed(HttpExchange request, String methods) throws IOException {
        request.getResponseHeaders().set("Allow", methods);
        send(request, 405, "Use " + methods + ".");
    }

    private static void send(HttpExchange request, int status, String message) throws IOException {
        byte[] data = message.getBytes(StandardCharsets.UTF_8);
        request.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
        request.sendResponseHeaders(status, data.length);
        try (var output = request.getResponseBody()) {
            output.write(data);
        }
    }
}
