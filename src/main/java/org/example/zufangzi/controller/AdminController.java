package org.example.zufangzi.controller;

import org.example.zufangzi.model.House;
import org.example.zufangzi.repository.HouseRepository;
import org.example.zufangzi.repository.UserRepository;
import org.example.zufangzi.service.HouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Calendar;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private HouseService houseService;

    @Autowired
    private HouseRepository houseRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/login")
    public String adminLoginPage() {
        return "admin/login";
    }

    @GetMapping
    public String dashboard(Model model) {
        long houseCount = houseRepository.count();
        long userCount = userRepository.count();

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date startOfDay = cal.getTime();

        long todayHouse = houseRepository.countCreatedSince(startOfDay);
        long todayUser = userRepository.countCreatedSince(startOfDay);

        List<String> labels = new java.util.ArrayList<>();
        List<Long> houseSeries = new java.util.ArrayList<>();
        List<Long> userSeries = new java.util.ArrayList<>();

        Calendar dayCal = Calendar.getInstance();
        dayCal.set(Calendar.HOUR_OF_DAY, 0);
        dayCal.set(Calendar.MINUTE, 0);
        dayCal.set(Calendar.SECOND, 0);
        dayCal.set(Calendar.MILLISECOND, 0);

        for (int i = 6; i >= 0; i--) {
            Calendar startCal = (Calendar) dayCal.clone();
            startCal.add(Calendar.DATE, -i);
            Date start = startCal.getTime();

            Calendar nextCal = (Calendar) startCal.clone();
            nextCal.add(Calendar.DATE, 1);
            Date next = nextCal.getTime();

            long housesSinceStart = houseRepository.countCreatedSince(start);
            long housesSinceNext = houseRepository.countCreatedSince(next);
            long usersSinceStart = userRepository.countCreatedSince(start);
            long usersSinceNext = userRepository.countCreatedSince(next);

            labels.add(String.format("%02d-%02d", startCal.get(Calendar.MONTH) + 1, startCal.get(Calendar.DAY_OF_MONTH)));
            houseSeries.add(housesSinceStart - housesSinceNext);
            userSeries.add(usersSinceStart - usersSinceNext);
        }

        model.addAttribute("houseCount", houseCount);
        model.addAttribute("userCount", userCount);
        model.addAttribute("todayHouse", todayHouse);
        model.addAttribute("todayUser", todayUser);
        model.addAttribute("labels", labels);
        model.addAttribute("houseSeries", houseSeries);
        model.addAttribute("userSeries", userSeries);
        return "admin/index";
    }

    @GetMapping("/houses")
    public String manageHouses(@RequestParam(required = false) String keyword,
                               @RequestParam(required = false) String type,
                               @RequestParam(required = false) String status,
                               Model model) {
        List<House> houses;
        if (keyword != null && !keyword.isEmpty()) {
            houses = houseService.searchForAdmin(keyword);
        } else if ((type != null && !type.isEmpty()) || (status != null && !status.isEmpty())) {
            houses = houseService.filterForAdmin(type, status);
        } else {
            houses = houseService.findAllForAdmin();
        }
        model.addAttribute("houses", houses);
        model.addAttribute("keyword", keyword);
        model.addAttribute("type", type);
        model.addAttribute("status", status);
        return "admin/houses/list";
    }

    @GetMapping("/houses/{id}")
    public String houseDetail(@PathVariable Long id, Model model) {
        House house = houseService.findById(id).orElse(null);
        if (house == null) {
            model.addAttribute("error", "房源不存在");
            return "error";
        }
        model.addAttribute("house", house);
        return "admin/houses/detail";
    }

    @PostMapping("/houses/{id}/delete")
    public String deleteHouse(@PathVariable Long id) {
        houseService.adminDeleteHouse(id);
        return "redirect:/admin/houses";
    }
}

