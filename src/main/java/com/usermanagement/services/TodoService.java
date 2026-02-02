package com.usermanagement.services;

import com.usermanagement.dtos.requests.TodoRequest;
import com.usermanagement.models.Todo;
import com.usermanagement.models.User;
import com.usermanagement.respositories.TodoRepository;
import com.usermanagement.respositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TodoService {

    private final TodoRepository todoRepository;
    private final UserRepository userRepository;

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng hiện tại"));
    }

    public List<Todo> getAllTodos() {
        User user = getCurrentUser();
        if (user.getRole().equals("ROLE_ADMIN")) {
            return todoRepository.findAll();
        }
        return todoRepository.findByUserId(user.getId());
    }

    public Todo getTodoById(Long id) {
        return todoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Todo với ID: " + id));
    }

    @Transactional
    public Todo createTodo(TodoRequest request) {
        User user = getCurrentUser();
        Todo todo = Todo.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .completed(request.isCompleted())
                .user(user)
                .build();
        return todoRepository.save(todo);
    }

    @Transactional
    public Todo updateTodo(Long id, TodoRequest request) {
        Todo todo = getTodoById(id);
        User user = getCurrentUser();

        if (user.getRole().equals("ROLE_ADMIN") || todo.getUser().getId().equals(user.getId())) {
            todo.setTitle(request.getTitle());
            todo.setDescription(request.getDescription());
            todo.setCompleted(request.isCompleted());
            return todoRepository.save(todo);
        }

        throw new RuntimeException("Bạn không có quyền chỉnh sửa nhiệm vụ này!");
    }

    @Transactional
    public void deleteTodo(Long id) {
        Todo todo = getTodoById(id);
        User user = getCurrentUser();

        if (!user.getRole().equals("ROLE_ADMIN")) {
            throw new RuntimeException("Quyền DELETE chỉ dành cho ADMIN. Bạn không thể thực hiện hành động này!");
        }

        todoRepository.delete(todo);
    }
}