package com.cht.Task_Mgmt.services.employee;


import com.cht.Task_Mgmt.dto.CommentDto;
import com.cht.Task_Mgmt.dto.TaskDto;

import java.util.List;

public interface EmployeeService {

    List<TaskDto> getTasksByUserId();

    TaskDto updateTaskStatus(Long id, String status);

    //get Task by id
    TaskDto getTaskbyId(Long id);

    //create comment for a task
    CommentDto createComment(Long taskId, String content);

    //get comments for a task
    List<CommentDto> getCommentsByTaskId(Long taskId);
}
