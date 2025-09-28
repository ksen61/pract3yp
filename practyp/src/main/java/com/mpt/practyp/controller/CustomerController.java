package com.mpt.practyp.controller;

import com.mpt.practyp.model.Customer;
import com.mpt.practyp.model.Profile;
import com.mpt.practyp.service.CustomerService;
import com.mpt.practyp.service.ProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;


@Controller
@RequestMapping("/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private ProfileService profileService;

    private static final int PAGE_SIZE = 10;

    @GetMapping("/list")
    public String listCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "firstName") String sort,
            @RequestParam(defaultValue = "asc") String dir,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "false") boolean showDeleted,
            Model model
    ) {
        Sort.Direction direction = dir.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, PAGE_SIZE, Sort.by(direction, sort));

        Page<Customer> customerPage;
        if (search != null && !search.isEmpty()) {
            customerPage = customerService.search(search, showDeleted, pageable);
        } else {
            customerPage = customerService.findAll(showDeleted, pageable);
        }

        model.addAttribute("customerPage", customerPage);
        model.addAttribute("search", search);
        model.addAttribute("sort", sort);
        model.addAttribute("dir", dir);
        model.addAttribute("showDeleted", showDeleted);

        return "customers-list";
    }

    @PostMapping("/delete")
    public String deleteCustomer(@RequestParam Long id, @RequestParam(required = false) boolean soft) {
        if (soft) customerService.softDelete(id);
        else customerService.hardDelete(id);
        return "redirect:/customers/list";
    }

    @PostMapping("/restore")
    public String restoreCustomer(@RequestParam Long id) {
        customerService.restore(id);
        return "redirect:/customers/list?showDeleted=true";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Customer customer = customerService.findById(id);
        if (customer == null) return "redirect:/customers/list";

        model.addAttribute("customer", customer);

        Pageable pageable = PageRequest.of(0, 100);
        Page<Profile> page = profileService.findAll(false, pageable);
        List<Profile> profiles = page.getContent();
        model.addAttribute("profiles", profiles);

        return "customer-form";
    }


    @PostMapping("/save")
    public String saveCustomer(@Valid @ModelAttribute Customer customer, BindingResult result) {
        if (result.hasErrors()) return "customer-form";
        customerService.create(customer);
        return "redirect:/customers/list";
    }


    @PostMapping("/update/{id}")
    public String updateCustomer(@PathVariable Long id, @Valid @ModelAttribute Customer customer, BindingResult result) {
        if (result.hasErrors()) return "customer-form";
        customer.setId(id);
        customerService.update(customer);
        return "redirect:/customers/list";
    }
    @GetMapping("/new")
    public String showForm(Model model) {
        model.addAttribute("customer", new Customer());

        Pageable pageable = PageRequest.of(0, 100);
        Page<Profile> page = profileService.findAll(false, pageable);
        List<Profile> profiles = page.getContent();
        model.addAttribute("profiles", profiles);

        return "customer-form";
    }


}
