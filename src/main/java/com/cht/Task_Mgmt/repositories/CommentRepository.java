package com.cht.Task_Mgmt.repositories;

import com.cht.Task_Mgmt.entities.Comment;
import com.cht.Task_Mgmt.entities.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment,Long> {
    List<Comment> findAllByTaskId(Long taskId);
}
