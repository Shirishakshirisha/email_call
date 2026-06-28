package com.scm.services.impl;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.scm.entities.Contact;
import com.scm.entities.User;
import com.scm.repsitories.BirthdayReminderRepo;
import com.scm.services.BirthdayReminderService;

@Service
public class BirthdayReminderServiceImpl implements BirthdayReminderService {

    @Autowired
    private BirthdayReminderRepo birthdayReminderRepo;

    @Override
    public List<Contact> getUpcomingBirthdaysThisWeek(User user) {
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate weekEnd = weekStart.plusDays(6);

        return birthdayReminderRepo.findContactsWithBirthdayByUserId(user.getUserId()).stream()
                .filter(contact -> isBirthdayInWeek(contact.getBirthday(), weekStart, weekEnd))
                .collect(Collectors.toList());
    }

    private boolean isBirthdayInWeek(LocalDate birthday, LocalDate weekStart, LocalDate weekEnd) {
        for (LocalDate date = weekStart; !date.isAfter(weekEnd); date = date.plusDays(1)) {
            if (birthday.getMonthValue() == date.getMonthValue()
                    && birthday.getDayOfMonth() == date.getDayOfMonth()) {
                return true;
            }
        }
        return false;
    }

}
