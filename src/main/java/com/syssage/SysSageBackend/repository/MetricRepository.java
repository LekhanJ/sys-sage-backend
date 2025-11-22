package com.syssage.SysSageBackend.repository;

import com.syssage.SysSageBackend.entity.Metric;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MetricRepository extends JpaRepository<Metric, Long> {
    List<Metric> findByMachineIdOrderByTimestampDesc(Long machineId);

    @Query("SELECT m FROM Metric m WHERE m.machine.id = :machineId AND m.timestamp >= :startTime ORDER BY m.timestamp DESC")
    List<Metric> findByMachineIdAndTimestampAfter(@Param("machineId") Long machineId, @Param("startTime") LocalDateTime startTime);

    @Query("SELECT m FROM Metric m WHERE m.machine.user.id = :userId ORDER BY m.timestamp DESC")
    List<Metric> findByUserId(@Param("userId") Long userId);
}
