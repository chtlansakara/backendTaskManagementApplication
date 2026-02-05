package com.cht.Task_Mgmt.services.employee;

import com.cht.Task_Mgmt.dto.CommentDto;
import com.cht.Task_Mgmt.dto.TaskDto;
import com.cht.Task_Mgmt.entities.Comment;
import com.cht.Task_Mgmt.entities.Task;
import com.cht.Task_Mgmt.entities.User;
import com.cht.Task_Mgmt.enums.TaskStatus;
import com.cht.Task_Mgmt.repositories.CommentRepository;
import com.cht.Task_Mgmt.repositories.TaskRepository;
import com.cht.Task_Mgmt.utils.JwtUtil;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class EmployeeServiceImpl implements EmployeeService{

    //injecting Task repository, JwtUtil class
    private TaskRepository taskRepository;
    private JwtUtil jwtUtil;
    //comment repository
    private final CommentRepository commentRepository;

    public EmployeeServiceImpl(TaskRepository taskRepository, JwtUtil jwtUtil, CommentRepository commentRepository) {
        this.taskRepository = taskRepository;
        this.jwtUtil = jwtUtil;
        this.commentRepository = commentRepository;
    }

    //method to get tasks list of a user
    @Override
    public List<TaskDto> getTasksByUserId() {
        //get logged in user
        User user = jwtUtil.getLoggedInUser();
        //if user is logged in - find user in database
        if(user != null){
            //get tasks list of the user
            return taskRepository.findAllByUserId(user.getId())
                    .stream()
                    .sorted(Comparator.comparing(Task::getDueDate).reversed())
                    .map(Task::getTaskDto)
                    .collect(Collectors.toList());

        }else{
            //if not throw an exception
            throw new EntityNotFoundException("User not found");
        }
    }

    @Override
    public TaskDto updateTaskStatus(Long id, String status) {
        Optional<Task> optionalTask =  taskRepository.findById(id);

        if(optionalTask.isPresent()){
            //getting Task object from optional
            Task existingTask = optionalTask.get();
            //updating with new details
                //map status String with backend's enum value
            existingTask.setTaskStatus(mapStringToTaskStatus(status));
            //save to db & return as task Dto object
            return taskRepository.save(existingTask).getTaskDto();
        }
        throw new EntityNotFoundException("Task not found");
    }

    private TaskStatus mapStringToTaskStatus(String status){
        return switch (status){
            case "CANCELLED" -> TaskStatus.CANCELLED;
            case "INPROGRESS" -> TaskStatus.INPROGRESS;
            case "COMPLETED" -> TaskStatus.COMPLETED;
            case "DEFERRED" -> TaskStatus.DEFERRED;
            default -> TaskStatus.PENDING;
        };
    }

    @Override
    public TaskDto getTaskbyId(Long id) {
        Optional<Task> optionalTask =  taskRepository.findById(id);
        return optionalTask.map(Task::getTaskDto).orElse(null);
    }
    //create comment for a task
    @Override
    public CommentDto createComment(Long taskId, String content) {
        //find task
        Optional<Task> optionalTask = taskRepository.findById(taskId);
        //get user
        User user = jwtUtil.getLoggedInUser();
        //create comment
        if((optionalTask.isPresent()) && user!= null){
            Comment comment = new Comment();
            comment.setContent(content);
            comment.setCreatedAt(new Date());
            comment.setUser(user);
            comment.setTask(optionalTask.get());
            //create comment in database & return dto
            return commentRepository.save(comment).getCommentDto();
        }
        //if task or user is not found
        throw new EntityNotFoundException("User or task not found!");
    }

    //get comments by task id
    @Override
    public List<CommentDto> getCommentsByTaskId(Long taskId) {

        return commentRepository.findAllByTaskId(taskId)
                .stream()
                .sorted(Comparator.comparing(Comment::getCreatedAt))
                .map(Comment::getCommentDto)
                .collect(Collectors.toList());
    }

}
