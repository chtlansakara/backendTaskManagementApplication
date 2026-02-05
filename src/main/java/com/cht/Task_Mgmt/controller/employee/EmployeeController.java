package com.cht.Task_Mgmt.controller.employee;

import com.cht.Task_Mgmt.dto.CommentDto;
import com.cht.Task_Mgmt.dto.TaskDto;
import com.cht.Task_Mgmt.services.employee.EmployeeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employee")
@CrossOrigin("*")
public class EmployeeController {
    private final EmployeeService employeeService;
    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    //get tasks list of a user
     @GetMapping("/tasks")
    public ResponseEntity<List<TaskDto>> getTasksByUserId(){
        return ResponseEntity.ok(employeeService.getTasksByUserId());
     }

     //update task status
    @GetMapping("/tasks/{id}/{status}")
    public ResponseEntity<TaskDto> updateTaskStatusById(@PathVariable Long id, @PathVariable String status){
        TaskDto updatedTaskDto =  employeeService.updateTaskStatus(id, status);
        if(updatedTaskDto == null){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        return ResponseEntity.ok(updatedTaskDto);
    }

    //to get a task by id
    @GetMapping("/tasks/{id}")
    public ResponseEntity<TaskDto> getTaskById(@PathVariable Long id){
        return ResponseEntity.ok(employeeService.getTaskbyId(id));
    }


    //to create a comment for a task
    @PostMapping("tasks/comment/{taskId}")
    public ResponseEntity<CommentDto> createComment(@PathVariable Long taskId, @RequestParam String content){
        CommentDto createdCommentDto = employeeService.createComment(taskId, content);
        if(createdCommentDto == null) return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        return ResponseEntity.status(HttpStatus.CREATED).body(createdCommentDto);
    }

    //to get all comments
    @GetMapping("comments/{taskId}")
    public ResponseEntity<List<CommentDto>> getCommentsByTaskId(@PathVariable Long taskId){
        return ResponseEntity.ok(employeeService.getCommentsByTaskId(taskId));
    }

}
