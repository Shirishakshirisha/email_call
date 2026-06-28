package com.scm.services;

import java.util.List;

import com.scm.entities.Contact;
import com.scm.entities.User;

public interface BirthdayReminderService {

    List<Contact> getUpcomingBirthdaysThisWeek(User user);

}
