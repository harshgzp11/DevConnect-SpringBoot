package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    Optional<Developer> findByEmail(String email);

    boolean existsByEmailOrPhoneNumber(String email, String phoneNumber);

    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Developer> getDeveloperBySkill(@Param("skillName") String skill);

    @Query(value = "SELECT * FROM developers WHERE developer_email = :email AND developer_phone_number = :phoneNumber",
            nativeQuery = true)
    Optional<Developer> findByEmailAndPhoneNumber(@Param("email") String email,
                                                  @Param("phoneNumber") String phoneNumber);
}
