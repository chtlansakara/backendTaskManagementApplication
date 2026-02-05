package com.cht.Task_Mgmt.services.admin;

import com.cht.Task_Mgmt.dto.CommentDto;
import com.cht.Task_Mgmt.dto.TaskDto;
import com.cht.Task_Mgmt.dto.UserDto;

import java.util.List;

public interface AdminService {

    //returns Users as a list of user-dto objects
    List<UserDto> getUsers();

    //create a task
    TaskDto createTask(TaskDto taskDto);

    //to get tasks
    List<TaskDto> getTasks();

    //to delete task
    void deleteTask(Long id);

    //get Task by id
    TaskDto getTaskbyId(Long id);

    //update task by id
    TaskDto updateTask(Long id, TaskDto taskDto);

    //search tasks by title
    List<TaskDto> searchTaskByTitle(String title);

    //create comment for a task
    CommentDto createComment(Long taskId, String content);

    //get comments for a task
    List<CommentDto> getCommentsByTaskId(Long taskId);
}

