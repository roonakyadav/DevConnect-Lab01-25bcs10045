package com.devconnect.DevConnect.repository;
import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;
public interface ProjectRepository extends JpaRepository<Project,Long> {
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.skills s LEFT JOIN p.techStack t WHERE LOWER(s) = LOWER(:skill) OR LOWER(t.name) = LOWER(:skill)")
    List<Project> getProjectBySkill(@Param("skill") String skill);
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m WHERE p.projectOwner.id = :id OR m.developer.id = :id")
    List<Project> getProjectByDeveloperId(@Param("id") Long id);
}
