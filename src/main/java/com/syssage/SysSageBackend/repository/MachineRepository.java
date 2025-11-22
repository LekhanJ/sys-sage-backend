package com.syssage.SysSageBackend.repository;

import com.syssage.SysSageBackend.entity.Machine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MachineRepository extends JpaRepository<Machine, Long> {
    List<Machine> findByUserId(Long userId);
    Optional<Machine> findByUserIdAndMachineName(Long userId, String machineName);
    List<Machine> findByUserIdAndIsActive(Long userId, Boolean isActive);
}
