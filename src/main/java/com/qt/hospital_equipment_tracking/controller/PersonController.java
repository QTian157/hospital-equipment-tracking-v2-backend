package com.qt.hospital_equipment_tracking.controller;

import com.qt.hospital_equipment_tracking.dto.response.PersonResponse;
import com.qt.hospital_equipment_tracking.service.PersonService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/people")
public class PersonController {

    private final PersonService personService;

    public PersonController(PersonService personService) {
        this.personService = personService;
    }

    @GetMapping
    public ResponseEntity<List<PersonResponse>> getPeople(
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) Long departmentId) {

        return ResponseEntity.ok(personService.searchPeople(active, departmentId));
    }
}