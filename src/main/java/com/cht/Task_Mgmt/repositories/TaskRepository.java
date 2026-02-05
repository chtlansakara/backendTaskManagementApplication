package com.cht.Task_Mgmt.repositories;

import com.cht.Task_Mgmt.dto.TaskDto;
import com.cht.Task_Mgmt.entities.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task,Long> {

    List<Task> findAllByTitleContaining(String title);

   List<Task> findAllByUserId(Long id);
}
