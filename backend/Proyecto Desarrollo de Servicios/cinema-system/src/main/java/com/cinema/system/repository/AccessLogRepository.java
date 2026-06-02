package com.cinema.system.repository;

import com.cinema.system.entity.AccessLog;
import com.cinema.system.entity.AccessLog.AccessStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AccessLogRepository extends JpaRepository<AccessLog, Integer> {

    List<AccessLog> findByTicketId(Integer ticketId);

    List<AccessLog> findByValidatedById(Integer userId);

    List<AccessLog> findByStatus(AccessStatus status);
}