package com.scm.controllers;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.scm.entities.User;
import com.scm.forms.UserProfileForm;
import com.scm.helpers.AppConstants;
import com.scm.helpers.Helper;
import com.scm.helpers.Message;
import com.scm.helpers.MessageType;
import com.scm.services.ImageService;
import com.scm.services.BirthdayReminderService;
import com.scm.services.UserService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/user")
public class UserController {

    private Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    @Autowired
    private ImageService imageService;

    @Autowired
    private BirthdayReminderService birthdayReminderService;

    @GetMapping("/dashboard")
    public String userDashboard(Model model, Authentication authentication) {
        System.out.println("User dashboard");
        String email = Helper.getEmailOfLoggedInUser(authentication);
        User user = userService.getUserByEmail(email);
        model.addAttribute("upcomingBirthdays", birthdayReminderService.getUpcomingBirthdaysThisWeek(user));
        return "user/dashboard";
    }

    @RequestMapping(value = "/profile")
    public String userProfile(Model model, Authentication authentication) {
        return "user/profile";
    }

    @GetMapping("/profile/edit")
    public String editProfile(Model model, Authentication authentication) {
        String email = Helper.getEmailOfLoggedInUser(authentication);
        User user = userService.getUserByEmail(email);

        UserProfileForm userProfileForm = new UserProfileForm();
        userProfileForm.setName(user.getName());
        userProfileForm.setAbout(user.getAbout());
        userProfileForm.setPhoneNumber(user.getPhoneNumber());

        model.addAttribute("userProfileForm", userProfileForm);
        model.addAttribute("currentProfilePic", user.getProfilePic());

        return "user/profile_edit";
    }

    @PostMapping("/profile/edit")
    public String updateProfile(
            @Valid @ModelAttribute UserProfileForm userProfileForm,
            BindingResult bindingResult,
            Authentication authentication,
            HttpSession session,
            Model model) {

        if (bindingResult.hasErrors()) {
            String email = Helper.getEmailOfLoggedInUser(authentication);
            User user = userService.getUserByEmail(email);
            model.addAttribute("currentProfilePic", user.getProfilePic());
            return "user/profile_edit";
        }

        String email = Helper.getEmailOfLoggedInUser(authentication);
        User user = userService.getUserByEmail(email);

        user.setName(userProfileForm.getName());
        user.setAbout(userProfileForm.getAbout());
        user.setPhoneNumber(userProfileForm.getPhoneNumber());

        if (userProfileForm.getProfileImage() != null && !userProfileForm.getProfileImage().isEmpty()) {
            String filename = UUID.randomUUID().toString();
            String fileURL = imageService.uploadImage(
                    userProfileForm.getProfileImage(), filename, AppConstants.USER_IMAGE_FOLDER);

            if (fileURL == null) {
                session.setAttribute("message", Message.builder()
                        .content("Profile image upload failed. Please try again.")
                        .type(MessageType.red)
                        .build());
                model.addAttribute("currentProfilePic", user.getProfilePic());
                return "user/profile_edit";
            }

            user.setProfilePic(fileURL);
            user.setCloudinaryImagePublicId(AppConstants.USER_IMAGE_FOLDER + "/" + filename);
        }

        userService.updateUser(user);
        logger.info("Profile updated for user {}", email);

        session.setAttribute("message", Message.builder()
                .content("Profile updated successfully")
                .type(MessageType.green)
                .build());

        return "redirect:/user/profile";
    }

}
