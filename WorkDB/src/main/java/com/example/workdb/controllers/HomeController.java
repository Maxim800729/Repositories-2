package com.example.workdb.controllers;

import com.example.workdb.entities.Teacher;
import com.example.workdb.repositories.TeacherRepository;
import com.example.workdb.services.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.workdb.repositories.projections.LastNameCount;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/teacher")
public class HomeController {

    @Autowired
    private TeacherRepository teacherRepository;

//               1. Получить все записи с сортировкой по firstName по возрастанию.

   @GetMapping("/by-asc")
    public List<Teacher> getAll() {

        return teacherRepository.findAll(Sort.by(Sort.Direction.ASC, "firstName"));
    }


//             2. Получить все записи с сортировкой по age по убыванию.

@GetMapping("/by-desc")
public List<Teacher> getAllByAgeDesc() {

    return teacherRepository.findAll(Sort.by(Sort.Direction.DESC, "age"));
}

//           3. Вернуть первую страницу (по 5 элементов) с сортировкой по id.

    @GetMapping("/by-id")
    public List<Teacher> getFirstPage() {
Pageable pageable = PageRequest.of(0, 5, Sort.by(Sort.Direction.ASC, "id"));
        return teacherRepository.findAll(pageable).getContent();
    }

//           4.(Вернуть вторую страницу (по 10 элементов) с сортировкой по lastName.
    @GetMapping("/by-lastName")
    public List<Teacher> getSecondPage() {
Pageable pageable = PageRequest.of(1, 10, Sort.by(Sort.Direction.ASC, "lastName"));
        return teacherRepository.findAll(pageable).getContent();
    }

//          5. Найти записи Person, у которых возраст больше 18 лет, с пагинацией.

    @GetMapping("/adults")
    public List<Teacher> getAdults(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "asc") String type

    ) {
        Sort s = type.equalsIgnoreCase("desc")
                ? Sort.by(sort).descending()
                : Sort.by(sort).ascending();

        Pageable pageable = PageRequest.of(page, size, s);
        return teacherRepository.findByAgeGreaterThan(18, pageable).getContent();
    }

    //         6. Найти записи Person по lastName, возвращая только первую страницу.

    @GetMapping("/by-lastname")
    public List<Teacher> getByLastNameFirstPage(
            @RequestParam String lastName,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "lastName") String sort,
            @RequestParam(defaultValue = "asc") String type
    ) {
        Sort s = type.equalsIgnoreCase("desc")
                ? Sort.by(sort).descending()
                : Sort.by(sort).ascending();

        Pageable pageable = PageRequest.of(0, size, s);
        return teacherRepository
                .findByLastNameContainingIgnoreCase(lastName, pageable) // или findByLastName(...)
                .getContent();

    }
//            7. Реализовать метод, который возвращает все записи с несколькими сортировками (по age и lastName).
@GetMapping("/sorted/age-lastname")
public List<Teacher> getAllSortedByAgeThenLastName(
        @RequestParam(defaultValue = "asc") String ageDir,
        @RequestParam(defaultValue = "asc") String lastNameDir
) {
    Sort sort = Sort.by(
            "desc".equalsIgnoreCase(ageDir) ? Sort.Order.desc("age") : Sort.Order.asc("age"),
            "desc".equalsIgnoreCase(lastNameDir) ? Sort.Order.desc("lastName") : Sort.Order.asc("lastName")
    );
    return teacherRepository.findAll(sort);
}
//           8. Получить записи с фильтром email LIKE %gmail.com и пагинацией.

    @GetMapping("/by-email")
    public List<Teacher> getByEmailDomain(
            @RequestParam(defaultValue = "gmail.com") String domain,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "asc") String type
    ) {
        Sort sortSpec = "desc".equalsIgnoreCase(type)
                ? Sort.by(sort).descending()
                : Sort.by(sort).ascending();

        Pageable pageable = PageRequest.of(page, size, sortSpec);
        return teacherRepository
                .findByEmailEndingWithIgnoreCase(domain, pageable)
                .getContent();
    }
//                   9. Найти записи в возрастном диапазоне (от 20 до 40) с постраничной выборкой.

    @GetMapping("/by-age-range")
public List<Teacher> getByAgeRange(
        @RequestParam(defaultValue = "20")int from,
        @RequestParam(defaultValue = "40")int to,
        @RequestParam(defaultValue = "o")int page,
        @RequestParam(defaultValue = "5")int size,
        @RequestParam(defaultValue = "age")String sort,
        @RequestParam(defaultValue = "asc")String type)
    {
       Sort sortSpec = "desc".equalsIgnoreCase(type)
               ?Sort.by(sort).descending()
               :Sort.by(sort).ascending();
       Pageable pageable = PageRequest.of(page, size, sortSpec);
       return teacherRepository.findByAgeBetween(from,to,pageable).getContent();
    }

// 10 Реализовать поиск Person по имени с сортировкой и пагинацией одновременно.
@GetMapping("/by-firstname")
public Page<Teacher> getByFirstNamePaged(
        @RequestParam String firstName,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "5") int size,
        @RequestParam(defaultValue = "id") String sort,
        @RequestParam(defaultValue = "asc") String type
) {
    Sort sortSpec = "desc".equalsIgnoreCase(type)
            ? Sort.by(sort).descending()
            : Sort.by(sort).ascending();
    return teacherRepository.findByFirstNameContainingIgnoreCase(
            firstName, PageRequest.of(page, size, sortSpec)
    );
}
//________________________________________________________________________________
//    2)  Задания для nativeQuery = true ( Можно с DTO или без)
//_________________________________________________________________________________
//    SELECT (native):
//    Напиши метод репозитория c @Query(nativeQuery = true),
//    который вернёт всех Person, у кого email оканчивается на @gmail.com (используй LIKE '%@gmail.com').
@GetMapping("/native/gmail")
public List<Teacher> getGmail(
        @RequestParam(defaultValue = "0")  int page,
        @RequestParam(defaultValue = "5")  int size,
        @RequestParam(defaultValue = "last_name") String sort, // <— колонка!
        @RequestParam(defaultValue = "asc") String type
) {
    Sort s = "desc".equalsIgnoreCase(type) ? Sort.by(sort).descending() : Sort.by(sort).ascending();
    Pageable pageable = PageRequest.of(page, size, s);
    return teacherRepository.findAllWithGmail(pageable).getContent();
}

//    SELECT + агрегаты (native):
//    Верни пары (lastName, count) с количеством людей на каждую фамилию, отсортированных по count DESC.
//            (Группировка GROUP BY lastName, возврат в интерфейс-проекцию).


    @GetMapping("/stats/lastnames/page")
    public Page<LastNameCount> lastNameStatsPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return teacherRepository.findLastNameCounts(PageRequest.of(page, size));
    }
//    Пагинация SQL Server (native):
//    Метод с параметрами page, size, который вернёт людей по
//    ORDER BY id с использованием OFFSET :offset ROWS FETCH NEXT :size ROWS ONLY.
@GetMapping("/native/page-by-id")
public List<Teacher> getNativePageById(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
) {
    if (page < 0) page = 0;
    if (size <= 0) size = 10;
    int offset = page * size;
    return teacherRepository.findPageOrderById(offset, size);
}

//    UPDATE (native @Modifying):
//    Метод репозитория @Modifying @Query(nativeQuery = true),
//    который увеличивает age на :delta у всех, у кого age < :maxAge. Верни количество обновлённых строк.
@PostMapping("/native/age/increment")
public Map<String, Object> incrementAge(
        @RequestParam int delta,
        @RequestParam int maxAge
) {
    int updated = teacherRepository.incrementAgeForYoungerThan(delta, maxAge);
    return Map.of("updatedRows", updated, "delta", delta, "maxAge", maxAge);
}
//    DELETE (native @Modifying):
//    Метод @Modifying @Query(nativeQuery = true), который удаляет всех Person,
//    у кого age < :age. Верни количество удалённых строк.

    @DeleteMapping("/native/age/lt")
    public Map<String, Object> deleteYoungerThan(@RequestParam int age) {
        int deleted = teacherRepository.deleteAllByAgeLessThanNative(age);
        return Map.of("deletedRows", deleted, "thresholdAge", age);
    }

//    INSERT (native @Modifying):
//    Метод @Modifying @Query(nativeQuery = true), который вставляет новую запись в
//    таблицу persons (значения приходят из параметров метода). Проверить, что метод возвращает 1.

    @PostMapping("/native/teacher/insert")
    public Map<String, Object> insertTeacher(
            @RequestParam String firstName,
            @RequestParam String lastName,
            @RequestParam Integer age,
            @RequestParam String email
    ) {
        int rows = teacherRepository.insertTeacher(firstName, lastName, age, email);
        return Map.of("inserted", rows);
    }


//    EXEC без параметров (native):
//    Создай в БД процедуру GetPersonsAbove10, возвращающую SELECT * FROM persons WHERE age > 10.
//    В репозитории сделай метод с @Query(value = "EXEC GetPersonsAbove10", nativeQuery = true) и верни List<Person>.

    @GetMapping("/native/proc/above10")
    public List<Teacher> callProcAbove10() {
        return teacherRepository.execGetPersonsAbove10();
    }


//    EXEC с IN-параметром (native):
//    Процедура GetPersonsAboveAge @minAge INT → SELECT * FROM persons WHERE age > @minAge.
//    В репозитории метод @Query(value = "EXEC GetPersonsAboveAge :minAge",
//    nativeQuery = true) с параметром @Param("minAge").
@GetMapping("/native/proc/above-age")
public List<Teacher> callProcAboveAge(@RequestParam int minAge) {
    return teacherRepository.execGetPersonsAboveAge(minAge);
}


}