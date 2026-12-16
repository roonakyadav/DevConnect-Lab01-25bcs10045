package com.devconnect.DevConnect.repository;
import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface DeveloperRepository extends JpaRepository<Developer,Long> {
    Optional<Developer> findByEmail(String email);
    Optional<Developer> findByPhoneNumber(String phoneNumber);
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s WHERE LOWER(s.name) = LOWER(:skill)")
    List<Developer> getDeveloperBySkill(@Param("skill") String skill);
}
