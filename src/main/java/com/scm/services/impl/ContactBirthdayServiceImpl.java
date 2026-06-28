package com.scm.services.impl;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.scm.entities.Contact;
import com.scm.helpers.ResourceNotFoundException;
import com.scm.repsitories.ContactRepo;
import com.scm.services.ContactBirthdayService;

@Service
public class ContactBirthdayServiceImpl implements ContactBirthdayService {

    @Autowired
    private ContactRepo contactRepo;

    @Override
    public void saveBirthday(String contactId, LocalDate birthday) {
        if (birthday == null) {
            return;
        }

        Contact contact = contactRepo.findById(contactId)
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found with given id " + contactId));
        contact.setBirthday(birthday);
        contactRepo.save(contact);
    }

}
