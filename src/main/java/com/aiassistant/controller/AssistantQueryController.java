package com.aiassistant.controller;

import com.aiassistant.entity.Note;
import com.aiassistant.entity.Task;
import com.aiassistant.service.AiService;
import com.aiassistant.service.NoteService;
import com.aiassistant.service.TaskService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/assistant")
@CrossOrigin(origins = "*")
public class AssistantQueryController {

    private final NoteService noteService;
    private final TaskService taskService;
    private final AiService aiService;
    private final ObjectMapper objectMapper;

    public AssistantQueryController(NoteService noteService, TaskService taskService,
                                    AiService aiService, ObjectMapper objectMapper) {
        this.noteService = noteService;
        this.taskService = taskService;
        this.aiService = aiService;
        this.objectMapper = objectMapper;
    }

    public record AssistantRequest(String message) {}
    public record AssistantResponse(String response, Object data) {}

    @PostMapping("/query")
    public ResponseEntity<AssistantResponse> query(@RequestBody AssistantRequest request) {
        String message = request.message().trim(); // Keep original case for AI
        String messageLower = message.toLowerCase();

        // === PRIORITY 1: STRUCTURED COMMANDS (fast, reliable) ===
        if (messageLower.contains("task") || messageLower.contains("tasks")) {
            return handleTaskCommands(messageLower);
        }
        if (messageLower.contains("note") || messageLower.contains("notes")) {
            return handleNoteCommands(messageLower);
        }

        // === PRIORITY 2: AI FALLBACK (intelligent) ===
        String context = buildContext();
        String aiResponse = aiService.chat(message, context);

        return ResponseEntity.ok(new AssistantResponse(aiResponse, null));
    }

    // === TASK COMMAND ROUTER ===
    private ResponseEntity<AssistantResponse> handleTaskCommands(String message) {
        if (message.contains("add") || message.contains("create")) {
            return handleCreateTask(message);
        } else if (message.contains("overdue")) {
            return handleOverdueTasks();
        } else if (message.matches(".*task\\s+(\\d+).*")) {
            return handleGetTask(message);
        } else {
            return handleListTasks(message);
        }
    }

    // === NOTE COMMAND ROUTER ===
    private ResponseEntity<AssistantResponse> handleNoteCommands(String message) {
        if (message.contains("add") || message.contains("create")) {
            return handleCreateNote(message);
        } else if (message.contains("show") || message.contains("list") || message.contains("find")) {
            return handleFindNotes(message);
        } else if (message.matches(".*note\\s+(\\d+).*")) {
            return handleGetNote(message);
        } else {
            return ResponseEntity.ok(new AssistantResponse(
                    "Try: 'add note: something', 'show notes about X', or 'note 1'", null));
        }
    }

    private String buildContext() {
        // Get latest 5 notes (most recent first)
        List<Note> recentNotes = noteService.getAllNotes().stream()
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .limit(5)
                .toList();

        // Get all open tasks
        List<Task> openTasks = taskService.getOpenTasks();

        StringBuilder sb = new StringBuilder();

        sb.append("Recent NOTES (up to 5):\n");
        if (recentNotes.isEmpty()) {
            sb.append("- No notes yet.\n");
        } else {
            for (Note n : recentNotes) {
                sb.append("- [")
                        .append(n.getId())
                        .append("] ")
                        .append(n.getTitle());
                sb.append("\n");
            }
        }

        sb.append("\nOpen TASKS:\n");
        if (openTasks.isEmpty()) {
            sb.append("- No open tasks.\n");
        } else {
            for (Task t : openTasks) {
                sb.append("- [")
                        .append(t.getId())
                        .append("] ")
                        .append(t.getTitle());
                if (t.getDueDate() != null) {
                    sb.append(" (due ").append(t.getDueDate()).append(")");
                }
                sb.append("\n");
            }
        }

        return sb.toString();
    }

    // === TASK HANDLERS ===
    private ResponseEntity<AssistantResponse> handleCreateTask(String message) {
        try {
            String[] parts = message.split(":(?i)\\s*", 2);
            if (parts.length < 2) {
                return ResponseEntity.ok(new AssistantResponse(
                        "Please use: 'add task: buy milk tomorrow'", null));
            }

            String content = parts[1].trim();
            LocalDate dueDate = parseDate(content);
            String title = content.split("\\s+")[0];
            String description = content;

            Task task = taskService.createTask(title, description, dueDate);
            String dueStr = dueDate != null ? " (due " + dueDate + ")" : "";

            return ResponseEntity.ok(new AssistantResponse(
                    "✅ Created task: " + title + dueStr,
                    Map.of("taskId", task.getId(), "title", task.getTitle())
            ));
        } catch (Exception e) {
            return ResponseEntity.ok(new AssistantResponse(
                    "❌ Failed to create task: " + e.getMessage(), null));
        }
    }

    private ResponseEntity<AssistantResponse> handleOverdueTasks() {
        List<Task> overdue = taskService.getOverdueTasks();
        if (overdue.isEmpty()) {
            return ResponseEntity.ok(new AssistantResponse("🎉 No overdue tasks!", null));
        }
        return ResponseEntity.ok(new AssistantResponse(
                "⏰ " + overdue.size() + " overdue task(s):",
                overdue.stream().map(t -> Map.of(
                        "id", t.getId(),
                        "title", t.getTitle(),
                        "due", t.getDueDate()
                )).toList()
        ));
    }

    private ResponseEntity<AssistantResponse> handleListTasks(String message) {
        List<Task> tasks = taskService.getOpenTasks();
        if (tasks.isEmpty()) {
            return ResponseEntity.ok(new AssistantResponse("📭 No open tasks!", null));
        }
        return ResponseEntity.ok(new AssistantResponse(
                "📋 " + tasks.size() + " open task(s):",
                tasks.stream().map(t -> Map.of(
                        "id", t.getId(),
                        "title", t.getTitle(),
                        "due", t.getDueDate()
                )).toList()
        ));
    }

    private ResponseEntity<AssistantResponse> handleGetTask(String message) {
        try {
            String idStr = message.replaceAll(".*task\\s+(\\d+).*", "$1");
            Long id = Long.parseLong(idStr);
            return taskService.getTaskById(id)
                    .map(task -> ResponseEntity.ok(new AssistantResponse(
                            "Task #" + id + ":",
                            Map.of("title", task.getTitle(), "description", task.getDescription())
                    )))
                    .orElse(ResponseEntity.ok(new AssistantResponse("Task not found.", null)));
        } catch (Exception e) {
            return ResponseEntity.ok(new AssistantResponse("❌ Invalid task ID.", null));
        }
    }

    // === NOTE HANDLERS ===
    private ResponseEntity<AssistantResponse> handleCreateNote(String message) {
        try {
            String[] parts = message.split(":(?i)\\s*", 2);
            if (parts.length < 2) {
                return ResponseEntity.ok(new AssistantResponse(
                        "Please use: 'add note: your note here'", null));
            }

            String content = parts[1].trim();
            String title = content.length() > 50 ? content.substring(0, 50) + "..." : content;

            Note note = noteService.createNote(title, content);
            return ResponseEntity.ok(new AssistantResponse(
                    "✅ Created note: " + title,
                    Map.of("noteId", note.getId(), "title", note.getTitle())
            ));
        } catch (Exception e) {
            return ResponseEntity.ok(new AssistantResponse(
                    "❌ Failed to create note: " + e.getMessage(), null));
        }
    }

    private ResponseEntity<AssistantResponse> handleFindNotes(String message) {
        try {
            String searchTerm = extractSearchTerm(message);
            List<Note> notes = noteService.getAllNotes();

            List<Note> matchingNotes = notes.stream()
                    .filter(n -> n.getTitle().toLowerCase().contains(searchTerm) ||
                            n.getContent().toLowerCase().contains(searchTerm))
                    .limit(5)
                    .toList();

            if (matchingNotes.isEmpty()) {
                return ResponseEntity.ok(new AssistantResponse(
                        "No notes found for '" + searchTerm + "'.", null));
            }

            return ResponseEntity.ok(new AssistantResponse(
                    "📝 Found " + matchingNotes.size() + " note(s):",
                    matchingNotes.stream().map(n -> Map.of(
                            "id", n.getId(),
                            "title", n.getTitle(),
                            "created", n.getCreatedAt()
                    )).toList()
            ));
        } catch (Exception e) {
            return ResponseEntity.ok(new AssistantResponse(
                    "❌ Search failed: " + e.getMessage(), null));
        }
    }

    private ResponseEntity<AssistantResponse> handleGetNote(String message) {
        try {
            String idStr = message.replaceAll(".*note\\s+(\\d+).*", "$1");
            Long id = Long.parseLong(idStr);

            return noteService.getNoteById(id)
                    .map(note -> ResponseEntity.ok(new AssistantResponse(
                            "Here's note #" + id + ":",
                            Map.of("title", note.getTitle(), "content", note.getContent())
                    )))
                    .orElse(ResponseEntity.ok(new AssistantResponse(
                            "Note #" + id + " not found.", null)));
        } catch (Exception e) {
            return ResponseEntity.ok(new AssistantResponse(
                    "❌ Invalid note ID: " + e.getMessage(), null));
        }
    }

    private String extractSearchTerm(String message) {
        String[] parts = message.split("\\s+(show|list|find)\\s+", 2);
        return parts.length > 1 ? parts[1].trim() : "notes";
    }

    private LocalDate parseDate(String text) {
        try {
            if (text.contains("tomorrow")) return LocalDate.now().plusDays(1);
            if (text.contains("today")) return LocalDate.now();

            DateTimeFormatter[] formats = {
                    DateTimeFormatter.ofPattern("yyyy-MM-dd"),
                    DateTimeFormatter.ofPattern("MM/dd/yyyy"),
                    DateTimeFormatter.ofPattern("dd/MM/yyyy")
            };

            for (DateTimeFormatter fmt : formats) {
                try {
                    return LocalDate.parse(text, fmt);
                } catch (DateTimeParseException e) {
                    // Try next format
                }
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    @GetMapping("/debug/context")
    public ResponseEntity<Map<String, Object>> debugContext() {
        String context = buildContext();
        return ResponseEntity.ok(
                Map.of(
                        "context", context,
                        "noteCount", noteService.getAllNotes().size(),
                        "openTaskCount", taskService.getOpenTasks().size(),
                        "overdueTaskCount", taskService.getOverdueTasks().size()
                )
        );
    }
}