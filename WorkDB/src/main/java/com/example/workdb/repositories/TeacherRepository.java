package com.example.workdb.repositories;

import com.example.workdb.entities.Teacher;
import com.example.workdb.repositories.projections.LastNameCount;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {
   Page<Teacher> findByFirstNameContainingIgnoreCase(String firstName, Pageable pageable);
   Page<Teacher> findByAgeGreaterThanAndAgeLessThan(int from, int to, Pageable pageable);
   Page<Teacher> findByEmailEndingWithIgnoreCase(String domain, Pageable pageable);
   Page<Teacher> findByLastNameContainingIgnoreCase(String lastName, Pageable pageable);
   Page<Teacher>findByLastName(String lastName, Pageable pageable);
   Page<Teacher> findByAgeGreaterThan(int age, Pageable pageable);
   Page<Teacher>findByAgeLessThan(int age, Pageable pageable);

 Page<Teacher> findByAgeBetween(int from, int to, Pageable pageable);
//    Teacher findByFirstNameAndLastName(String firstName, String lastName);
@Query(
        value = "SELECT t.* FROM dbo.teacher t WHERE t.email LIKE '%@gmail.com'",
        countQuery = "SELECT COUNT(*) FROM dbo.teacher t WHERE t.email LIKE '%@gmail.com'",
        nativeQuery = true
)
Page<Teacher> findAllWithGmail(Pageable pageable);

   // с пагинацией:
   @Query(value = """
        SELECT t.last_name AS lastName,
               COUNT(*)    AS cnt
        FROM dbo.teacher t
        GROUP BY t.last_name
        ORDER BY cnt DESC
        """,
           countQuery = "SELECT COUNT(DISTINCT t.last_name) FROM dbo.teacher t",
           nativeQuery = true)
   Page<LastNameCount> findLastNameCounts(Pageable pageable);

   @Query(value = """
        SELECT t.*
        FROM dbo.teacher t
        ORDER BY t.id
        OFFSET :offset ROWS
        FETCH NEXT :size ROWS ONLY
        """,
           nativeQuery = true)
   List<Teacher> findPageOrderById(@Param("offset") int offset,
                                   @Param("size")   int size);

   @Query(value = "SELECT COUNT(*) FROM dbo.teacher", nativeQuery = true)
   long countAllNative();


   @Modifying(clearAutomatically = true, flushAutomatically = true)
   @Transactional
   @Query(value = """
        UPDATE dbo.teacher
        SET age = age + :delta
        WHERE age < :maxAge
        """, nativeQuery = true)
   int incrementAgeForYoungerThan(@Param("delta") int delta,
                                  @Param("maxAge") int maxAge);




   @Modifying(clearAutomatically = true, flushAutomatically = true)
   @Transactional
   @Query(value = "DELETE FROM dbo.teacher WHERE age < :age", nativeQuery = true)
   int deleteAllByAgeLessThanNative(@Param("age") int age);



   @Modifying(clearAutomatically = true, flushAutomatically = true)
   @Transactional
   @Query(value = """
        INSERT INTO dbo.teacher (first_name, last_name, age, email)
        VALUES (:firstName, :lastName, :age, :email)
        """, nativeQuery = true)
   int insertTeacher(@Param("firstName") String firstName,
                     @Param("lastName")  String lastName,
                     @Param("age")       Integer age,
                     @Param("email")     String email);

   @Query(value = "EXEC dbo.GetPersonsAbove10", nativeQuery = true)
   List<Teacher> execGetPersonsAbove10();



   @Query(value = "EXEC dbo.GetPersonsAboveAge @minAge = :minAge", nativeQuery = true)
   java.util.List<Teacher> execGetPersonsAboveAge(@Param("minAge") int minAge);

}
