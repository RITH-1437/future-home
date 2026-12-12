package com.futurehome.repository;

import com.futurehome.constant.MessageStatus;
import com.futurehome.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findAllByOrderByCreatedAtDesc();

    List<Message> findByStatusOrderByCreatedAtDesc(MessageStatus status);
}
