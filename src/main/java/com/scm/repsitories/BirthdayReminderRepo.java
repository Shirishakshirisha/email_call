package com.scm.repsitories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.scm.entities.Contact;

@Repository
public interface BirthdayReminderRepo extends JpaRepository<Contact, String> {

    @Query("SELECT c FROM Contact c WHERE c.user.id = :userId AND c.birthday IS NOT NULL")
    List<Contact> findContactsWithBirthdayByUserId(@Param("userId") String userId);

}
