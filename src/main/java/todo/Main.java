package todo;

import todo.cli.ConsoleApp;
import todo.security.Pbkdf2PasswordHasher;
import todo.service.AuthService;
import todo.service.TodoService;
import todo.store.InMemoryRepositories;
import java.time.Clock;

public final class Main {
    private Main() { }

    public static void main(String[] args) {
        // Composition root: concrete infrastructure is assembled here only.
        InMemoryRepositories repositories = InMemoryRepositories.create();

        AuthService auth = new AuthService(
                repositories.users(),
                new Pbkdf2PasswordHasher());

        TodoService todos = new TodoService(
                repositories.lists(),
                repositories.tasks(),
                auth,
                Clock.systemDefaultZone());

        new ConsoleApp(auth, todos, System.in, System.out).run();
    }
}
