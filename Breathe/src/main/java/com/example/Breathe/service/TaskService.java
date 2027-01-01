package com.example.Breathe.service;

import com.example.Breathe.DTOS.TaskRequest;
import com.example.Breathe.DTOS.TaskResponse;
import com.example.Breathe.DTOS.TaskUpdateRequest;
import com.example.Breathe.config.FetchUser;
import com.example.Breathe.entity.Task;
import com.example.Breathe.entity.User;
import com.example.Breathe.exception.ResourceNotFoundException;
import com.example.Breathe.repository.taskRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class TaskService {
    private final taskRepository taskRepo;
    private final FetchUser fetchUser;

    //getAll() is the service method for your GET /api/tasks endpoint—its job is to fetch all tasks
    // belonging only to the currently logged-in user,newest first, and send them back in a safe format.
    @Transactional
    public List<TaskResponse> getAll(){
        User user = fetchUser.get();
        return taskRepo.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream().map(TaskResponse::from).toList();
        //.stream() = turns the List<Task> into a conveyor belt so you can process one Task at a time.
        // .map(TaskResponse::from) = runs TaskResponse.from(task) on each item on the belt, swapping every Task entity for a TaskResponse record.
        // .toList() = collects all the converted TaskResponse items back into a List<TaskResponse> to return from GET /api/tasks.   Without it, you'd have to write a for loop, create an empty ArrayList<TaskResponse>, and call .add(TaskResponse.from(t)) yourself.
}

 // req.status() pulls the status field from TaskRequest
 // .taskStatus(...) puts it into the Task entity
 // taskRepo.save(task) saves that row in MySQL (and fills in DB/lifecycle fields like id and createdAt)
 // TaskResponse.from(...) maps that saved Task entity back into a TaskResponse record to return from the endpoint.
    @Transactional
    public TaskResponse create(TaskRequest req)  {
        User user = fetchUser.get();
        Task task = Task.builder()
                .task(req.task())
                .taskStatus(req.status())            // null → defaults to TODO in @PrePersist
                .taskPriority(req.priority())
                .dueDate(req.dueDate())
                .user(user)                      // ownership is set HERE, from the JWT
                .build();
        return TaskResponse.from(taskRepo.save(task));
    }


    //findOwned(id) loads the Task inside @Transactional,
// Hibernate tracks it as a managed entity. Mutating its fields (setTask, setTaskStatus, etc.) marks it dirty,
// and Hibernate automatically flushes an UPDATE to MySQL when the transaction commits (right as update() returns).
    @Transactional
    public TaskResponse update(Long id, TaskUpdateRequest req) {
        Task task = findOwned(id);
        if (req.task() != null) {
            if (req.task().isBlank())
                throw new IllegalArgumentException("Task cannot be blank");
            task.setTask(req.task().trim());
        }
        if (req.status() != null)      task.setTaskStatus(req.status());
        if (req.priority() != null)    task.setTaskPriority(req.priority());
        if (req.dueDate() != null)     task.setDueDate(req.dueDate());
        return TaskResponse.from(task);
    }


    //fetchUser.get() to get the current logged-in User and then looks for a task matching both id and that userId before deleting it.
    @Transactional
    public void delete(Long id) {
        taskRepo.delete(findOwned(id));
    }
    private Task findOwned(Long id) {
        User user = fetchUser.get();
        return taskRepo.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
    }

}