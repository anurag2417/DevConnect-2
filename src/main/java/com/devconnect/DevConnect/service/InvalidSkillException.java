package com.devconnect.DevConnect.service;

public class InvalidSkillException extends RuntimeException {

    public InvalidSkillException(String skillName) {
        super("Unknown skill: " + skillName);
    }
}
