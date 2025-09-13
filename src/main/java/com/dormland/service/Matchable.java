// src/main/java/com/dormland/service/Matchable.java
package com.dormland.service;

import com.dormland.model.Student;

public interface Matchable {

    Student[] findMatches(Student student);

    double calculateCompatibility(Student s1, Student s2);
}
