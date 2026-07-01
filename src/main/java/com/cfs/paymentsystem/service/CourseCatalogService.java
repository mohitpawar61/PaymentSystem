package com.cfs.paymentsystem.service;

import com.cfs.paymentsystem.model.Course;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class CourseCatalogService {

    private final List<Course> courses = List.of(

            new Course("Java-Spring","Java Spring boot","Build production ready REST APIs with spring boot",4900),
            new Course("kafka-basics","kafka basics","Learn producer, consumer, topics",900),
            new Course("Full-Stack Web-Dev","Full-Stack Web","HTML , CSS , JS , APIs and deployment",5000)
    );

    public List<Course> findAll()
    {
        return courses;
    }

    public Course findById(String id)
    {
        return courses.stream()
                .filter(c->c.id().equals(id))
                .findFirst()
                .orElseThrow(()->new IllegalArgumentException("Invalid course id: "+ id));
    }
}
