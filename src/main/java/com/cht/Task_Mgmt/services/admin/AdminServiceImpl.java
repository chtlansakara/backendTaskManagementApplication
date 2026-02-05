package com.cht.Task_Mgmt.services.admin;

import com.cht.Task_Mgmt.dto.CommentDto;
import com.cht.Task_Mgmt.dto.TaskDto;
import com.cht.Task_Mgmt.dto.UserDto;
import com.cht.Task_Mgmt.entities.Comment;
import com.cht.Task_Mgmt.entities.Task;
import com.cht.Task_Mgmt.entities.User;
import com.cht.Task_Mgmt.enums.TaskStatus;
import com.cht.Task_Mgmt.enums.UserRole;
import com.cht.Task_Mgmt.repositories.CommentRepository;
import com.cht.Task_Mgmt.repositories.TaskRepository;
import com.cht.Task_Mgmt.repositories.UserRepository;
import com.cht.Task_Mgmt.utils.JwtUtil;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AdminServiceImpl implements AdminService{
    //injecting with UserRepository
    private final UserRepository userRepository;
    //task repository
    private final TaskRepository taskRepository;
    //comment repository
    private final CommentRepository commentRepository;

    //injecting JwtUtil - to get logged user
    private final JwtUtil jwtUtil;

    public AdminServiceImpl(
            UserRepository userRepository,
            TaskRepository taskRepository,
            CommentRepository commentRepository,
            JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.commentRepository = commentRepository;
        this.jwtUtil = jwtUtil;
    }

    //getting list of users filtering out user role as EMPLOYEE
    @Override
    public List<UserDto> getUsers() {
        return userRepository.findAll()
                .stream()
                .filter(user -> user.getUserRole() == UserRole.EMPLOYEE)
                .map(User::getUserDto)
                .collect(Collectors.toList());
    }
    @Override
    public TaskDto createTask(TaskDto taskDto) {
        //finding the user/employee of the task from database
        Optional<User> optionalUser = userRepository.findById(taskDto.getEmployeeId());
        //if user is present, create a new task
        if(optionalUser.isPresent()){
            //create Task from TaskDto
            Task task = new Task();
            task.setId(taskDto.getId());
            task.setTitle(taskDto.getTitle());
            task.setDescription(taskDto.getDescription());
            task.setDueDate(taskDto.getDueDate());
            task.setPriority(taskDto.getPriority());
            //setting default value for task status as PENDING
            task.setTaskStatus(TaskStatus.PENDING);
            task.setUser(optionalUser.get());
            //create task in database & return taskDto
            return taskRepository.save(task).getTaskDto();
        }
        return null;
    }

    //return the list sorted by due date
    @Override
    public List<TaskDto> getTasks() {
        return taskRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Task::getDueDate).reversed())
                .map(Task::getTaskDto)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteTask(Long id) {
        taskRepository.deleteById(id);
    }

    @Override
    public TaskDto getTaskbyId(Long id) {
        Optional<Task> optionalTask =  taskRepository.findById(id);
        return optionalTask.map(Task::getTaskDto).orElse(null);
    }

    @Override
    public TaskDto updateTask(Long id, TaskDto taskDto) {
        Optional<Task> optionalTask =  taskRepository.findById(id);
        Optional<User> optionalUser = userRepository.findById(taskDto.getEmployeeId());
        if(optionalTask.isPresent() && optionalUser.isPresent()){
            //getting Task object from optional
            Task existingTask = optionalTask.get();
            //updating with new details
            existingTask.setTitle(taskDto.getTitle());
            existingTask.setDescription(taskDto.getDescription());
            existingTask.setDueDate(taskDto.getDueDate());
            existingTask.setPriority(taskDto.getPriority());
            //setting User object
            existingTask.setUser(optionalUser.get());
            //map status String with backend's enum value
            existingTask.setTaskStatus(mapStringToTaskStatus(String.valueOf(taskDto.getTaskStatus())));
            //save to db & return as task Dto object
            return taskRepository.save(existingTask).getTaskDto();

        }
        return null;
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

    //method to search tasks by title
    @Override
    public List<TaskDto> searchTaskByTitle(String title) {
        return taskRepository.findAllByTitleContaining(title)
                .stream()
                .sorted(Comparator.comparing(Task::getDueDate).reversed())
                .map(Task::getTaskDto)
                .collect(Collectors.toList());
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
