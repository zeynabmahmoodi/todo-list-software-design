package todo;

import todo.cli.ConsoleApp;
import todo.service.*;
import todo.store.InMemoryDatabase;
import java.time.Clock;

public final class Main {
    private Main() { }
    public static void main(String[] args) {
        InMemoryDatabase database = new InMemoryDatabase();
        PasswordHasher hasher = new PasswordHasher();
        AuthService auth = new AuthService(database, hasher);
        TodoService todos = new TodoService(database, auth, Clock.systemDefaultZone());
        new ConsoleApp(auth, todos, System.in, System.out).run();
    }
}
