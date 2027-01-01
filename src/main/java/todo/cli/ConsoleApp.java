package todo.cli;

import todo.model.*;
import todo.service.*;
import todo.repository.DataAccessException;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public final class ConsoleApp {
    private final AuthService auth;
    private final TodoService todos;
    private final BufferedReader input;
    private final PrintStream out;

    public ConsoleApp(AuthService auth, TodoService todos, InputStream input, PrintStream out) {
        this.auth = auth;
        this.todos = todos;
        this.input = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
        this.out = out;
    }

    public void run() {
        out.println("=== مدیریت کارهای روزانه ===");
        while (true) {
            printMenu();
            String command = read("گزینه:");
            if (command == null || command.trim().equals("0")) {
                out.println("برنامه پایان یافت.");
                return;
            }
            try {
                handle(command.trim());
            } catch (RuleViolation ex) {
                out.println("خطا: " + ex.getMessage());
            } catch (DataAccessException ex) {
                out.println("خطای دسترسی به داده‌ها؛ لطفاً دوباره تلاش کنید.");
            } catch (RuntimeException ex) {
                out.println("خطای غیرمنتظره رخ داد: " + ex.getMessage());
            }
        }
    }

    private void printMenu() {
        out.println();
        if (!auth.isLoggedIn()) {
            out.println("1) ثبت‌نام   2) ورود   0) پایان");
        } else {
            out.println("3) خروج   4) ایجاد فهرست   5) مشاهده فهرست‌ها   6) حذف فهرست");
            out.println("7) افزودن کار   8) مشاهده کارهای فهرست   9) ویرایش کار");
            out.println("10) تغییر وضعیت کار   11) حذف کار   12) کارهای عقب‌افتاده   0) پایان");
        }
    }

    private void handle(String command) {
        switch (command) {
            case "1" -> register();
            case "2" -> login();
            case "3" -> { auth.logout(); out.println("از حساب خارج شدید."); }
            case "4" -> { todos.createList(readRequired("نام فهرست:")); out.println("فهرست ایجاد شد."); }
            case "5" -> showLists();
            case "6" -> { todos.deleteList(readId("شناسه فهرست:")); out.println("فهرست حذف شد."); }
            case "7" -> addTask();
            case "8" -> showTasks();
            case "9" -> editTask();
            case "10" -> changeStatus();
            case "11" -> deleteTask();
            case "12" -> showOverdue();
            default -> out.println("گزینه نامعتبر است.");
        }
    }

    private void register() {
        String username = readRequired("نام کاربری:");
        String password = readRequired("رمز عبور (حداقل ۸ نویسه):");
        auth.register(username, password);
        out.println("ثبت‌نام با موفقیت انجام شد. برای استفاده از فهرست‌ها وارد حساب شوید.");
    }

    private void login() {
        auth.login(readRequired("نام کاربری:"), readRequired("رمز عبور:"));
        out.println("ورود موفق بود.");
    }

    private void showLists() {
        List<ListSummary> lists = todos.listSummaries();
        if (lists.isEmpty()) { out.println("هنوز فهرستی ایجاد نکرده‌اید."); return; }
        for (ListSummary list : lists)
            out.printf("شناسه: %d | نام: %s | کارهای باقی‌مانده: %d%n", list.id(), list.name(), list.remainingTasks());
    }

    private void addTask() {
        long listId = readId("شناسه فهرست:");
        String title = readRequired("عنوان کار:");
        Priority priority = readPriority("اولویت (1 کم، 2 متوسط، 3 زیاد):");
        LocalDate due = readDate("مهلت میلادی YYYY-MM-DD (برای بدون مهلت خالی بگذارید):", true);
        Task task = todos.addTask(listId, title, priority, due);
        out.println("کار ایجاد شد. شناسه کار: " + task.id());
    }

    private void showTasks() {
        long listId = readId("شناسه فهرست:");
        List<Task> tasks = todos.tasksInList(listId);
        if (tasks.isEmpty()) { out.println("این فهرست خالی است."); return; }
        tasks.forEach(this::printTask);
    }

    private void editTask() {
        long id = readId("شناسه کار:");
        Task current = findTaskInOwnedLists(id);
        out.println("برای حفظ هر مقدار، ورودی همان مقدار فعلی را خالی بگذارید.");
        String titleInput = read("عنوان جدید [" + current.title() + "]:");
        String title = titleInput == null || titleInput.isBlank() ? current.title() : titleInput;
        String priorityInput = read("اولویت جدید (1 کم، 2 متوسط، 3 زیاد؛ خالی=بدون تغییر):");
        Priority priority = priorityInput == null || priorityInput.isBlank() ? current.priority() : parsePriority(priorityInput);
        String dueInput = read("مهلت جدید (YYYY-MM-DD؛ خالی=بدون تغییر؛ - = حذف مهلت):");
        LocalDate due = current.dueDate();
        if (dueInput != null && !dueInput.isBlank()) {
            due = dueInput.trim().equals("-") ? null : parseDate(dueInput);
        }
        todos.editTask(id, title, priority, due);
        out.println("کار ویرایش شد.");
    }

    private Task findTaskInOwnedLists(long taskId) {
        for (ListSummary list : todos.listSummaries()) {
            for (Task task : todos.tasksInList(list.id())) if (task.id() == taskId) return task;
        }
        throw new RuleViolation("مورد یافت نشد.");
    }

    private void changeStatus() {
        long id = readId("شناسه کار:");
        String value = readRequired("وضعیت جدید (1 انجام‌شده، 0 انجام‌نشده):").trim();
        TaskStatus status = switch (value) {
            case "1" -> TaskStatus.COMPLETED;
            case "0" -> TaskStatus.PENDING;
            default -> throw new RuleViolation("وضعیت نامعتبر است.");
        };
        todos.changeStatus(id, status);
        out.println("وضعیت کار تغییر کرد.");
    }

    private void deleteTask() {
        long id = readId("شناسه کار:");
        String answer = readRequired("حذف این کار تأیید می‌شود؟ (y/n):").trim();
        if (!answer.equalsIgnoreCase("y") && !answer.equalsIgnoreCase("n"))
            throw new RuleViolation("پاسخ تأیید نامعتبر است.");
        boolean deleted = todos.deleteTask(id, answer.equalsIgnoreCase("y"));
        out.println(deleted ? "کار حذف شد." : "حذف لغو شد؛ کار در فهرست باقی ماند.");
    }

    private void showOverdue() {
        List<OverdueTask> overdue = todos.overdueTasks();
        if (overdue.isEmpty()) { out.println("کار عقب‌افتاده‌ای ندارید."); return; }
        for (OverdueTask item : overdue) {
            Task task = item.task();
            out.printf("شناسه: %d | فهرست: %s | عنوان: %s | مهلت: %s | اولویت: %s%n",
                    task.id(), item.listName(), task.title(), task.dueDate(), task.priority().persianLabel());
        }
    }

    private void printTask(Task task) {
        out.printf("شناسه: %d | عنوان: %s | اولویت: %s | مهلت: %s | وضعیت: %s%n",
                task.id(), task.title(), task.priority().persianLabel(),
                task.dueDate() == null ? "بدون مهلت" : task.dueDate(), task.status().persianLabel());
    }

    private Priority readPriority(String prompt) { return parsePriority(readRequired(prompt)); }
    private Priority parsePriority(String raw) {
        return switch (raw.trim()) {
            case "1" -> Priority.LOW;
            case "2" -> Priority.MEDIUM;
            case "3" -> Priority.HIGH;
            default -> throw new RuleViolation("اولویت نامعتبر است.");
        };
    }

    private LocalDate readDate(String prompt, boolean allowEmpty) {
        String raw = read(prompt);
        if (raw == null || raw.isBlank()) {
            if (allowEmpty) return null;
            throw new RuleViolation("تاریخ الزامی است.");
        }
        return parseDate(raw);
    }
    private LocalDate parseDate(String raw) {
        try { return LocalDate.parse(raw.trim()); }
        catch (DateTimeParseException ex) { throw new RuleViolation("تاریخ معتبر نیست؛ قالب YYYY-MM-DD را وارد کنید."); }
    }

    private long readId(String prompt) {
        String raw = readRequired(prompt).trim();
        try {
            long id = Long.parseLong(raw);
            if (id <= 0) throw new NumberFormatException();
            return id;
        } catch (NumberFormatException ex) { throw new RuleViolation("شناسه باید عدد صحیح مثبت باشد."); }
    }

    private String readRequired(String prompt) {
        String value = read(prompt);
        if (value == null || value.trim().isEmpty()) throw new RuleViolation("این ورودی الزامی است.");
        return value;
    }

    private String read(String prompt) {
        out.println(prompt);
        try { return input.readLine(); }
        catch (IOException ex) { throw new UncheckedIOException(ex); }
    }
}
