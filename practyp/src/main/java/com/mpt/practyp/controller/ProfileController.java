package com.mpt.practyp.controller;

import com.mpt.practyp.model.Profile;
import com.mpt.practyp.service.ProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/profiles")
public class ProfileController {

    @Autowired
    private ProfileService profileService;

    private static final int PAGE_SIZE = 10;

    @GetMapping("/list")
    public String listProfiles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "address") String sort,
            @RequestParam(defaultValue = "asc") String dir,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "false") boolean showDeleted,
            Model model
    ) {
        Sort.Direction direction = dir.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, PAGE_SIZE, Sort.by(direction, sort));

        Page<Profile> profilePage;
        if (search != null && !search.isEmpty()) {
            profilePage = profileService.search(search, showDeleted, pageable);
        } else {
            profilePage = profileService.findAll(showDeleted, pageable);
        }

        model.addAttribute("profilePage", profilePage);
        model.addAttribute("search", search);
        model.addAttribute("sort", sort);
        model.addAttribute("dir", dir);
        model.addAttribute("showDeleted", showDeleted);

        return "profiles-list";
    }

    @GetMapping("/new")
    public String showForm(Model model) {
        model.addAttribute("profile", new Profile());
        return "profile-form";
    }

    @PostMapping("/save")
    public String saveProfile(@Valid @ModelAttribute Profile profile, BindingResult result) {
        if (result.hasErrors()) return "profile-form";
        profileService.create(profile);
        return "redirect:/profiles/list";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Profile profile = profileService.findById(id);
        if (profile == null) return "redirect:/profiles/list";
        model.addAttribute("profile", profile);
        return "profile-form";
    }

    @PostMapping("/update/{id}")
    public String updateProfile(@PathVariable Long id, @Valid @ModelAttribute Profile profile, BindingResult result) {
        if (result.hasErrors()) return "profile-form";
        profile.setId(id);
        profileService.update(profile);
        return "redirect:/profiles/list";
    }

    @PostMapping("/delete")
    public String deleteProfile(@RequestParam Long id, @RequestParam(required = false) boolean soft) {
        if (soft) profileService.softDelete(id);
        else profileService.hardDelete(id);
        return "redirect:/profiles/list";
    }

    @PostMapping("/restore")
    public String restoreProfile(@RequestParam Long id) {
        profileService.restore(id);
        return "redirect:/profiles/list?showDeleted=true";
    }
}
