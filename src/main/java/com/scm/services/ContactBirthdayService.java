package com.scm.services;

import java.time.LocalDate;

public interface ContactBirthdayService {

    void saveBirthday(String contactId, LocalDate birthday);

}
