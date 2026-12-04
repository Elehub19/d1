package ru.skypro.homework.repository;

import java.util.List;
import java.util.Optional;
import javax.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import ru.skypro.homework.entity.AdEntity;

public interface AdRepository extends JpaRepository<AdEntity, Integer> {

    List<AdEntity> findAllByAuthor_Id(Integer authorId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from AdEntity a where a.id = :id")
    Optional<AdEntity> findForUpdate(Integer id);
}
