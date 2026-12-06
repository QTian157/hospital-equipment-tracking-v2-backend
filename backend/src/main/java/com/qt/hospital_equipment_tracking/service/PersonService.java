package com.qt.hospital_equipment_tracking.service;

import com.qt.hospital_equipment_tracking.dto.response.PersonResponse;
import com.qt.hospital_equipment_tracking.mapper.PersonMapper;
import com.qt.hospital_equipment_tracking.model.Person;
import com.qt.hospital_equipment_tracking.repository.PersonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class PersonService {

    private final PersonRepository personRepository;
    private final PersonMapper personMapper;

    public PersonService(PersonRepository personRepository, PersonMapper personMapper) {
        this.personRepository = personRepository;
        this.personMapper = personMapper;
    }

    public List<PersonResponse> getAllPeople() {
        return personRepository.findAll()
                .stream()
                .map(personMapper::toResponse)
                .toList();
    }

    public List<PersonResponse> searchPeople(Boolean active, Long departmentId) {

        List<Person> people = new ArrayList<>();

        if (departmentId != null) {
            people = personRepository.findByDepartmentId(departmentId);
        } else {
            people = personRepository.findAll();
        }

        return people.stream()
                .filter(person -> active == null
                        || active.equals(person.getActive()))
                .map(personMapper::toResponse)
                .toList();
    }
}